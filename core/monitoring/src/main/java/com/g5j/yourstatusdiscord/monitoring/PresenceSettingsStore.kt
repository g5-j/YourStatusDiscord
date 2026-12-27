package com.g5j.yourstatusdiscord.monitoring

import android.content.Context
import android.content.pm.ApplicationInfo

data class PresencePayload(
    val name: String,
    val details: String?,
    val state: String?,
    val startedAtSeconds: Long,
    val activityType: Int
)

data class AppPresenceRule(
    val excluded: Boolean = false,
    val hideName: Boolean = false,
    val customName: String = "",
    val customDetails: String = "",
    val customState: String = ""
)

class PresenceSettingsStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private val packageManager = context.applicationContext.packageManager

    fun ruleFor(packageName: String): AppPresenceRule = AppPresenceRule(
        excluded = preferences.getBoolean(key(packageName, "excluded"), false),
        hideName = preferences.getBoolean(key(packageName, "hide_name"), false),
        customName = preferences.getString(key(packageName, "custom_name"), "").orEmpty(),
        customDetails = preferences.getString(key(packageName, "custom_details"), "").orEmpty(),
        customState = preferences.getString(key(packageName, "custom_state"), "").orEmpty()
    )

    fun setExcluded(packageName: String, excluded: Boolean) {
        preferences.edit().putBoolean(key(packageName, "excluded"), excluded).apply()
    }

    fun setHideName(packageName: String, hide: Boolean) {
        preferences.edit().putBoolean(key(packageName, "hide_name"), hide).apply()
    }

    fun setCustomName(packageName: String, value: String) {
        preferences.edit().putString(key(packageName, "custom_name"), value.trim()).apply()
    }

    fun setCustomDetails(packageName: String, value: String) {
        preferences.edit().putString(key(packageName, "custom_details"), value.trim()).apply()
    }

    fun setCustomState(packageName: String, value: String) {
        preferences.edit().putString(key(packageName, "custom_state"), value.trim()).apply()
    }

    fun createPresence(
        app: ForegroundApp,
        startedAtSeconds: Long
    ): PresencePayload? {
        val rule = ruleFor(app.packageName)
        if (rule.excluded) return null

        if (rule.hideName) {
            return PresencePayload(
                name = "Android",
                details = "App name hidden",
                state = null,
                startedAtSeconds = startedAtSeconds,
                activityType = 0
            )
        }

        val kind = classify(app.packageName)
        val defaultName = when (kind) {
            AppKind.GAME, AppKind.VIDEO, AppKind.SOCIAL, AppKind.GENERAL -> app.label
            AppKind.BROWSER -> "Web Browser"
            AppKind.HOME -> "Home Screen"
        }
        val defaultDetails = when (kind) {
            AppKind.GAME -> "Playing on Android"
            AppKind.VIDEO -> "Watching on Android"
            AppKind.SOCIAL -> "Using ${app.label}"
            AppKind.BROWSER -> "Browsing the Web"
            AppKind.HOME -> null
            AppKind.GENERAL -> "Using ${app.label}"
        }

        return PresencePayload(
            name = rule.customName.ifBlank { defaultName }.take(MAX_TEXT_LENGTH),
            details = rule.customDetails.ifBlank { defaultDetails.orEmpty() }
                .take(MAX_TEXT_LENGTH)
                .ifBlank { null },
            state = rule.customState.take(MAX_TEXT_LENGTH).ifBlank { null },
            startedAtSeconds = startedAtSeconds,
            activityType = if (kind == AppKind.VIDEO) 3 else 0
        )
    }

    private fun classify(packageName: String): AppKind {
        if (packageName == packageManager.resolveActivity(
                android.content.Intent(android.content.Intent.ACTION_MAIN)
                    .addCategory(android.content.Intent.CATEGORY_HOME),
                android.content.pm.PackageManager.MATCH_DEFAULT_ONLY
            )?.activityInfo?.packageName
        ) return AppKind.HOME

        val normalized = packageName.lowercase()
        if (VIDEO_PACKAGE_MARKERS.any(normalized::contains)) return AppKind.VIDEO
        if (BROWSER_PACKAGE_MARKERS.any(normalized::contains)) return AppKind.BROWSER
        if (SOCIAL_PACKAGE_MARKERS.any(normalized::contains)) return AppKind.SOCIAL

        val category = try {
            packageManager.getApplicationInfo(packageName, 0).category
        } catch (_: Exception) {
            ApplicationInfo.CATEGORY_UNDEFINED
        }
        if (category == ApplicationInfo.CATEGORY_GAME) return AppKind.GAME
        if (category == ApplicationInfo.CATEGORY_VIDEO) return AppKind.VIDEO
        if (category == ApplicationInfo.CATEGORY_SOCIAL) return AppKind.SOCIAL
        return AppKind.GENERAL
    }

    private fun key(packageName: String, field: String) = "app_rule:$packageName:$field"

    private enum class AppKind { GAME, VIDEO, SOCIAL, BROWSER, HOME, GENERAL }

    private companion object {
        const val PREFERENCES_NAME = "presence_settings"
        const val MAX_TEXT_LENGTH = 128
        val VIDEO_PACKAGE_MARKERS = listOf(
            "youtube", "netflix", "primevideo", "disney", "twitch",
            "vlc", "mxplayer", "video", "crunchyroll"
        )
        val BROWSER_PACKAGE_MARKERS = listOf(
            "browser", "chrome", "firefox", "opera", "brave", "edge",
            "vivaldi", "duckduckgo"
        )
        val SOCIAL_PACKAGE_MARKERS = listOf(
            "instagram", "facebook", "messenger", "tiktok", "snapchat",
            "telegram", "whatsapp", "discord", "twitter", "reddit",
            "threads", "signal", "pinterest"
        )
    }
}
