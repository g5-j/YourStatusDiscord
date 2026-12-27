package com.g5j.yourstatusdiscord

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.g5j.yourstatusdiscord.discord.DiscordPresenceClient
import com.g5j.yourstatusdiscord.monitoring.ForegroundAppState
import com.g5j.yourstatusdiscord.monitoring.MonitoringStateStore

class MonitoringIdleTimeoutReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != "com.g5j.yourstatusdiscord.action.IDLE_TIMEOUT") return
        val appContext = context.applicationContext
        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
        val stateStore = MonitoringStateStore(appContext)
        if (!powerManager.isInteractive && stateStore.isEnabled()) {
            stateStore.updateForegroundAppState(ForegroundAppState())
            DiscordPresenceClient.clear()
            appContext.stopService(Intent(appContext, MonitoringForegroundService::class.java))
        }
    }
}
