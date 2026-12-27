package com.g5j.yourstatusdiscord

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.g5j.yourstatusdiscord.design.YourStatusTheme
import com.g5j.yourstatusdiscord.discord.DiscordPresenceClient
import com.g5j.yourstatusdiscord.feature.home.HomeScreen
import com.g5j.yourstatusdiscord.feature.settings.SettingsScreen
import com.g5j.yourstatusdiscord.monitoring.MonitoringStateStore
import com.g5j.yourstatusdiscord.monitoring.MonitoringSnapshot
import com.g5j.yourstatusdiscord.monitoring.UsageAccessManager
import kotlinx.coroutines.flow.collect
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text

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
        androidx.compose.runtime.CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = androidx.compose.foundation.layout.PaddingValues(16.dp)
                ) {
                    Text(
                        text = "YourStatusDiscord",
                        style = top.yukonga.miuix.kmp.theme.MiuixTheme.textStyles.title1
                    )
                    Text(
                        text = if (isArabic) "حالة تطبيقك على Discord" else "Your app status on Discord",
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = MainTab.HOME.name },
                        enabled = selectedTab != MainTab.HOME.name
                    ) {
                        Text(if (isArabic) "الرئيسية" else "Home")
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = MainTab.SETTINGS.name },
                        enabled = selectedTab != MainTab.SETTINGS.name
                    ) {
                        Text(if (isArabic) "الإعدادات" else "Settings")
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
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
    }
}
