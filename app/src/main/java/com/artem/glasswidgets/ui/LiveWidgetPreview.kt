package com.artem.glasswidgets.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artem.glasswidgets.model.PreviewWidgetType
import com.artem.glasswidgets.model.WidgetConfig
import com.artem.glasswidgets.model.WidgetStyle
import com.artem.glasswidgets.render.GlassBackgroundRenderer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiveWidgetPreview(
    previewType: PreviewWidgetType,
    config: WidgetConfig,
    modifier: Modifier = Modifier
) {
    val accent = Color(config.accentColor)
    val textColor = Color(config.textColor)
    val isNothing = config.style == WidgetStyle.NOTHING
    val fontFamily = if (isNothing) FontFamily.Monospace else FontFamily.SansSerif
    val shape = when (config.style) {
        WidgetStyle.LIQUID_GLASS -> RoundedCornerShape(24.dp)
        WidgetStyle.ONE_UI -> RoundedCornerShape(28.dp)
        WidgetStyle.MATERIAL_YOU -> RoundedCornerShape(34.dp)
        WidgetStyle.NOTHING -> RoundedCornerShape(16.dp)
    }

    val density = LocalDensity.current
    val widthPx = with(density) { 320.dp.roundToPx() }
    val heightPx = when (previewType) {
        PreviewWidgetType.FAVORITE_APPS -> {
            val count = config.favoritePackages.size.coerceIn(2, 8)
            with(density) { (if (count <= 4) 84.dp else 148.dp).roundToPx() }
        }
        PreviewWidgetType.CALENDAR -> with(density) { 150.dp.roundToPx() }
        else -> with(density) { 126.dp.roundToPx() }
    }

    val bgBitmap = remember(widthPx, heightPx, config) {
        GlassBackgroundRenderer.createWidgetBackground(widthPx, heightPx, config).asImageBitmap()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.45f),
                        Color(0xFF1E293B),
                        Color(0xFF090D16)
                    )
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(with(density) { heightPx.toDp() })
                .clip(shape)
                .then(
                    if (config.style == WidgetStyle.LIQUID_GLASS && config.edgeHighlight > 0f) {
                        Modifier.border(
                            width = (1.5f * config.edgeHighlight).coerceAtLeast(0.5f).dp,
                            color = Color.White.copy(alpha = (0.85f * config.edgeHighlight).coerceIn(0f, 1f)),
                            shape = shape
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = bgBitmap,
                contentDescription = "Widget preview background",
                modifier = Modifier.fillMaxSize()
            )

            when (previewType) {
                PreviewWidgetType.DIGITAL_CLOCK -> {
                    val now = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
                    val dayStr = remember { SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(Date()) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = now,
                            color = textColor,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily
                        )
                        Text(
                            text = dayStr,
                            color = accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily
                        )
                    }
                }

                PreviewWidgetType.ANALOG_CLOCK -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.25f))
                                .border(2.dp, accent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Analog clock dial",
                                tint = textColor,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Analog Clock",
                                color = textColor,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily
                            )
                            Text(
                                text = config.style.label,
                                color = accent,
                                fontSize = 13.sp,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }

                PreviewWidgetType.CALENDAR -> {
                    val month = remember { SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(Date()) }
                    val dayNum = remember { SimpleDateFormat("d", Locale.ENGLISH).format(Date()) }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = month.uppercase(Locale.ENGLISH),
                            color = accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = dayNum,
                                color = textColor,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = fontFamily
                            )
                            Text(
                                text = "Today's schedule & events ready",
                                color = textColor.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }

                PreviewWidgetType.MUSIC -> {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.28f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = textColor)
                            }
                            Column {
                                Text(
                                    text = "Midnight Drive",
                                    color = textColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = fontFamily,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Active Player",
                                    color = textColor.copy(alpha = 0.75f),
                                    fontSize = 12.sp,
                                    fontFamily = fontFamily,
                                    maxLines = 1
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = textColor)
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = Color.Black)
                            }
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = textColor)
                        }
                    }
                }

                PreviewWidgetType.BATTERY -> {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "BATTERY LEVEL",
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily
                            )
                            Text(
                                text = "84%",
                                color = textColor,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = "Battery icon",
                            tint = accent,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                PreviewWidgetType.FAVORITE_APPS -> {
                    val count = config.favoritePackages.size.coerceIn(2, 8)
                    val rows = if (count <= 4) 1 else 2
                    val perRow = if (count <= 4) count else ((count + 1) / 2)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (c in 0 until perRow) {
                                    val idx = r * perRow + c
                                    if (idx < count) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(accent.copy(alpha = 0.25f))
                                                .border(1.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Apps,
                                                contentDescription = null,
                                                tint = textColor,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

