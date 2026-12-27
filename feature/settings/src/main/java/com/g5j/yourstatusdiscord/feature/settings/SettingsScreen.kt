package com.g5j.yourstatusdiscord.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SettingsScreen(
    isArabic: Boolean,
    language: String,
    theme: String,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "اللغة" else "Language",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(if (isArabic) "اختر لغة الواجهة" else "Choose the interface language")
            Spacer(Modifier.height(10.dp))
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onLanguageChange(if (language == "en") "ar" else "en") }
            ) {
                Text(if (language == "en") "العربية" else "English")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "المظهر" else "Appearance",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(if (isArabic) "اختر مظهر التطبيق" else "Choose the app theme")
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeOption(
                    title = if (isArabic) "حسب النظام" else "System",
                    selected = theme == "system",
                    onClick = { onThemeChange("system") }
                )
                ThemeOption(
                    title = if (isArabic) "فاتح" else "Light",
                    selected = theme == "light",
                    onClick = { onThemeChange("light") }
                )
                ThemeOption(
                    title = if (isArabic) "داكن" else "Dark",
                    selected = theme == "dark",
                    onClick = { onThemeChange("dark") }
                )
                ThemeOption(
                    title = if (isArabic) "ألوان ديناميكية" else "Dynamic colors",
                    selected = theme == "dynamic",
                    onClick = { onThemeChange("dynamic") }
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "الخصوصية" else "Privacy",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (isArabic) "سيعمل اكتشاف التطبيقات محليًا على الجهاز. لن تُرفع قائمة تطبيقاتك إلى خادم YourStatusDiscord."
                else "App detection will run locally on your device. Your installed-app list will not be uploaded to a YourStatusDiscord server."
            )
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        modifier = Modifier.fillMaxWidth(),
        enabled = !selected,
        onClick = onClick
    ) {
        Text(if (selected) "✓  $title" else title)
    }
}
