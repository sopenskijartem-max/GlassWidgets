package com.artem.glasswidgets.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.RemoteViews
import com.artem.glasswidgets.R
import com.artem.glasswidgets.data.SettingsRepository
import com.artem.glasswidgets.render.GlassBackgroundRenderer

class BatteryWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val ids = if (appWidgetIds.isEmpty()) {
            appWidgetManager.getAppWidgetIds(android.content.ComponentName(context, BatteryWidget::class.java))
        } else appWidgetIds

        val config = SettingsRepository(context).getConfigSync()
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0

        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val batterySettingsIntent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
        val pendingIntent = PendingIntent.getActivity(
            context, 104, batterySettingsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        ids.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_battery)
            val bg = GlassBackgroundRenderer.createWidgetBackground(320, 190, config)
            views.setImageViewBitmap(R.id.widget_bg, bg)
            views.setTextViewText(R.id.tv_battery_percent, "$pct%")
            views.setTextViewText(
                R.id.tv_battery_status,
                if (isCharging) "Charging" else "Battery"
            )
            views.setTextColor(R.id.tv_battery_percent, config.textColor.toInt())
            views.setTextColor(R.id.tv_battery_status, config.accentColor.toInt())
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}

