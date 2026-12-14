package com.artem.glasswidgets.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.RemoteViews
import com.artem.glasswidgets.R
import com.artem.glasswidgets.data.SettingsRepository
import com.artem.glasswidgets.render.GlassBackgroundRenderer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalendarWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val ids = if (appWidgetIds.isEmpty()) {
            appWidgetManager.getAppWidgetIds(android.content.ComponentName(context, CalendarWidget::class.java))
        } else appWidgetIds

        val config = SettingsRepository(context).getConfigSync()
        val monthYear = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(Date()).uppercase(Locale.ENGLISH)
        val dayNumber = SimpleDateFormat("d", Locale.ENGLISH).format(Date())
        val weekday = SimpleDateFormat("EEEE", Locale.ENGLISH).format(Date())
        val eventSummary = queryNextEvent(context) ?: "No upcoming events today"

        val startMillis = System.currentTimeMillis()
        val builder = CalendarContract.CONTENT_URI.buildUpon().appendPath("time")
        ContentUris.appendId(builder, startMillis)
        val calIntent = Intent(Intent.ACTION_VIEW).setData(builder.build())
        val pendingIntent = PendingIntent.getActivity(
            context, 103, calIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        ids.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_calendar)
            val bg = GlassBackgroundRenderer.createWidgetBackground(480, 260, config)
            views.setImageViewBitmap(R.id.widget_bg, bg)
            views.setTextViewText(R.id.tv_month, monthYear)
            views.setTextViewText(R.id.tv_day_num, dayNumber)
            views.setTextViewText(R.id.tv_weekday, weekday)
            views.setTextViewText(R.id.tv_next_event, eventSummary)
            views.setTextColor(R.id.tv_month, config.accentColor.toInt())
            views.setTextColor(R.id.tv_day_num, config.textColor.toInt())
            views.setTextColor(R.id.tv_weekday, config.textColor.toInt())
            views.setTextColor(R.id.tv_next_event, config.textColor.toInt())
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun queryNextEvent(context: Context): String? {
        return runCatching {
            val now = System.currentTimeMillis()
            val cursor = context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                arrayOf(CalendarContract.Events.TITLE, CalendarContract.Events.DTSTART),
                "${CalendarContract.Events.DTSTART} >= ?",
                arrayOf(now.toString()),
                "${CalendarContract.Events.DTSTART} ASC"
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    val title = it.getString(0) ?: "Event"
                    val start = it.getLong(1)
                    val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(start))
                    "$timeFmt — $title"
                } else null
            }
        }.getOrNull()
    }
}

