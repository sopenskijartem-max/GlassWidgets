package com.artem.glasswidgets.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.artem.glasswidgets.R
import com.artem.glasswidgets.data.SettingsRepository
import com.artem.glasswidgets.render.GlassBackgroundRenderer
import com.artem.glasswidgets.service.MediaListenerService

class MusicWidget : AppWidgetProvider() {

    companion object {
        const val ACTION_TOGGLE = "com.artem.glasswidgets.ACTION_MUSIC_TOGGLE"
        const val ACTION_NEXT = "com.artem.glasswidgets.ACTION_MUSIC_NEXT"
        const val ACTION_PREV = "com.artem.glasswidgets.ACTION_MUSIC_PREV"
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TOGGLE -> MediaListenerService.togglePlayPause(context)
            ACTION_NEXT -> MediaListenerService.skipNext(context)
            ACTION_PREV -> MediaListenerService.skipPrevious(context)
            AppWidgetManager.ACTION_APPWIDGET_UPDATE -> {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(android.content.ComponentName(context, MusicWidget::class.java))
                onUpdate(context, mgr, ids)
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val ids = if (appWidgetIds.isEmpty()) {
            appWidgetManager.getAppWidgetIds(android.content.ComponentName(context, MusicWidget::class.java))
        } else appWidgetIds

        val config = SettingsRepository(context).getConfigSync()
        val snap = MediaListenerService.getSnapshot()

        val prevPending = PendingIntent.getBroadcast(
            context, 201,
            Intent(context, MusicWidget::class.java).apply { action = ACTION_PREV },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val togglePending = PendingIntent.getBroadcast(
            context, 202,
            Intent(context, MusicWidget::class.java).apply { action = ACTION_TOGGLE },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextPending = PendingIntent.getBroadcast(
            context, 203,
            Intent(context, MusicWidget::class.java).apply { action = ACTION_NEXT },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        ids.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_music)
            val bg = GlassBackgroundRenderer.createWidgetBackground(520, 190, config)
            views.setImageViewBitmap(R.id.widget_bg, bg)
            views.setTextViewText(R.id.tv_track_title, snap.title)
            views.setTextViewText(R.id.tv_track_artist, snap.artist)
            views.setTextViewText(R.id.btn_play_pause, if (snap.isPlaying) "Pause" else "Play")
            views.setTextColor(R.id.tv_track_title, config.textColor.toInt())
            views.setTextColor(R.id.tv_track_artist, config.accentColor.toInt())
            views.setOnClickPendingIntent(R.id.btn_prev, prevPending)
            views.setOnClickPendingIntent(R.id.btn_play_pause, togglePending)
            views.setOnClickPendingIntent(R.id.btn_next, nextPending)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}

