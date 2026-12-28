package com.g5j.yourstatusdiscord.feature.settings

import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.g5j.yourstatusdiscord.monitoring.PresenceSettingsStore
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data class LauncherApp(val packageName:String,val label:String,val icon:androidx.compose.ui.graphics.ImageBitmap)

@Composable
fun SettingsScreen(isArabic:Boolean,language:String,theme:String,onLanguageChange:(String)->Unit,onThemeChange:(String)->Unit) {
    Column(verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Card(Modifier.fillMaxWidth(),cornerRadius=20.dp,insideMargin=PaddingValues(18.dp)) {
            Text(if(isArabic) "اللغة" else "Language",style=MiuixTheme.textStyles.title2)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Button(modifier=Modifier.weight(1f),enabled=language!="ar",onClick={onLanguageChange("ar")}){Text("العربية")}
                Button(modifier=Modifier.weight(1f),enabled=language!="en",onClick={onLanguageChange("en")}){Text("English")}
            }
        }
        Card(Modifier.fillMaxWidth(),cornerRadius=20.dp,insideMargin=PaddingValues(18.dp)) {
            Text(if(isArabic) "المظهر" else "Appearance",style=MiuixTheme.textStyles.title2)
            Spacer(Modifier.height(8.dp))
            Text(if(isArabic) "اختر مظهر التطبيق أو اجعله يتبع إعدادات الجهاز." else "Choose the app appearance or follow your device settings.",color=MiuixTheme.colorScheme.onSurfaceVariantSummary)
            Spacer(Modifier.height(10.dp))
            ThemeChoice(if(isArabic) "حسب النظام" else "System default",theme=="system"){onThemeChange("system")}
            ThemeChoice(if(isArabic) "فاتح" else "Light",theme=="light"){onThemeChange("light")}
            ThemeChoice(if(isArabic) "داكن" else "Dark",theme=="dark"){onThemeChange("dark")}
            ThemeChoice(if(isArabic) "ألوان ديناميكية" else "Dynamic colors",theme=="dynamic"){onThemeChange("dynamic")}
        }
        Card(Modifier.fillMaxWidth(),cornerRadius=20.dp,insideMargin=PaddingValues(18.dp)) {
            Text(if(isArabic) "الخصوصية ومعلومات التطبيق" else "Privacy & about",style=MiuixTheme.textStyles.title2)
            Spacer(Modifier.height(8.dp))
            Text(if(isArabic) "قواعد التخصيص والاستثناءات تُحفظ محليًا على جهازك، ولا تُرفع قائمة تطبيقاتك إلى خادم YourStatusDiscord." else "Customization rules and exclusions are stored locally. Your installed-app list is not uploaded to a YourStatusDiscord server.",color=MiuixTheme.colorScheme.onSurfaceVariantSummary)
            Spacer(Modifier.height(14.dp))
            Text(if(isArabic) "حول التطبيق" else "About",style=MiuixTheme.textStyles.title3)
            Text("YourStatusDiscord • 0.1.0",color=MiuixTheme.colorScheme.onSurfaceVariantSummary)
        }
    }
}

@Composable
private fun ThemeChoice(title:String,selected:Boolean,onClick:()->Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick=onClick).padding(horizontal=8.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
        Text(title,style=MiuixTheme.textStyles.body1)
        Box(Modifier.size(20.dp).clip(RoundedCornerShape(50)).background(animateColorAsState(if(selected) Color(0xFF2388E8) else MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha=.22f), tween(200), label="theme-choice-color").value),contentAlignment=Alignment.Center) {
            if(selected) Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(Color.White))
        }
    }
}

@Composable
fun AppCustomizationScreen(isArabic:Boolean) {
    val context=LocalContext.current
    val store=remember(context){PresenceSettingsStore(context)}
    val apps=remember(context) {
        val intent=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        context.packageManager.queryIntentActivities(intent,PackageManager.MATCH_DEFAULT_ONLY)
            .mapNotNull { info ->
                val pkg=info.activityInfo?.packageName ?: return@mapNotNull null
                if(pkg==context.packageName) return@mapNotNull null
                val icon=runCatching{info.loadIcon(context.packageManager).toBitmap(112,112).asImageBitmap()}.getOrNull() ?: return@mapNotNull null
                LauncherApp(pkg,info.loadLabel(context.packageManager).toString(),icon)
            }.distinctBy{it.packageName}.sortedBy{it.label.lowercase()}
    }
    var selectedPackage by rememberSaveable{mutableStateOf<String?>(null)}
    val selected=apps.firstOrNull{it.packageName==selectedPackage}
    if(selected==null) {
        Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text(if(isArabic) "اختر تطبيقًا لتخصيص حالته في Discord" else "Choose an app to customize its Discord presence",color=MiuixTheme.colorScheme.onSurfaceVariantSummary)
            Text(apps.size.toString()+(if(isArabic) " تطبيقًا" else " apps"),style=MiuixTheme.textStyles.body2,color=MiuixTheme.colorScheme.onSurfaceVariantSummary)
            apps.forEachIndexed { index, app ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(220, delayMillis = (index.coerceAtMost(12) * 16))) +
                        slideInVertically(tween(220, delayMillis = (index.coerceAtMost(12) * 16))) { it / 10 }
                ) {
                Button(modifier=Modifier.fillMaxWidth(),onClick={selectedPackage=app.packageName}) {
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                        Image(app.icon,null,Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)))
                        Column(Modifier.weight(1f).padding(start=12.dp)) {
                            Text(app.label,maxLines=1,overflow=TextOverflow.Ellipsis,style=MiuixTheme.textStyles.body1)
                            Text(app.packageName,maxLines=1,overflow=TextOverflow.Ellipsis,color=MiuixTheme.colorScheme.onSurfaceVariantSummary,style=MiuixTheme.textStyles.body2)
                        }
                    }
                }
                }
            }
        }
    } else {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 12 },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 16 }
        ) {
            AppRuleEditor(selected,store,isArabic){selectedPackage=null}
        }
    }
}

