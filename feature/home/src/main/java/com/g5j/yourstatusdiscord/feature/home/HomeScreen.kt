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
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun HomeScreen(isArabic: Boolean) {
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
                text = if (isArabic) "سيتم تفعيل الربط الرسمي في مرحلة تكامل Discord SDK." else "Official Discord SDK integration will be added in the Discord integration phase.",
                modifier = Modifier.padding(top = 5.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "مراقبة التطبيقات" else "App monitoring",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(if (isArabic) "متوقفة" else "Stopped")
            Text(
                text = if (isArabic) "اكتشاف التطبيق الحالي سيُضاف في المرحلة التالية." else "Foreground app detection will be implemented in the next phase.",
                modifier = Modifier.padding(top = 5.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "التطبيق الحالي" else "Current application",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(if (isArabic) "لا يوجد تطبيق مرصود حاليًا" else "No application detected yet")
        }
    }
}
