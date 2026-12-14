package com.artem.glasswidgets.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.widget.RemoteViews
import com.artem.glasswidgets.R
import com.artem.glasswidgets.data.SettingsRepository
import com.artem.glasswidgets.render.GlassBackgroundRenderer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DigitalClockWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val ids = if (appWidgetIds.isEmpty()) {
            appWidgetManager.getAppWidgetIds(android.content.ComponentName(context, DigitalClockWidget::class.java))
        } else appWidgetIds

        val config = SettingsRepository(context).getConfigSync()
        val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val dateText = SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(Date())

        val clockIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS)
        val pendingIntent = PendingIntent.getActivity(
            context, 101, clockIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        ids.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_digital_clock)
            val bg = GlassBackgroundRenderer.createWidgetBackground(480, 220, config)
            views.setImageViewBitmap(R.id.widget_bg, bg)
            views.setTextViewText(R.id.tv_time, timeText)
            views.setTextViewText(R.id.tv_date, dateText)
            views.setTextColor(R.id.tv_time, config.textColor.toInt())
            views.setTextColor(R.id.tv_date, config.accentColor.toInt())
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}

