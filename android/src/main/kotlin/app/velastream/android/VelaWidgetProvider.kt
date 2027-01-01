package app.velastream.android

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * Liquid Glass Home Screen Widget: shows the active song/video and lets the user
 * play/pause or skip tracks directly from the Android home screen.
 */
class VelaWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) appWidgetManager.updateAppWidget(id, buildViews(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val app = (context.applicationContext as? TubeApp) ?: return
        val state = app.state
        when (intent.action) {
            ACTION_PLAY_PAUSE -> {
                if (state.player.state.value.playing) state.player.pause() else state.player.play()
                updateAll(context)
            }
            ACTION_NEXT -> {
                state.playback.skipNext()
                updateAll(context)
            }
            ACTION_PREV -> {
                state.playback.previous()
                updateAll(context)
            }
        }
    }

    companion object {
        private const val ACTION_PLAY_PAUSE = "app.velastream.android.WIDGET_PLAY_PAUSE"
        private const val ACTION_NEXT = "app.velastream.android.WIDGET_NEXT"
        private const val ACTION_PREV = "app.velastream.android.WIDGET_PREV"

        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context) ?: return
            val ids = mgr.getAppWidgetIds(ComponentName(context, VelaWidgetProvider::class.java))
            if (ids.isEmpty()) return
            val views = buildViews(context)
            for (id in ids) mgr.updateAppWidget(id, views)
        }

        private fun actionIntent(context: Context, action: String, req: Int): PendingIntent {
            val i = Intent(context, VelaWidgetProvider::class.java).setAction(action)
            return PendingIntent.getBroadcast(
                context, req, i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.vela_widget)
            val app = context.applicationContext as? TubeApp
            val state = app?.state
            val pb = state?.playback
            val ps = state?.player?.state?.value
            val song = pb?.song
            val video = pb?.video
            val title = song?.title?.ifEmpty { video?.title ?: "" } ?: video?.title ?: ""
            val artist = song?.artist?.ifEmpty { video?.author ?: "" } ?: video?.author ?: ""
            val playing = ps?.playing == true

            views.setTextViewText(R.id.widget_status, if (title.isEmpty()) "VelaStream" else if (playing) "VelaStream · Playing" else "VelaStream · Paused")
            views.setTextViewText(R.id.widget_title, title.ifEmpty { "Tap to open VelaStream" })
            views.setTextViewText(R.id.widget_artist, artist.ifEmpty { "Nothing playing" })
            views.setImageViewResource(R.id.widget_play, if (playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)

            val open = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            views.setOnClickPendingIntent(R.id.widget_prev, actionIntent(context, ACTION_PREV, 1))
            views.setOnClickPendingIntent(R.id.widget_play, actionIntent(context, ACTION_PLAY_PAUSE, 2))
            views.setOnClickPendingIntent(R.id.widget_next, actionIntent(context, ACTION_NEXT, 3))
            return views
        }
    }
}
