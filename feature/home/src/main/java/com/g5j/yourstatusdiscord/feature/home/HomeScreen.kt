package com.g5j.yourstatusdiscord.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.g5j.yourstatusdiscord.monitoring.ForegroundAppState
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val GrantedGreen = Color(0xFF238636)
private val WaitingGray = Color(0xFF737987)

@Composable
fun HomeScreen(
    isArabic: Boolean,
    usageAccessGranted: Boolean,
    foregroundAppState: ForegroundAppState,
    monitoringEnabled: Boolean,
    onOpenUsageAccess: () -> Unit,
    onStartMonitoring: () -> Unit,
    onStopMonitoring: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isArabic) "Discord Rich Presence" else "Discord Rich Presence",
                    style = MiuixTheme.textStyles.title2
                )
                StatusPill(
                    text = when {
                        monitoringEnabled && usageAccessGranted -> if (isArabic) "يعمل" else "Active"
                        else -> if (isArabic) "بانتظار التشغيل" else "Standby"
                    },
                    color = if (monitoringEnabled && usageAccessGranted) GrantedGreen else WaitingGray
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (isArabic) {
                    "عند تشغيل المراقبة، سيعرض Discord اسم التطبيق المفتوح حاليًا."
                } else {
                    "When monitoring is active, Discord displays the name of the app currently in the foreground."
                },
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "صلاحية مراقبة الاستخدام" else "Usage Access",
                    style = MiuixTheme.textStyles.title2
                )
                StatusPill(
                    text = if (usageAccessGranted) {
                        if (isArabic) "ممنوحة ✓" else "Granted ✓"
                    } else {
                        if (isArabic) "مطلوبة" else "Required"
                    },
                    color = if (usageAccessGranted) GrantedGreen else WaitingGray
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (usageAccessGranted) {
                    if (isArabic) {
                        "الصلاحية مفعّلة. يستطيع التطبيق الآن اكتشاف انتقالك بين التطبيقات."
                    } else {
                        "Permission is enabled. The app can now detect foreground app changes."
                    }
                } else {
                    if (isArabic) {
                        "اسمح للتطبيق بالوصول إلى بيانات الاستخدام حتى يتمكن من معرفة التطبيق المفتوح."
                    } else {
                        "Allow Usage Access so the app can identify which application is currently open."
                    }
                },
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
            Spacer(Modifier.height(14.dp))
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenUsageAccess,
                enabled = !usageAccessGranted
            ) {
                Text(
                    when {
                        usageAccessGranted && isArabic -> "تم منح الصلاحية"
                        usageAccessGranted -> "Permission granted"
                        isArabic -> "منح صلاحية الاستخدام"
                        else -> "Grant Usage Access"
                    }
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "المراقبة بالخلفية" else "Background monitoring",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = when {
                        !usageAccessGranted -> if (isArabic) "الصلاحية مطلوبة" else "Permission needed"
                        monitoringEnabled -> if (isArabic) "قيد التشغيل" else "Running"
                        else -> if (isArabic) "متوقفة" else "Stopped"
                    },
                    color = if (monitoringEnabled && usageAccessGranted) GrantedGreen else WaitingGray
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (monitoringEnabled && usageAccessGranted) {
                        if (isArabic) "يتم رصد التطبيقات بالخلفية" else "Apps are being monitored in the background"
                    } else if (!usageAccessGranted) {
                        if (isArabic) "امنح الصلاحية أولاً" else "Grant Usage Access first"
                    } else {
                        if (isArabic) "ابدأ المراقبة لنشر الحالة" else "Start monitoring to publish your status"
                    },
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = if (monitoringEnabled) {
                            if (isArabic) "المراقبة مفعّلة" else "Monitoring enabled"
                        } else {
                            if (isArabic) "المراقبة متوقفة" else "Monitoring disabled"
                        },
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }
                Switch(
                    checked = monitoringEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled) onStartMonitoring() else onStopMonitoring()
                    },
                    enabled = usageAccessGranted
                )
            }
            Text(
                text = if (isArabic) {
                    "سيظهر إشعار دائم أثناء عمل الخدمة ويمكنك إيقافها منه. قد يوقف Android أو HyperOS الخدمة في بعض الظروف."
                } else {
                    "A persistent notification appears while the service is active. Android or HyperOS may still stop it in some conditions."
                },
                modifier = Modifier.padding(top = 10.dp),
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "اكتشاف التطبيقات" else "Foreground app detection",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(10.dp))
            Text(
                when {
                    !usageAccessGranted -> if (isArabic) "بانتظار منح الصلاحية" else "Waiting for Usage Access"
                    !monitoringEnabled -> if (isArabic) "شغّل المراقبة لبدء اكتشاف التطبيقات" else "Start monitoring to detect apps"
                    foregroundAppState.current != null -> if (isArabic) "يتم رصد تطبيق في المقدمة" else "A foreground app is being detected"
                    else -> if (isArabic) "لا يوجد تطبيق خارجي نشط حاليًا" else "No external app is active right now"
                },
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "آخر تطبيق تم رصده" else "Last detected app",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            AnimatedContent(
                targetState = foregroundAppState.lastDetected?.label
                    ?: if (isArabic) "لم يتم رصد أي تطبيق بعد" else "No app detected yet",
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(130)) },
                label = "last-detected-app"
            ) { appLabel ->
                Text(appLabel, style = MiuixTheme.textStyles.title3)
            }
            foregroundAppState.lastDetected?.let {
                Text(
                    text = it.packageName,
                    modifier = Modifier.padding(top = 5.dp),
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(animateColorAsState(color, tween(240), label = "status-color").value)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = text,
            transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
            label = "status-label"
        ) { current ->
            Text(text = current, color = Color.White, style = MiuixTheme.textStyles.body2)
        }
    }
}
