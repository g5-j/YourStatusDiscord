package com.g5j.yourstatusdiscord.discord

import android.app.Activity
import android.util.Log

object DiscordPresenceClient {
    private const val TAG = "YourStatusDiscord"
    private const val SDK_INIT_CLASS = "com.discord.socialsdk.DiscordSocialSdkInit"
    private const val APPLICATION_ID = 1586862487997911185L

    @Volatile private var sdkInitialized = false
    @Volatile private var nativeClientStarted = false

    private data class PublishedPresence(
        val name: String?,
        val details: String?,
        val state: String?,
        val startedAtSeconds: Long,
        val activityType: Int,
        val largeImageKey: String?
    )

    private var lastPublishedPresence: PublishedPresence? = null

    @Synchronized
    fun initialize(activity: Activity): Boolean {
        return try {
            val initializer = Class.forName(SDK_INIT_CLASS)
            initializer.getMethod("setEngineActivity", Activity::class.java).invoke(null, activity)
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

    @Synchronized
    fun update(
        name: String?,
        details: String? = null,
        state: String? = null,
        startedAtSeconds: Long = 0L,
        activityType: Int = 0,
        largeImageKey: String? = null
    ) {
        if (!nativeClientStarted && !start()) return
        val normalizedName = name?.trim()?.takeIf(String::isNotEmpty)
        val normalizedDetails = details?.trim()?.takeIf(String::isNotEmpty)
        val normalizedState = state?.trim()?.takeIf(String::isNotEmpty)
        val timestamp = if (normalizedName == null) 0L else startedAtSeconds
        val normalizedLargeImageKey = largeImageKey?.trim()?.takeIf(String::isNotEmpty)
        val presence = PublishedPresence(
            normalizedName, normalizedDetails, normalizedState, timestamp, activityType, normalizedLargeImageKey
        )
        if (presence == lastPublishedPresence) return

        try {
            if (nativeUpdatePresence(
                normalizedName, normalizedDetails, normalizedState, timestamp, activityType, normalizedLargeImageKey
            )) {
                lastPublishedPresence = presence
            }
        } catch (error: Throwable) {
            Log.e(TAG, "Discord Rich Presence update failed", error)
        }
    }

    @Synchronized
    fun clear() = update(null, null, null, 0L)

    private external fun nativeStart(applicationId: Long): Boolean
    private external fun nativeUpdatePresence(
        name: String?,
        details: String?,
        state: String?,
        startedAtSeconds: Long,
        activityType: Int,
        largeImageKey: String?
    ): Boolean
}