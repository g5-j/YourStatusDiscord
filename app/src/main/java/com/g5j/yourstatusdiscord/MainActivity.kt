package com.g5j.yourstatusdiscord

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import com.g5j.yourstatusdiscord.design.YourStatusTheme
import com.g5j.yourstatusdiscord.discord.DiscordPresenceClient
import com.g5j.yourstatusdiscord.feature.home.HomeScreen
import com.g5j.yourstatusdiscord.feature.settings.SettingsScreen
import com.g5j.yourstatusdiscord.monitoring.MonitoringSnapshot
import com.g5j.yourstatusdiscord.monitoring.MonitoringStateStore
import com.g5j.yourstatusdiscord.monitoring.UsageAccessManager
import kotlinx.coroutines.flow.collect
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

class MainActivity : ComponentActivity() {
    private lateinit var usageAccessManager: UsageAccessManager
    private lateinit var monitoringStateStore: MonitoringStateStore
    private val usageAccessGranted = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        usageAccessManager = UsageAccessManager(this)
        monitoringStateStore = MonitoringStateStore(this)
        DiscordPresenceClient.initialize(this)
        usageAccessGranted.value = usageAccessManager.hasAccess()

        setContent {
            YourStatusApp(
                usageAccessGranted = usageAccessGranted.value,
                onOpenUsageAccess = {
                    startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                },
                onStartMonitoring = {
                    DiscordPresenceClient.initialize(this)
                    DiscordPresenceClient.start()
                    MonitoringForegroundService.start(this)
                },
                onStopMonitoring = { MonitoringForegroundService.stop(this) }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (::usageAccessManager.isInitialized) {
            usageAccessGranted.value = usageAccessManager.hasAccess()
            DiscordPresenceClient.initialize(this)
            if (usageAccessGranted.value) {
                if (monitoringStateStore.isEnabled()) {
                    DiscordPresenceClient.start()
                    DiscordPresenceClient.update(
                        monitoringStateStore.readSnapshot().foregroundAppState.current?.label
                    )
                }
                MonitoringForegroundService.ensureStartedIfEnabled(this)
            } else if (::monitoringStateStore.isInitialized && monitoringStateStore.isEnabled()) {
                MonitoringForegroundService.stop(this)
            }
        }
    }
}

private enum class MainTab { HOME, SETTINGS }

@Composable
private fun YourStatusApp(
    usageAccessGranted: Boolean,
    onOpenUsageAccess: () -> Unit,
    onStartMonitoring: () -> Unit,
    onStopMonitoring: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME.name) }
    var language by rememberSaveable { mutableStateOf("en") }
    var theme by rememberSaveable { mutableStateOf("system") }
    var monitoringSnapshot by remember { mutableStateOf(MonitoringSnapshot()) }

    val context = LocalContext.current
    val monitoringStateStore = remember(context) { MonitoringStateStore(context) }

    LaunchedEffect(monitoringStateStore) {
        monitoringStateStore.observe().collect { monitoringSnapshot = it }
    }

    YourStatusTheme(themeMode = theme) {
        val isArabic = language == "ar"
        val useBlackBackground = theme == "dark" ||
            ((theme == "system" || theme == "dynamic") && isSystemInDarkTheme())
        val appBackground = if (useBlackBackground) Color(0xFF000000) else MiuixTheme.colorScheme.background
        androidx.compose.runtime.CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Scaffold(
                containerColor = appBackground,
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == MainTab.HOME.name,
                            onClick = { selectedTab = MainTab.HOME.name },
                            icon = Icons.Filled.Home,
                            label = if (isArabic) "الرئيسية" else "Home"
                        )
                        NavigationBarItem(
                            selected = selectedTab == MainTab.SETTINGS.name,
                            onClick = { selectedTab = MainTab.SETTINGS.name },
                            icon = Icons.Filled.Settings,
                            label = if (isArabic) "الإعدادات" else "Settings"
                        )
                    }
                },
                content = { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(appBackground)
                            .padding(innerPadding)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            insideMargin = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 18.dp,
                                vertical = 16.dp
                            )
                        ) {
                            Text(
                                text = "YourStatusDiscord",
                                style = MiuixTheme.textStyles.title1
                            )
                            Text(
                                text = if (isArabic) {
                                    "حالة تطبيقك على Discord"
                                } else {
                                    "Your app status on Discord"
                                },
                                modifier = Modifier.padding(top = 4.dp),
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (selectedTab == MainTab.HOME.name) {
                                HomeScreen(
                                    isArabic = isArabic,
                                    usageAccessGranted = usageAccessGranted,
                                    foregroundAppState = monitoringSnapshot.foregroundAppState,
                                    monitoringEnabled = monitoringSnapshot.enabled,
                                    onOpenUsageAccess = onOpenUsageAccess,
                                    onStartMonitoring = onStartMonitoring,
                                    onStopMonitoring = onStopMonitoring
                                )
                            } else {
                                SettingsScreen(
                                    isArabic = isArabic,
                                    language = language,
                                    theme = theme,
                                    onLanguageChange = { language = it },
                                    onThemeChange = { theme = it }
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}
