package com.artem.glasswidgets

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.artem.glasswidgets.data.SettingsRepository
import com.artem.glasswidgets.model.HapticStrength
import com.artem.glasswidgets.model.PreviewWidgetType
import com.artem.glasswidgets.model.WidgetConfig
import com.artem.glasswidgets.model.WidgetStyle
import com.artem.glasswidgets.service.MediaListenerService
import com.artem.glasswidgets.ui.GlassCard
import com.artem.glasswidgets.ui.HapticManager
import com.artem.glasswidgets.ui.LiquidGlassBackdrop
import com.artem.glasswidgets.ui.LiveWidgetPreview
import com.artem.glasswidgets.widgets.*
import kotlinx.coroutines.launch

data class InstalledAppItem(
    val packageName: String,
    val label: String
)

private val PRESET_ACCENTS = listOf(
    0xFF38BDF8L,
    0xFFA855F7L,
    0xFF10B981L,
    0xFFF59E0BL,
    0xFFEF4444L,
    0xFFEC4899L,
    0xFF6366F1L,
    0xFFFFFFFFL
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = SettingsRepository(this)

        setContent {
            val savedConfig by repository.configFlow.collectAsState(initial = repository.getConfigSync())
            var draftConfig by remember(savedConfig) { mutableStateOf(savedConfig) }
            var previewType by remember { mutableStateOf(PreviewWidgetType.DIGITAL_CLOCK) }
            val scope = rememberCoroutineScope()
            val context = LocalContext.current

            var hasCalendarPermission by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
                        PackageManager.PERMISSION_GRANTED
                )
            }
            var hasNotificationAccess by remember {
                mutableStateOf(isNotificationListenerEnabled(context))
            }

            val calendarLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasCalendarPermission = granted
                HapticManager.trigger(context, draftConfig.hapticStrength)
            }

            val installedApps = remember {
                loadInstalledApps(context)
            }

            LiquidGlassBackdrop(accentColor = Color(draftConfig.accentColor)) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                ) {
                    item {
                        Text(
                            text = "GlassWidgets",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Liquid Glass Studio & Live Widget Preview",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                    }

                    item {
                        GlassCard(accentColor = Color(draftConfig.accentColor)) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Live Preview",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PreviewWidgetType.entries.forEach { type ->
                                        val selected = type == previewType
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                HapticManager.trigger(context, draftConfig.hapticStrength)
                                                previewType = type
                                            },
                                            label = { Text(type.label, maxLines = 1) }
                                        )
                                    }
                                }

                                LiveWidgetPreview(
                                    previewType = previewType,
                                    config = draftConfig
                                )
                            }
                        }
                    }

                    item {
                        GlassCard(accentColor = Color(draftConfig.accentColor)) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Style & Colors",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WidgetStyle.entries.forEach { style ->
                                        val selected = style == draftConfig.style
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                HapticManager.trigger(context, draftConfig.hapticStrength)
                                                draftConfig = draftConfig.copy(style = style)
                                            },
                                            label = { Text(style.label, maxLines = 1) }
                                        )
                                    }
                                }

                                Text(
                                    text = "Accent Color",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 13.sp
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PRESET_ACCENTS.forEach { colorHex ->
                                        val isSelected = draftConfig.accentColor == colorHex
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(Color(colorHex))
                                                .border(
                                                    width = if (isSelected) 3.dp else 1.dp,
                                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    HapticManager.trigger(context, draftConfig.hapticStrength)
                                                    draftConfig = draftConfig.copy(accentColor = colorHex)
                                                }
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "White Text" to 0xFFFFFFFFL,
                                        "Dark Text" to 0xFF111827L
                                    ).forEach { (label, hex) ->
                                        FilterChip(
                                            selected = draftConfig.textColor == hex,
                                            onClick = {
                                                HapticManager.trigger(context, draftConfig.hapticStrength)
                                                draftConfig = draftConfig.copy(textColor = hex)
                                            },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(accentColor = Color(draftConfig.accentColor)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                val opacityTitle = if (draftConfig.style == WidgetStyle.LIQUID_GLASS) {
                                    "Glass Opacity: ${(draftConfig.opacity * 100).toInt()}%"
                                } else {
                                    "Blur / Surface Opacity: ${(draftConfig.opacity * 100).toInt()}%"
                                }

                                Text(
                                    text = opacityTitle,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Slider(
                                    value = draftConfig.opacity,
                                    onValueChange = { value ->
                                        draftConfig = draftConfig.copy(opacity = value)
                                    },
                                    onValueChangeFinished = {
                                        HapticManager.trigger(context, draftConfig.hapticStrength)
                                    },
                                    valueRange = 0.05f..0.95f
                                )

                                if (draftConfig.style == WidgetStyle.LIQUID_GLASS) {
                                    Text(
                                        text = "Edge Highlights & Refraction: ${(draftConfig.edgeHighlight * 100).toInt()}%",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Slider(
                                        value = draftConfig.edgeHighlight,
                                        onValueChange = { value ->
                                            draftConfig = draftConfig.copy(edgeHighlight = value)
                                        },
                                        onValueChangeFinished = {
                                            HapticManager.trigger(context, draftConfig.hapticStrength)
                                        },
                                        valueRange = 0f..1f
                                    )
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(accentColor = Color(draftConfig.accentColor)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "App Haptic Feedback (App Only)",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    HapticStrength.entries.forEach { strength ->
                                        FilterChip(
                                            selected = draftConfig.hapticStrength == strength,
                                            onClick = {
                                                draftConfig = draftConfig.copy(hapticStrength = strength)
                                                HapticManager.trigger(context, strength)
                                            },
                                            label = { Text(strength.label) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(accentColor = Color(draftConfig.accentColor)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Widget Data Access",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (hasCalendarPermission) "Calendar: Granted" else "Calendar: Required",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 13.sp
                                    )
                                    Button(
                                        onClick = {
                                            HapticManager.trigger(context, draftConfig.hapticStrength)
                                            calendarLauncher.launch(Manifest.permission.READ_CALENDAR)
                                        }
                                    ) {
                                        Text(if (hasCalendarPermission) "Recheck" else "Allow")
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (hasNotificationAccess) "Media Controls: Enabled" else "Media Controls: Needs Access",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 13.sp
                                    )
                                    Button(
                                        onClick = {
                                            HapticManager.trigger(context, draftConfig.hapticStrength)
                                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                                        }
                                    ) {
                                        Text("Open Settings")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(accentColor = Color(draftConfig.accentColor)) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val count = draftConfig.favoritePackages.size
                                val gridHint = when {
                                    count < 2 -> "Select at least 2 apps (up to 8)"
                                    count <= 4 -> "Grid layout: 1x$count ($count in a row)"
                                    count <= 6 -> "Grid layout: 2x3"
                                    else -> "Grid layout: 2x4"
                                }
                                Text(
                                    text = "Favorite Apps ($count / 8)",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = gridHint,
                                    color = Color(draftConfig.accentColor),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    items(installedApps, key = { it.packageName }) { app ->
                        val isChecked = draftConfig.favoritePackages.contains(app.packageName)
                        val canSelectMore = draftConfig.favoritePackages.size < 8 || isChecked

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = if (isChecked) 0.14f else 0.06f))
                                .clickable(enabled = canSelectMore) {
                                    HapticManager.trigger(context, draftConfig.hapticStrength)
                                    val updated = if (isChecked) {
                                        draftConfig.favoritePackages - app.packageName
                                    } else {
                                        (draftConfig.favoritePackages + app.packageName).take(8)
                                    }
                                    draftConfig = draftConfig.copy(favoritePackages = updated)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.packageName,
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Checkbox(
                                checked = isChecked,
                                enabled = canSelectMore,
                                onCheckedChange = null
                            )
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                HapticManager.trigger(context, draftConfig.hapticStrength)
                                scope.launch {
                                    repository.saveConfig(draftConfig)
                                    refreshAllWidgets(context)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(
                                text = "Apply to Widgets",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
    }
}

private fun isNotificationListenerEnabled(context: android.content.Context): Boolean {
    val cn = ComponentName(context, MediaListenerService::class.java)
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    return flat != null && flat.contains(cn.flattenToString())
}

private fun loadInstalledApps(context: android.content.Context): List<InstalledAppItem> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }
    @Suppress("DEPRECATION")
    val resolveInfos = pm.queryIntentActivities(intent, 0)
    return resolveInfos
        .map { ri ->
            InstalledAppItem(
                packageName = ri.activityInfo.packageName,
                label = ri.loadLabel(pm).toString()
            )
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
}

fun refreshAllWidgets(context: android.content.Context) {
    val receivers = listOf(
        DigitalClockWidget::class.java,
        AnalogClockWidget::class.java,
        CalendarWidget::class.java,
        MusicWidget::class.java,
        BatteryWidget::class.java,
        FavoriteAppsWidget::class.java
    )
    receivers.forEach { cls ->
        val intent = Intent(context, cls).apply {
            action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
        }
        context.sendBroadcast(intent)
    }
}

