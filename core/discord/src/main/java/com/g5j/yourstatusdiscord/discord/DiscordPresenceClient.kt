package com.g5j.yourstatusdiscord.discord

import android.app.Activity
import android.util.Log

/**
 * Owns the unauthenticated Discord Android RPC Rich Presence client.
 *
 * The SDK requires an Activity once to install its Android application context.
 * Monitoring itself remains in the app's foreground service.
 */
object DiscordPresenceClient {
    private const val TAG = "YourStatusDiscord"
    private const val SDK_INIT_CLASS = "com.discord.socialsdk.DiscordSocialSdkInit"
    private const val APPLICATION_ID = 1586862487997911185L

    @Volatile
    private var sdkInitialized = false

    @Volatile
    private var nativeClientStarted = false

    private var lastPublishedName: String? = null

    /**
     * Must be called from an Activity before starting the monitoring service.
     * The SDK's public Android bootstrap API accepts an Activity, not a Context.
     */
    @Synchronized
    fun initialize(activity: Activity): Boolean {
        return try {
            val initializer = Class.forName(SDK_INIT_CLASS)
            initializer
                .getMethod("setEngineActivity", Activity::class.java)
                .invoke(null, activity)

            System.loadLibrary("yourstatusdiscord_jni")
            sdkInitialized = true
            true
        } catch (error: Throwable) {
            sdkInitialized = false
            Log.e(TAG, "Discord Social SDK initialization failed", error)
            false
        }
    }

    @Synchronized
    fun start(): Boolean {
        if (!sdkInitialized) return false
        if (nativeClientStarted) return true

        return try {
            nativeClientStarted = nativeStart(APPLICATION_ID)
            nativeClientStarted
        } catch (error: Throwable) {
            nativeClientStarted = false
            Log.e(TAG, "Discord Rich Presence client could not start", error)
            false
        }
    }

    /**
     * Publishes only the foreground application's visible label.
     * A null or blank name clears the current Rich Presence.
     */
    @Synchronized
    fun update(applicationName: String?) {
        if (!nativeClientStarted && !start()) return

        val normalizedName = applicationName
            ?.trim()
            ?.takeIf(String::isNotEmpty)

        if (normalizedName == lastPublishedName) return

        try {
            if (nativeUpdatePresence(normalizedName)) {
                lastPublishedName = normalizedName
            }
        } catch (error: Throwable) {
            Log.e(TAG, "Discord Rich Presence update failed", error)
        }
    }

    @Synchronized
    fun clear() {
        update(null)
    }

    private external fun nativeStart(applicationId: Long): Boolean
    private external fun nativeUpdatePresence(applicationName: String?): Boolean
}
