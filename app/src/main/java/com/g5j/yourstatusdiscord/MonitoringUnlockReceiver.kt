package com.g5j.yourstatusdiscord

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.g5j.yourstatusdiscord.monitoring.MonitoringStateStore
import com.g5j.yourstatusdiscord.monitoring.UsageAccessManager

class MonitoringUnlockReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_USER_PRESENT) return
        val appContext = context.applicationContext
        MonitoringForegroundService.cancelIdleShutdown(appContext)
        if (MonitoringStateStore(appContext).isEnabled() && UsageAccessManager(appContext).hasAccess()) {
            MonitoringForegroundService.ensureStartedIfEnabled(appContext)
        }
    }
}
