package com.g5j.yourstatusdiscord.monitoring

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build

data class PresencePayload(
    val name: String,
    val details: String?,
    val state: String?,
    val startedAtSeconds: Long,
    val activityType: Int,
    val largeImageKey: String
)

data class AppPresenceRule(
    val excluded: Boolean = false,
    val hideName: Boolean = false,
    val customName: String = "",
    val customDetails: String = "",
    val customState: String = ""
)

data class GameDetection(
    val isGame: Boolean,
    val confidencePercent: Int,
    val source: String
)

class PresenceSettingsStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private val packageManager = appContext.packageManager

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

    fun detectGame(packageName: String, label: String): GameDetection {
        val info = try {
            packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
        } catch (_: Exception) {
            return GameDetection(false, 0, "No package metadata")
        }

        var score = 0
        val evidence = mutableListOf<String>()

        if (info.category == ApplicationInfo.CATEGORY_GAME) {
            score += 65
            evidence += "Android app-store category"
        }

        @Suppress("DEPRECATION")
        if ((info.flags and ApplicationInfo.FLAG_IS_GAME) != 0) {
            score += 15
            evidence += "Android game flag"
        }

        if (info.metaData?.containsKey(GOOGLE_PLAY_GAMES_APP_ID) == true) {
            score += 15
            evidence += "Google Play Games metadata"
        }

        val installedFromPlay = isInstalledFromGooglePlay(packageName)
        if (installedFromPlay && score > 0) {
            score += 10
            evidence += "Installed/updated by Google Play"
        }

        val normalizedLabel = label.lowercase()
        if (GAME_LABEL_MARKERS.any(normalizedLabel::contains)) {
            score += 10
            evidence += "Application label"
        }

        val normalizedPackage = packageName.lowercase()
        if (GAME_PACKAGE_MARKERS.any(normalizedPackage::contains)) {
            score += 5
            evidence += "Package identifier"
        }

        val confidence = score.coerceIn(0, 100)
        return GameDetection(
            isGame = confidence >= GAME_CONFIDENCE_THRESHOLD,
            confidencePercent = confidence,
            source = evidence.joinToString(" • ").ifBlank { "No game indicators found" }
        )
    }

    fun createPresence(
        app: ForegroundApp,
        startedAtSeconds: Long
    ): PresencePayload? {
        val rule = ruleFor(app.packageName)
        if (rule.excluded) return null

        val kind = classify(app)
        val largeImageKey = when (kind) {
            AppKind.GAME -> GAME_IMAGE_ASSET
            AppKind.VIDEO -> MEDIA_IMAGE_ASSET
            AppKind.SOCIAL, AppKind.BROWSER, AppKind.HOME, AppKind.GENERAL -> MOBILE_IMAGE_ASSET
        }

        if (rule.hideName) {
            return PresencePayload(
                name = "Android",
                details = "App name hidden",
                state = null,
                startedAtSeconds = startedAtSeconds,
                activityType = if (kind == AppKind.VIDEO) 3 else 0,
                largeImageKey = largeImageKey
            )
        }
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
            activityType = if (kind == AppKind.VIDEO) 3 else 0,
            largeImageKey = largeImageKey
        )
    }

    private fun classify(app: ForegroundApp): AppKind {
        val packageName = app.packageName
        if (packageName == packageManager.resolveActivity(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                PackageManager.MATCH_DEFAULT_ONLY
            )?.activityInfo?.packageName
        ) return AppKind.HOME

        if (isYouTubeApp(packageName, app.label)) return AppKind.VIDEO

        val normalized = packageName.lowercase()
        if (VIDEO_PACKAGE_MARKERS.any(normalized::contains)) return AppKind.VIDEO
        if (BROWSER_PACKAGE_MARKERS.any(normalized::contains)) return AppKind.BROWSER
        if (SOCIAL_PACKAGE_MARKERS.any(normalized::contains)) return AppKind.SOCIAL

        val category = try {
            packageManager.getApplicationInfo(packageName, 0).category
        } catch (_: Exception) {
            ApplicationInfo.CATEGORY_UNDEFINED
        }
        if (category == ApplicationInfo.CATEGORY_VIDEO) return AppKind.VIDEO
        if (category == ApplicationInfo.CATEGORY_SOCIAL) return AppKind.SOCIAL

        val gameDetection = detectGame(packageName, app.label)
        if (gameDetection.isGame) return AppKind.GAME

        return AppKind.GENERAL
    }

    private fun isInstalledFromGooglePlay(packageName: String): Boolean {
        return try {
            val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                packageManager.getInstallSourceInfo(packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                packageManager.getInstallerPackageName(packageName)
            }
            installer == GOOGLE_PLAY_INSTALLER
        } catch (_: Exception) {
            false
        }
    }

    private fun isYouTubeApp(packageName: String, label: String): Boolean {
        val normalizedPackage = packageName.lowercase()
        val normalizedLabel = label.lowercase()
        return normalizedPackage in YOUTUBE_PACKAGE_NAMES ||
            normalizedPackage.contains("youtube") ||
            (normalizedPackage.contains("revanced") && normalizedPackage.contains("youtube")) ||
            normalizedPackage.contains("rvx") && normalizedPackage.contains("youtube") ||
            normalizedPackage.contains("morphe") && normalizedPackage.contains("youtube") ||
            normalizedLabel.contains("youtube") ||
            normalizedLabel.contains("يوتيوب")
    }

    private fun key(packageName: String, field: String) = "app_rule:$packageName:$field"

    private enum class AppKind { GAME, VIDEO, SOCIAL, BROWSER, HOME, GENERAL }

    private companion object {
        const val PREFERENCES_NAME = "presence_settings"
        const val MAX_TEXT_LENGTH = 128
        const val GAME_CONFIDENCE_THRESHOLD = 60
        const val GOOGLE_PLAY_INSTALLER = "com.android.vending"
        const val GOOGLE_PLAY_GAMES_APP_ID = "com.google.android.gms.games.APP_ID"
        const val GAME_IMAGE_ASSET = "playing"
        const val MOBILE_IMAGE_ASSET = "mobile"
        const val MEDIA_IMAGE_ASSET = "media"

        val YOUTUBE_PACKAGE_NAMES = setOf(
            "com.google.android.youtube",
            "app.revanced.android.youtube",
            "app.rvx.android.youtube",
            "app.morphe.android.youtube",
            "app.morpherc.android.youtube",
            "app.morphec.android.youtube"
        )

        val GAME_LABEL_MARKERS = listOf(
            "game", "games", "gaming", "لعبة", "العاب", "ألعاب"
        )

        val GAME_PACKAGE_MARKERS = listOf(
            ".game", ".games", ".gaming"
        )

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