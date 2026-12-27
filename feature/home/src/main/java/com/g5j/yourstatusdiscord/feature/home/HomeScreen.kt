package com.g5j.yourstatusdiscord.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.g5j.yourstatusdiscord.monitoring.ForegroundAppState
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "حالة الاتصال" else "Connection status",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(if (isArabic) "غير متصل بـ Discord" else "Not connected to Discord")
            Text(
                text = if (isArabic) {
                    "سيتم تفعيل الربط الرسمي في مرحلة تكامل Discord SDK."
                } else {
                    "Official Discord SDK integration will be added in the Discord integration phase."
                },
                modifier = Modifier.padding(top = 5.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "صلاحية مراقبة الاستخدام" else "Usage Access",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (usageAccessGranted) {
                    if (isArabic) "ممنوحة" else "Granted"
                } else {
                    if (isArabic) "غير ممنوحة" else "Not granted"
                }
            )
            Text(
                text = if (usageAccessGranted) {
                    if (isArabic) {
                        "النظام يسمح للتطبيق بقراءة أحداث انتقال التطبيقات."
                    } else {
                        "Android allows this app to read app-usage transition events."
                    }
                } else {
                    if (isArabic) {
                        "افتح إعدادات الوصول إلى بيانات الاستخدام وفعّل الصلاحية لهذا التطبيق."
                    } else {
                        "Open Usage Access settings and enable permission for this app."
                    }
                },
                modifier = Modifier.padding(top = 5.dp)
            )
            Spacer(Modifier.height(10.dp))
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenUsageAccess
            ) {
                Text(
                    if (isArabic) {
                        if (usageAccessGranted) "فتح إعدادات الصلاحية" else "منح صلاحية الاستخدام"
                    } else {
                        if (usageAccessGranted) "Open permission settings" else "Grant Usage Access"
                    }
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "المراقبة بالخلفية" else "Background monitoring",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(
                when {
                    !usageAccessGranted -> {
                        if (isArabic) "تحتاج إلى منح صلاحية Usage Access أولاً" else "Grant Usage Access first"
                    }
                    monitoringEnabled -> {
                        if (isArabic) "المراقبة تعمل حتى عند مغادرة التطبيق" else "Monitoring is active in the background"
                    }
                    else -> {
                        if (isArabic) "المراقبة متوقفة" else "Monitoring is stopped"
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = if (monitoringEnabled) onStopMonitoring else onStartMonitoring,
                enabled = usageAccessGranted
            ) {
                Text(
                    when {
                        monitoringEnabled && isArabic -> "إيقاف المراقبة"
                        monitoringEnabled -> "Stop monitoring"
                        isArabic -> "تشغيل المراقبة بالخلفية"
                        else -> "Start background monitoring"
                    }
                )
            }
            Text(
                text = if (isArabic) {
                    "سيظهر إشعار دائم أثناء عمل الخدمة، ويمكنك إيقافها من الإشعار. قد يوقف Android أو HyperOS الخدمة في بعض الظروف."
                } else {
                    "A persistent notification appears while active and includes a stop action. Android or HyperOS may still stop the service in some conditions."
                },
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "اكتشاف التطبيقات" else "Foreground app detection",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (!usageAccessGranted) {
                    if (isArabic) "بانتظار منح الصلاحية" else "Waiting for Usage Access"
                } else if (!monitoringEnabled) {
                    if (isArabic) "شغّل المراقبة لبدء اكتشاف التطبيقات" else "Start monitoring to detect apps"
                } else if (foregroundAppState.current != null) {
                    if (isArabic) "يتم رصد تطبيق في المقدمة" else "A foreground app is being detected"
                } else {
                    if (isArabic) "لا يوجد تطبيق خارجي نشط حاليًا" else "No external app is active right now"
                }
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "آخر تطبيق تم رصده" else "Last detected app",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(
                foregroundAppState.lastDetected?.label
                    ?: if (isArabic) "لم يتم رصد أي تطبيق بعد" else "No app detected yet"
            )
            foregroundAppState.lastDetected?.let {
                Text(
                    text = it.packageName,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
