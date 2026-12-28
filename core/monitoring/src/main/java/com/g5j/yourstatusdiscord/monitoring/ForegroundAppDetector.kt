package com.g5j.yourstatusdiscord.monitoring

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ForegroundAppDetector(context: Context) {
    private val appContext = context.applicationContext
    private val usageStatsManager =
        appContext.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val usageAccessManager = UsageAccessManager(appContext)
    private val packageManager = appContext.packageManager
    private val ownPackage = appContext.packageName

    private val homePackage: String? by lazy {
        packageManager.resolveActivity(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
            PackageManager.MATCH_DEFAULT_ONLY
        )?.activityInfo?.packageName
    }

    private val homeScreenApp: ForegroundApp?
        get() = homePackage?.let { ForegroundApp(it, "Home Screen") }

    fun observe(pollIntervalMillis: Long = 1_000L): Flow<ForegroundAppState> = flow {
        var cursor = System.currentTimeMillis() - INITIAL_LOOKBACK_MILLIS
        var current: ForegroundApp? = homeScreenApp
        var lastDetected: ForegroundApp? = null
        var screenInactive = false
        emit(ForegroundAppState(current = current))

        while (true) {
            if (!usageAccessManager.hasAccess()) {
                current = null
                lastDetected = null
                emit(ForegroundAppState())
                delay(pollIntervalMillis)
                cursor = System.currentTimeMillis() - INITIAL_LOOKBACK_MILLIS
                continue
            }

            val now = System.currentTimeMillis()
            try {
                val events = usageStatsManager.queryEvents(cursor, now)
                val event = UsageEvents.Event()

                while (events.hasNextEvent()) {
                    events.getNextEvent(event)
                    val packageName = event.packageName

                    when {
                        event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                            event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                            screenInactive = false
                            current = packageName?.let(::resolveForegroundApp)
                                ?: homeScreenApp
                            if (current != null && current?.label != "Home Screen") {
                                lastDetected = current
                            }
                        }

                        event.eventType == UsageEvents.Event.ACTIVITY_PAUSED ||
                            event.eventType == UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                            if (current?.packageName == packageName) current = null
                        }

                        event.eventType == UsageEvents.Event.SCREEN_NON_INTERACTIVE ||
                            event.eventType == UsageEvents.Event.KEYGUARD_SHOWN -> {
                            screenInactive = true
                            current = null
                        }
                    }
                }

                if (!screenInactive && current == null) {
                    current = homeScreenApp
                }

                emit(ForegroundAppState(current = current, lastDetected = lastDetected))
                cursor = now
            } catch (_: SecurityException) {
                current = homeScreenApp
                lastDetected = null
                emit(ForegroundAppState(current = current))
                cursor = now - INITIAL_LOOKBACK_MILLIS
            }

            delay(pollIntervalMillis)
        }
    }

    private fun resolveForegroundApp(packageName: String): ForegroundApp? {
        if (packageName == ownPackage) return null
        if (packageName == homePackage) {
            return ForegroundApp(packageName = packageName, label = "Home Screen")
        }

        val label = try {
            val applicationInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(applicationInfo).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName
        }

        return ForegroundApp(packageName = packageName, label = label)
    }

    private companion object {
        const val INITIAL_LOOKBACK_MILLIS = 10 * 60 * 1_000L
    }
}
