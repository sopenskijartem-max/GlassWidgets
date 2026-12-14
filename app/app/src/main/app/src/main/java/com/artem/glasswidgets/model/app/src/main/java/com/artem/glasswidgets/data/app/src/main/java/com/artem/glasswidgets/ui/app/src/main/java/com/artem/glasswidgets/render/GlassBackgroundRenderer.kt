package com.artem.glasswidgets.render

import android.graphics.*
import com.artem.glasswidgets.model.WidgetConfig
import com.artem.glasswidgets.model.WidgetStyle

object GlassBackgroundRenderer {

    fun createWidgetBackground(
        width: Int,
        height: Int,
        config: WidgetConfig,
        cornerRadiusDp: Float? = null
    ): Bitmap {
        val w = width.coerceAtLeast(64)
        val h = height.coerceAtLeast(64)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val alphaByte = (config.opacity * 255).toInt().coerceIn(12, 245)
        val accent = config.accentColor.toInt()
        val edgeAlpha = (config.edgeHighlight * 255).toInt().coerceIn(0, 255)

        when (config.style) {
            WidgetStyle.LIQUID_GLASS -> {
                val radius = cornerRadiusDp ?: (minOf(w, h) * 0.24f)
                val rect = RectF(2f, 2f, w - 2f, h - 2f)

                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, w.toFloat(), h.toFloat(),
                        intArrayOf(
                            Color.argb(alphaByte, 255, 255, 255),
                            Color.argb((alphaByte * 0.65f).toInt(), Color.red(accent), Color.green(accent), Color.blue(accent)),
                            Color.argb((alphaByte * 0.45f).toInt(), 210, 230, 255)
                        ),
                        floatArrayOf(0f, 0.55f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(rect, radius, radius, fillPaint)

                if (edgeAlpha > 0) {
                    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = (minOf(w, h) * 0.018f).coerceIn(2.5f, 9f)
                        shader = LinearGradient(
                            0f, 0f, w.toFloat(), h.toFloat(),
                            intArrayOf(
                                Color.argb(edgeAlpha, 255, 255, 255),
                                Color.argb((edgeAlpha * 0.35f).toInt(), Color.red(accent), Color.green(accent), Color.blue(accent)),
                                Color.argb((edgeAlpha * 0.85f).toInt(), 255, 255, 255)
                            ),
                            floatArrayOf(0f, 0.5f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRoundRect(rect, radius, radius, strokePaint)

                    val sheenRect = RectF(6f, 6f, w - 6f, h * 0.45f)
                    val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, sheenRect.top, 0f, sheenRect.bottom,
                            Color.argb((edgeAlpha * 0.35f).toInt(), 255, 255, 255),
                            Color.TRANSPARENT,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRoundRect(sheenRect, radius * 0.8f, radius * 0.8f, sheenPaint)
                }
            }

            WidgetStyle.ONE_UI -> {
                val radius = cornerRadiusDp ?: (minOf(w, h) * 0.28f)
                val rect = RectF(1f, 1f, w - 1f, h - 1f)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(alphaByte, 32, 34, 42)
                }
                canvas.drawRoundRect(rect, radius, radius, paint)

                val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    color = Color.argb((alphaByte * 0.4f).toInt().coerceIn(10, 120), Color.red(accent), Color.green(accent), Color.blue(accent))
                }
                canvas.drawRoundRect(rect, radius, radius, border)
            }

            WidgetStyle.MATERIAL_YOU -> {
                val radius = cornerRadiusDp ?: (minOf(w, h) * 0.34f)
                val rect = RectF(1f, 1f, w - 1f, h - 1f)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(
                        alphaByte,
                        (Color.red(accent) * 0.35f + 24f).toInt().coerceIn(0, 255),
                        (Color.green(accent) * 0.35f + 28f).toInt().coerceIn(0, 255),
                        (Color.blue(accent) * 0.35f + 36f).toInt().coerceIn(0, 255)
                    )
                }
                canvas.drawRoundRect(rect, radius, radius, paint)
            }

            WidgetStyle.NOTHING -> {
                val radius = cornerRadiusDp ?: 28f
                val rect = RectF(2f, 2f, w - 2f, h - 2f)
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(alphaByte, 14, 14, 16)
                }
                canvas.drawRoundRect(rect, radius, radius, bgPaint)

                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((alphaByte * 0.35f).toInt().coerceIn(15, 90), 255, 255, 255)
                }
                val step = 18f
                var x = step
                while (x < w - step * 0.5f) {
                    var y = step
                    while (y < h - step * 0.5f) {
                        canvas.drawCircle(x, y, 2f, dotPaint)
                        y += step
                    }
                    x += step
                }

                val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.5f
                    color = Color.argb((alphaByte * 0.8f).toInt().coerceIn(30, 210), 255, 255, 255)
                }
                canvas.drawRoundRect(rect, radius, radius, outline)

                canvas.drawCircle(w - 22f, 22f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                })
            }
        }

        return bitmap
    }
}

