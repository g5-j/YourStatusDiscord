package com.g5j.yourstatusdiscord.feature.settings

import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.g5j.yourstatusdiscord.monitoring.AppPresenceRule
import com.g5j.yourstatusdiscord.monitoring.PresenceSettingsStore
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val SelectedGreen = Color(0xFF238636)

private data class LauncherApp(
    val packageName: String,
    val label: String
)

@Composable
fun SettingsScreen(
    isArabic: Boolean,
    language: String,
    theme: String,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (String) -> Unit
) {
    val context = LocalContext.current
    val presenceSettings = remember(context) { PresenceSettingsStore(context) }
    val launcherApps = remember(context) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            .mapNotNull { resolveInfo ->
                val packageName = resolveInfo.activityInfo?.packageName ?: return@mapNotNull null
                if (packageName == context.packageName) return@mapNotNull null
                LauncherApp(
                    packageName = packageName,
                    label = resolveInfo.loadLabel(context.packageManager).toString()
                )
            }
            .distinctBy(LauncherApp::packageName)
            .sortedBy { it.label.lowercase() }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(if (isArabic) "اللغة" else "Language", style = MiuixTheme.textStyles.title2)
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
                Button(modifier = Modifier.weight(1f), enabled = language != "ar", onClick = { onLanguageChange("ar") }) {
                    Text("العربية")
                }
                Button(modifier = Modifier.weight(1f), enabled = language != "en", onClick = { onLanguageChange("en") }) {
                    Text("English")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(if (isArabic) "المظهر" else "Appearance", style = MiuixTheme.textStyles.title2)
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
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(
                if (isArabic) "تخصيص حالة التطبيقات" else "App presence rules",
                style = MiuixTheme.textStyles.title2
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (isArabic) {
                    "خصص النص لكل تطبيق، أو استثنه من الحالة، أو أخفِ اسمه. التغييرات تُحفظ تلقائيًا."
                } else {
                    "Customize each app's status text, exclude it from Discord, or hide its name. Changes are saved automatically."
                },
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
            Spacer(Modifier.height(12.dp))
            Text(
                if (isArabic) "${launcherApps.size} تطبيقًا قابلًا للتشغيل" else "${launcherApps.size} launchable apps",
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                style = MiuixTheme.textStyles.body2
            )
        }

        launcherApps.forEach { app ->
            AppRuleEditor(
                app = app,
                store = presenceSettings,
                isArabic = isArabic
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(if (isArabic) "الخصوصية" else "Privacy", style = MiuixTheme.textStyles.title2)
            Spacer(Modifier.height(8.dp))
            Text(
                if (isArabic) {
                    "اكتشاف التطبيقات وإعدادات الاستثناء والتخصيص تُحفظ محليًا على جهازك. لا تُرفع قائمة تطبيقاتك إلى خادم YourStatusDiscord."
                } else {
                    "App detection, exclusions, and custom presence rules are stored locally. Your installed-app list is not uploaded to a YourStatusDiscord server."
                },
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(18.dp)
        ) {
            Text(if (isArabic) "حول التطبيق" else "About", style = MiuixTheme.textStyles.title2)
            Spacer(Modifier.height(8.dp))
            Text("YourStatusDiscord", style = MiuixTheme.textStyles.title3)
            Text(
                "Version 0.1.0",
                modifier = Modifier.padding(top = 3.dp),
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}

@Composable
private fun AppRuleEditor(
    app: LauncherApp,
    store: PresenceSettingsStore,
    isArabic: Boolean
) {
    var rule by remember(app.packageName) { mutableStateOf(store.ruleFor(app.packageName)) }
    val gameDetection = remember(app.packageName, app.label) {
        store.detectGame(app.packageName, app.label)
    }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        cornerRadius = 18.dp,
        insideMargin = PaddingValues(14.dp)
    ) {
        Text(
            app.label,
            style = MiuixTheme.textStyles.title3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            app.packageName,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.body2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            if (isArabic) {
                (if (gameDetection.isGame) "تم التعرف عليها كلعبة" else "لم تُصنّف كلعبة") +
                    " • مؤشر التصنيف ${gameDetection.confidencePercent}/100"
            } else {
                (if (gameDetection.isGame) "Detected as a game" else "Not classified as a game") +
                    " • Detection score ${gameDetection.confidencePercent}/100"
            },
            modifier = Modifier.padding(top = 4.dp),
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.body2
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val next = !rule.excluded
                    store.setExcluded(app.packageName, next)
                    rule = rule.copy(excluded = next)
                }
            ) {
                Text(
                    when {
                        rule.excluded && isArabic -> "مستثنى ✓"
                        rule.excluded -> "Excluded ✓"
                        isArabic -> "استثناء"
                        else -> "Exclude"
                    }
                )
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val next = !rule.hideName
                    store.setHideName(app.packageName, next)
                    rule = rule.copy(hideName = next)
                }
            ) {
                Text(
                    when {
                        rule.hideName && isArabic -> "الاسم مخفي ✓"
                        rule.hideName -> "Name hidden ✓"
                        isArabic -> "إخفاء الاسم"
                        else -> "Hide name"
                    }
                )
            }
        }
        RuleTextInput(
            label = if (isArabic) "اسم الحالة المخصص" else "Custom activity name",
            value = rule.customName,
            placeholder = if (isArabic) "تلقائي حسب نوع التطبيق" else "Automatic by app type",
            onValueChange = {
                store.setCustomName(app.packageName, it)
                rule = rule.copy(customName = it)
            }
        )
        RuleTextInput(
            label = if (isArabic) "التفاصيل" else "Details",
            value = rule.customDetails,
            placeholder = if (isArabic) "التفاصيل الافتراضية" else "Default details",
            onValueChange = {
                store.setCustomDetails(app.packageName, it)
                rule = rule.copy(customDetails = it)
            }
        )
        RuleTextInput(
            label = if (isArabic) "الحالة الثانوية" else "State",
            value = rule.customState,
            placeholder = if (isArabic) "اختياري" else "Optional",
            onValueChange = {
                store.setCustomState(app.packageName, it)
                rule = rule.copy(customState = it)
            }
        )
    }
}

@Composable
private fun RuleTextInput(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Text(label, style = MiuixTheme.textStyles.body2)
        BasicTextField(
            value = value,
            onValueChange = { onValueChange(it.take(128)) },
            modifier = Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 3.dp),
            textStyle = MiuixTheme.textStyles.body1,
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            style = MiuixTheme.textStyles.body1
                        )
                    }
                    innerTextField()
                }
            }
        )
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
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).animateContentSize(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        showIndication = true,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MiuixTheme.textStyles.body1)
                Text(
                    subtitle,
                    modifier = Modifier.padding(top = 3.dp),
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    style = MiuixTheme.textStyles.body2
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(SelectedGreen)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("✓", color = Color.White)
                }
            }
        }
    }
}
