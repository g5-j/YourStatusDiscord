package com.g5j.yourstatusdiscord

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.app.AlarmManager
import android.os.SystemClock
import android.os.PowerManager
import android.content.BroadcastReceiver
import android.content.IntentFilter
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.g5j.yourstatusdiscord.discord.DiscordPresenceClient
import com.g5j.yourstatusdiscord.monitoring.ForegroundAppDetector
import com.g5j.yourstatusdiscord.monitoring.MonitoringStateStore
import com.g5j.yourstatusdiscord.monitoring.PresenceSettingsStore
import com.g5j.yourstatusdiscord.monitoring.UsageAccessManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class MonitoringForegroundService : Service() {
    private lateinit var stateStore: MonitoringStateStore
    private lateinit var presenceSettingsStore: PresenceSettingsStore
    private var activePresencePackage: String? = null
    private var activePresenceStartedAtSeconds: Long = 0L
    private var serviceScope: CoroutineScope? = null
    private var monitoringJob: Job? = null
    private var screenReceiverRegistered = false
    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    scheduleIdleShutdown()
                    stateStore.updateForegroundAppState(
                        com.g5j.yourstatusdiscord.monitoring.ForegroundAppState()
                    )
                    activePresencePackage = null
                    activePresenceStartedAtSeconds = 0L
                    DiscordPresenceClient.clear()
                }
                Intent.ACTION_USER_PRESENT -> cancelIdleShutdown()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        stateStore = MonitoringStateStore(this)
        presenceSettingsStore = PresenceSettingsStore(this)
        createNotificationChannel()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(this, screenStateReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        screenReceiverRegistered = true
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (!powerManager.isInteractive) scheduleIdleShutdown()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stateStore.setEnabled(false)
            stateStore.updateForegroundAppState(
                com.g5j.yourstatusdiscord.monitoring.ForegroundAppState()
            )
            DiscordPresenceClient.clear()
            stopMonitoring()
            stopSelf(startId)
            return START_NOT_STICKY
        }

        if (!UsageAccessManager(this).hasAccess()) {
            stateStore.setEnabled(false)
            stopSelf(startId)
            return START_NOT_STICKY
        }

        try {
            promoteToForeground()
        } catch (_: RuntimeException) {
            stateStore.setEnabled(false)
            stopSelf(startId)
            return START_NOT_STICKY
        }

        stateStore.setEnabled(true)
        DiscordPresenceClient.start()
        if (monitoringJob?.isActive != true) {
            startMonitoring()
        }
        return START_STICKY
    }

    private fun scheduleIdleShutdown() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            SystemClock.elapsedRealtime() + SCREEN_OFF_TIMEOUT_MILLIS,
            idleTimeoutPendingIntent(this)
        )
    }

    private fun cancelIdleShutdown() {
        cancelIdleShutdown(this)
    }

    private fun startMonitoring() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        serviceScope = scope
        monitoringJob = scope.launch {
            try {
                ForegroundAppDetector(applicationContext).observe().collect { state ->
                    stateStore.updateForegroundAppState(state)
                    val foregroundApp = state.current
                    if (foregroundApp == null) {
                        activePresencePackage = null
                        activePresenceStartedAtSeconds = 0L
                        DiscordPresenceClient.clear()
                    } else {
                        if (foregroundApp.packageName != activePresencePackage) {
                            activePresencePackage = foregroundApp.packageName
                            activePresenceStartedAtSeconds = System.currentTimeMillis() / 1_000L
                        }
                        val presence = presenceSettingsStore.createPresence(
                            foregroundApp,
                            activePresenceStartedAtSeconds
                        )
                        if (presence == null) {
                            DiscordPresenceClient.clear()
                        } else {
                            DiscordPresenceClient.update(
                                presence.name,
                                presence.details,
                                presence.state,
                                presence.startedAtSeconds,
                                presence.activityType,
                                presence.largeImageKey
                            )
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: SecurityException) {
                stateStore.setEnabled(false)
                stopSelf()
            }
        }
    }

    private fun promoteToForeground() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val stopIntent = Intent(this, MonitoringForegroundService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            STOP_REQUEST_CODE,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openIntent = packageManager.getLaunchIntentForPackage(packageName)
        val contentPendingIntent = openIntent?.let {
            PendingIntent.getActivity(
                this,
                OPEN_REQUEST_CODE,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.monitoring_notification_text))
            .setContentIntent(contentPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(
                android.R.drawable.ic_media_pause,
                getString(R.string.stop_monitoring),
                stopPendingIntent
            )
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.monitoring_notification_channel),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.monitoring_notification_channel_description)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun stopMonitoring() {
        DiscordPresenceClient.clear()
        monitoringJob?.cancel()
        monitoringJob = null
        serviceScope?.cancel()
        serviceScope = null
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        cancelIdleShutdown()
        if (screenReceiverRegistered) {
            try { unregisterReceiver(screenStateReceiver) } catch (_: IllegalArgumentException) { }
            screenReceiverRegistered = false
        }
        stopMonitoring()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "foreground_app_monitoring"
        private const val NOTIFICATION_ID = 4107
        private const val STOP_REQUEST_CODE = 4108
        private const val OPEN_REQUEST_CODE = 4109
        private const val SCREEN_OFF_TIMEOUT_MILLIS = 600_000L
        private const val ACTION_IDLE_TIMEOUT = "com.g5j.yourstatusdiscord.action.IDLE_TIMEOUT"
        private const val IDLE_REQUEST_CODE = 4110

        private fun idleTimeoutPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, MonitoringIdleTimeoutReceiver::class.java).apply {
                action = ACTION_IDLE_TIMEOUT
            }
            return PendingIntent.getBroadcast(
                context,
                IDLE_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun cancelIdleShutdown(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(idleTimeoutPendingIntent(context))
        }
        private const val ACTION_STOP = "com.g5j.yourstatusdiscord.action.STOP_MONITORING"

        fun start(context: Context) {
            val appContext = context.applicationContext
            MonitoringStateStore(appContext).setEnabled(true)
            val intent = Intent(appContext, MonitoringForegroundService::class.java)
            ContextCompat.startForegroundService(appContext, intent)
        }

        fun ensureStartedIfEnabled(context: Context) {
            val appContext = context.applicationContext
            if (MonitoringStateStore(appContext).isEnabled() &&
                UsageAccessManager(appContext).hasAccess()
            ) {
                val intent = Intent(appContext, MonitoringForegroundService::class.java)
                ContextCompat.startForegroundService(appContext, intent)
            }
        }

        fun stop(context: Context) {
            val appContext = context.applicationContext
            MonitoringStateStore(appContext).setEnabled(false)
            appContext.startService(
                Intent(appContext, MonitoringForegroundService::class.java).apply {
                    action = ACTION_STOP
                }
            )
        }
    }
}