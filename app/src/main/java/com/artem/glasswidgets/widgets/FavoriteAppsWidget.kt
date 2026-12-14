package com.artem.glasswidgets.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.widget.RemoteViews
import com.artem.glasswidgets.R
import com.artem.glasswidgets.data.SettingsRepository
import com.artem.glasswidgets.render.GlassBackgroundRenderer

class FavoriteAppsWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val ids = if (appWidgetIds.isEmpty()) {
            appWidgetManager.getAppWidgetIds(android.content.ComponentName(context, FavoriteAppsWidget::class.java))
        } else appWidgetIds

        val config = SettingsRepository(context).getConfigSync()
        val selected = config.favoritePackages.take(8)
        val pm = context.packageManager

        val slotIds = listOf(
            R.id.app_slot_1, R.id.app_slot_2, R.id.app_slot_3, R.id.app_slot_4,
            R.id.app_slot_5, R.id.app_slot_6, R.id.app_slot_7, R.id.app_slot_8
        )

        ids.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_apps)
            val rowsCount = if (selected.size <= 4) 1 else 2
            val bgHeight = if (rowsCount == 1) 150 else 270
            val bg = GlassBackgroundRenderer.createWidgetBackground(560, bgHeight, config)
            views.setImageViewBitmap(R.id.widget_bg, bg)

            views.setViewVisibility(
                R.id.row_second,
                if (selected.size > 4) android.view.View.VISIBLE else android.view.View.GONE
            )

            slotIds.forEachIndexed { index, viewId ->
                if (index < selected.size) {
                    val pkg = selected[index]
                    val launchIntent = pm.getLaunchIntentForPackage(pkg)
                    if (launchIntent != null) {
                        val iconDrawable = runCatching { pm.getApplicationIcon(pkg) }.getOrNull()
                        val iconBitmap = iconDrawable?.let { drawableToBitmap(it, 112) }
                        if (iconBitmap != null) {
                            views.setImageViewBitmap(viewId, iconBitmap)
                        }
                        val pi = PendingIntent.getActivity(
                            context,
                            300 + index,
                            launchIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(viewId, pi)
                        views.setViewVisibility(viewId, android.view.View.VISIBLE)
                    } else {
                        views.setViewVisibility(viewId, android.view.View.GONE)
                    }
                } else {
                    views.setViewVisibility(viewId, android.view.View.GONE)
                }
            }

            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun drawableToBitmap(drawable: android.graphics.drawable.Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bmp
    }
}

