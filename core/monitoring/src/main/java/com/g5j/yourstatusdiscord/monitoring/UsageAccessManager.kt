package com.g5j.yourstatusdiscord.monitoring

import android.app.AppOpsManager
import android.content.Context
import android.os.Process

class UsageAccessManager(context: Context) {
    private val appContext = context.applicationContext

    fun hasAccess(): Boolean {
        val appOps = appContext.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        return appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            appContext.packageName
        ) == AppOpsManager.MODE_ALLOWED
    }
}
