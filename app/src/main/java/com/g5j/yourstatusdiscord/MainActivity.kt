package com.g5j.yourstatusdiscord

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.g5j.yourstatusdiscord.design.YourStatusTheme
import com.g5j.yourstatusdiscord.discord.DiscordPresenceClient
import com.g5j.yourstatusdiscord.feature.home.HomeScreen
import com.g5j.yourstatusdiscord.feature.settings.AppCustomizationScreen
import com.g5j.yourstatusdiscord.feature.settings.SettingsScreen
import com.g5j.yourstatusdiscord.monitoring.MonitoringSnapshot
import com.g5j.yourstatusdiscord.monitoring.MonitoringStateStore
import com.g5j.yourstatusdiscord.monitoring.UsageAccessManager
import kotlinx.coroutines.flow.collect
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

class MainActivity:ComponentActivity() {
    private lateinit var usageAccessManager:UsageAccessManager
    private lateinit var monitoringStateStore:MonitoringStateStore
    private val usageAccessGranted=mutableStateOf(false)
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        usageAccessManager=UsageAccessManager(this)
        monitoringStateStore=MonitoringStateStore(this)
        DiscordPresenceClient.initialize(this)
        usageAccessGranted.value=usageAccessManager.hasAccess()
        setContent {
            YourStatusApp(
                usageAccessGranted.value,
                {startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))},
                {
                    DiscordPresenceClient.initialize(this)
                    DiscordPresenceClient.start()
                    MonitoringForegroundService.start(this)
                },
                {MonitoringForegroundService.stop(this)}
            )
        }
    }
    override fun onResume() {
        super.onResume()
        if(::usageAccessManager.isInitialized) {
            usageAccessGranted.value=usageAccessManager.hasAccess()
            DiscordPresenceClient.initialize(this)
            if(usageAccessGranted.value) {
                if(monitoringStateStore.isEnabled()) DiscordPresenceClient.start()
                MonitoringForegroundService.ensureStartedIfEnabled(this)
            } else if(::monitoringStateStore.isInitialized && monitoringStateStore.isEnabled()) {
                MonitoringForegroundService.stop(this)
            }
        }
    }
}

private enum class MainTab { HOME, APPS, SETTINGS }

@Composable
private fun YourStatusApp(usageAccessGranted:Boolean,onOpenUsageAccess:()->Unit,onStartMonitoring:()->Unit,onStopMonitoring:()->Unit) {
    var selectedTab by rememberSaveable{mutableStateOf(MainTab.HOME.name)}
    var language by rememberSaveable{mutableStateOf("en")}
    var theme by rememberSaveable{mutableStateOf("system")}
    var snapshot by remember{mutableStateOf(MonitoringSnapshot())}
    val context=androidx.compose.ui.platform.LocalContext.current
    val stateStore=remember(context){MonitoringStateStore(context)}
    val scrollState=rememberScrollState()
    LaunchedEffect(stateStore){stateStore.observe().collect{snapshot=it}}
    LaunchedEffect(selectedTab){scrollState.scrollTo(0)}
    YourStatusTheme(themeMode=theme) {
        val isArabic=language=="ar"
        val dark=theme=="dark" || ((theme=="system" || theme=="dynamic") && isSystemInDarkTheme())
        val background=if(dark) Color(0xFF000000) else MiuixTheme.colorScheme.background
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalLayoutDirection provides if(isArabic) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr
        ) {
            Scaffold(containerColor=background,bottomBar={
                NavigationBar {
                    NavigationBarItem(selected=selectedTab==MainTab.HOME.name,onClick={selectedTab=MainTab.HOME.name},icon=Icons.Filled.Home,label=if(isArabic) "الرئيسية" else "Home")
                    NavigationBarItem(selected=selectedTab==MainTab.APPS.name,onClick={selectedTab=MainTab.APPS.name},icon=Icons.Filled.Apps,label=if(isArabic) "التطبيقات" else "Apps")
                    NavigationBarItem(selected=selectedTab==MainTab.SETTINGS.name,onClick={selectedTab=MainTab.SETTINGS.name},icon=Icons.Filled.Settings,label=if(isArabic) "الإعدادات" else "Settings")
                }
            }) { padding ->
                Column(Modifier.fillMaxSize().background(background).padding(padding).padding(horizontal=18.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    val collapse by animateFloatAsState((scrollState.value/112f).coerceIn(0f,1f),tween(180),label="header-collapse")
                    Box(Modifier.fillMaxWidth().height((88f-44f*collapse).dp),contentAlignment=androidx.compose.ui.Alignment.Center) {
                        Text("YourStatusDiscord",style=MiuixTheme.textStyles.title1,modifier=Modifier.graphicsLayer {
                            val scale=1f-.24f*collapse
                            scaleX=scale;scaleY=scale
                        })
                    }
                    Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(scrollState),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                        AnimatedContent(
                            targetState=selectedTab,
                            transitionSpec={
                                (fadeIn(tween(220))+slideInHorizontally(tween(260)){it/14}) togetherWith
                                    (fadeOut(tween(150))+slideOutHorizontally(tween(220)){-it/14})
                            },
                            label="tab-transition"
                        ) { tab ->
                            when(tab) {
                                MainTab.HOME.name -> HomeScreen(isArabic,usageAccessGranted,snapshot.foregroundAppState,snapshot.enabled,onOpenUsageAccess,onStartMonitoring,onStopMonitoring)
                                MainTab.APPS.name -> AppCustomizationScreen(isArabic)
                                MainTab.SETTINGS.name -> SettingsScreen(isArabic,language,theme,{language=it},{theme=it})
                            }
                        }
                    }
                }
            }
        }
    }
}