@Composable
private fun AppRuleEditor(app:LauncherApp,store:PresenceSettingsStore,isArabic:Boolean,onBack:()->Unit) {
    var rule by remember(app.packageName){mutableStateOf(store.ruleFor(app.packageName))}
    val detection=remember(app.packageName,app.label){store.detectGame(app.packageName,app.label)}
    Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Button(onClick=onBack){Text(if(isArabic) "← رجوع إلى التطبيقات" else "← Back to apps")}
        Row(verticalAlignment=Alignment.CenterVertically) {
            Image(app.icon,null,Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)))
            Column(Modifier.weight(1f).padding(start=12.dp)) {
                Text(app.label,style=MiuixTheme.textStyles.title2,maxLines=1,overflow=TextOverflow.Ellipsis)
                Text(app.packageName,style=MiuixTheme.textStyles.body2,color=MiuixTheme.colorScheme.onSurfaceVariantSummary,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
        Card(Modifier.fillMaxWidth(),cornerRadius=18.dp,insideMargin=PaddingValues(16.dp)) {
            Text(if(isArabic) "سلوك الحالة" else "Presence behavior",style=MiuixTheme.textStyles.title3)
            Spacer(Modifier.height(8.dp))
            ToggleRow(if(isArabic) "استثناء التطبيق" else "Exclude app",if(isArabic) "لا تعرض هذا التطبيق في Discord" else "Do not show this app on Discord",rule.excluded) {
                store.setExcluded(app.packageName,it); rule=rule.copy(excluded=it)
            }
            RuleDivider()
            ToggleRow(if(isArabic) "إخفاء اسم التطبيق" else "Hide app name",if(isArabic) "أخفِ اسم التطبيق من تفاصيل الحالة" else "Hide the app name from presence details",rule.hideName) {
                store.setHideName(app.packageName,it); rule=rule.copy(hideName=it)
            }
            RuleDivider()
            Text(
                (if(isArabic) { if(detection.isGame) "مصنّف كلعبة" else "غير مصنّف كلعبة" } else { if(detection.isGame) "Classified as a game" else "Not classified as a game" })+
                    (if(isArabic) " • نتيجة الكشف " else " • Detection score ")+detection.confidencePercent+"/100",
                Modifier.padding(top=10.dp),color=MiuixTheme.colorScheme.onSurfaceVariantSummary,style=MiuixTheme.textStyles.body2
            )
        }
        Card(Modifier.fillMaxWidth(),cornerRadius=18.dp,insideMargin=PaddingValues(16.dp)) {
            Text(if(isArabic) "نص الحالة المخصص" else "Custom presence text",style=MiuixTheme.textStyles.title3)
            RuleTextInput(if(isArabic) "اسم النشاط" else "Activity name",rule.customName,if(isArabic) "تلقائي حسب نوع التطبيق" else "Automatic by app type") {
                store.setCustomName(app.packageName,it);rule=rule.copy(customName=it)
            }
            RuleDivider()
            RuleTextInput(if(isArabic) "التفاصيل" else "Details",rule.customDetails,if(isArabic) "التفاصيل الافتراضية" else "Default details") {
                store.setCustomDetails(app.packageName,it);rule=rule.copy(customDetails=it)
            }
            RuleDivider()
            RuleTextInput(if(isArabic) "الحالة الثانوية" else "State",rule.customState,if(isArabic) "اختياري" else "Optional") {
                store.setCustomState(app.packageName,it);rule=rule.copy(customState=it)
            }
        }
    }
}

@Composable
private fun ToggleRow(title:String,summary:String,checked:Boolean,onCheckedChange:(Boolean)->Unit) {
    Row(Modifier.fillMaxWidth().animateContentSize(tween(220)).padding(vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end=12.dp)) {
            Text(title,style=MiuixTheme.textStyles.body1)
            Text(summary,style=MiuixTheme.textStyles.body2,color=MiuixTheme.colorScheme.onSurfaceVariantSummary)
        }
        Switch(checked=checked,onCheckedChange=onCheckedChange)
    }
}

@Composable
private fun RuleTextInput(label:String,value:String,placeholder:String,onValueChange:(String)->Unit) {
    Column(Modifier.fillMaxWidth().animateContentSize(tween(220)).padding(vertical=9.dp)) {
        Text(label,style=MiuixTheme.textStyles.body2)
        BasicTextField(value=value,onValueChange={onValueChange(it.take(128))},modifier=Modifier.fillMaxWidth().padding(top=7.dp,bottom=3.dp),textStyle=MiuixTheme.textStyles.body1) { inner ->
            Box {
                if(value.isEmpty()) Text(placeholder,color=MiuixTheme.colorScheme.onSurfaceVariantSummary,style=MiuixTheme.textStyles.body1)
                inner()
            }
        }
    }
}

@Composable
private fun RuleDivider() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha=.14f)))
}
