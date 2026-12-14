package com.artem.glasswidgets.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.provider.AlarmClock
import android.widget.RemoteViews
import com.artem.glasswidgets.R
import com.artem.glasswidgets.data.SettingsRepository
import com.artem.glasswidgets.model.WidgetConfig
import com.artem.glasswidgets.render.GlassBackgroundRenderer
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

class AnalogClockWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val ids = if (appWidgetIds.isEmpty()) {
            appWidgetManager.getAppWidgetIds(android.content.ComponentName(context, AnalogClockWidget::class.java))
        } else appWidgetIds

        val config = SettingsRepository(context).getConfigSync()
        val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS)
        val pendingIntent = PendingIntent.getActivity(
            context, 102, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        ids.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_analog_clock)
            val bg = GlassBackgroundRenderer.createWidgetBackground(340, 340, config)
            val dial = drawAnalogDial(340, config)
            views.setImageViewBitmap(R.id.widget_bg, bg)
            views.setImageViewBitmap(R.id.iv_analog_dial, dial)
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun drawAnalogDial(size: Int, config: WidgetConfig): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = size / 2f
        val cy = size / 2f
        val radius = size * 0.40f
        val textColor = config.textColor.toInt()
        val accent = config.accentColor.toInt()

        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            strokeWidth = 4f
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30).toDouble())
            val inner = radius * 0.82f
            val outer = radius * 0.95f
            canvas.drawLine(
                cx + (sin(angle) * inner).toFloat(),
                cy - (cos(angle) * inner).toFloat(),
                cx + (sin(angle) * outer).toFloat(),
                cy - (cos(angle) * outer).toFloat(),
                tickPaint
            )
        }

        val now = Calendar.getInstance()
        val hour = now.get(Calendar.HOUR) + now.get(Calendar.MINUTE) / 60f
        val minute = now.get(Calendar.MINUTE) + now.get(Calendar.SECOND) / 60f

        val hourAngle = Math.toRadians((hour * 30f).toDouble())
        val minuteAngle = Math.toRadians((minute * 6f).toDouble())

        canvas.drawLine(
            cx, cy,
            cx + (sin(hourAngle) * radius * 0.52f).toFloat(),
            cy - (cos(hourAngle) * radius * 0.52f).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                strokeWidth = 10f
                strokeCap = Paint.Cap.ROUND
            }
        )

        canvas.drawLine(
            cx, cy,
            cx + (sin(minuteAngle) * radius * 0.78f).toFloat(),
            cy - (cos(minuteAngle) * radius * 0.78f).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                strokeWidth = 6f
                strokeCap = Paint.Cap.ROUND
            }
        )

        canvas.drawCircle(cx, cy, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })

        return bitmap
    }
}

