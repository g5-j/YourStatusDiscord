package com.g5j.yourstatusdiscord.monitoring

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class MonitoringSnapshot(
    val enabled: Boolean = false,
    val foregroundAppState: ForegroundAppState = ForegroundAppState()
)

class MonitoringStateStore(context: Context) {
    private val preferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun isEnabled(): Boolean = preferences.getBoolean(KEY_ENABLED, false)

    fun setEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun updateForegroundAppState(state: ForegroundAppState) {
        preferences.edit()
            .putString(KEY_CURRENT_PACKAGE, state.current?.packageName)
            .putString(KEY_CURRENT_LABEL, state.current?.label)
            .putString(KEY_LAST_PACKAGE, state.lastDetected?.packageName)
            .putString(KEY_LAST_LABEL, state.lastDetected?.label)
            .apply()
    }

    fun readSnapshot(): MonitoringSnapshot {
        val currentPackage = preferences.getString(KEY_CURRENT_PACKAGE, null)
        val currentLabel = preferences.getString(KEY_CURRENT_LABEL, null)
        val lastPackage = preferences.getString(KEY_LAST_PACKAGE, null)
        val lastLabel = preferences.getString(KEY_LAST_LABEL, null)

        return MonitoringSnapshot(
            enabled = isEnabled(),
            foregroundAppState = ForegroundAppState(
                current = if (currentPackage != null && currentLabel != null) {
                    ForegroundApp(currentPackage, currentLabel)
                } else {
                    null
                },
                lastDetected = if (lastPackage != null && lastLabel != null) {
                    ForegroundApp(lastPackage, lastLabel)
                } else {
                    null
                }
            )
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observe(): Flow<MonitoringSnapshot> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(readSnapshot())
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(readSnapshot())
        awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    private companion object {
        const val PREFERENCES_NAME = "background_monitoring"
        const val KEY_ENABLED = "enabled"
        const val KEY_CURRENT_PACKAGE = "current_package"
        const val KEY_CURRENT_LABEL = "current_label"
        const val KEY_LAST_PACKAGE = "last_package"
        const val KEY_LAST_LABEL = "last_label"
    }
}
