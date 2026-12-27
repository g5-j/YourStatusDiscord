package com.g5j.yourstatusdiscord.feature.settings

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val SelectedGreen = Color(0xFF238636)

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
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "اللغة" else "Language",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (isArabic) "اختر لغة واجهة التطبيق" else "Choose the app interface language",
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    enabled = language != "ar",
                    onClick = { onLanguageChange("ar") }
                ) {
                    Text("العربية")
                }
                Button(
                    modifier = Modifier.weight(1f),
                    enabled = language != "en",
                    onClick = { onLanguageChange("en") }
                ) {
                    Text("English")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "المظهر" else "Appearance",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (isArabic) "غيّر ألوان التطبيق أو اجعله يتبع إعدادات النظام."
                else "Choose the app colors or let it follow your system appearance.",
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
            Spacer(Modifier.height(12.dp))
            ThemeOption(
                title = if (isArabic) "حسب النظام" else "System default",
                subtitle = if (isArabic) "يتغير تلقائيًا مع وضع الجهاز" else "Automatically follows your device theme",
                selected = theme == "system",
                onClick = { onThemeChange("system") }
            )
            ThemeOption(
                title = if (isArabic) "فاتح" else "Light",
                subtitle = if (isArabic) "مظهر فاتح دائمًا" else "Always use the light appearance",
                selected = theme == "light",
                onClick = { onThemeChange("light") }
            )
            ThemeOption(
                title = if (isArabic) "داكن" else "Dark",
                subtitle = if (isArabic) "مظهر داكن دائمًا" else "Always use the dark appearance",
                selected = theme == "dark",
                onClick = { onThemeChange("dark") }
            )
            ThemeOption(
                title = if (isArabic) "ألوان ديناميكية" else "Dynamic colors",
                subtitle = if (isArabic) "استخدم ألوان خلفية الجهاز" else "Use colors derived from your device wallpaper",
                selected = theme == "dynamic",
                onClick = { onThemeChange("dynamic") }
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "الخصوصية" else "Privacy",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (isArabic) {
                    "اكتشاف التطبيقات يتم محليًا على جهازك. لا تُرفع قائمة تطبيقاتك المثبتة إلى خادم YourStatusDiscord."
                } else {
                    "App detection runs locally on your device. Your installed-app list is not uploaded to a YourStatusDiscord server."
                },
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(
                text = if (isArabic) "حول التطبيق" else "About",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "YourStatusDiscord",
                style = MiuixTheme.textStyles.title3
            )
            Text(
                "Version 0.1.0",
                modifier = Modifier.padding(top = 3.dp),
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .animateContentSize(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MiuixTheme.textStyles.body1
                )
                Text(
                    subtitle,
                    modifier = Modifier.padding(top = 3.dp),
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    style = MiuixTheme.textStyles.body2
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SelectedGreen)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (title == "العربية" || title == "English") "✓" else "✓",
                        color = Color.White
                    )
                }
            }
        }
    }
}
