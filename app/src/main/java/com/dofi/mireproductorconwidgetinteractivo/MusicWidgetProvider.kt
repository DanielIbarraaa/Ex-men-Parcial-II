package com.dofi.mireproductorconwidgetinteractivo.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.dofi.mireproductorconwidgetinteractivo.R
import com.dofi.mireproductorconwidgetinteractivo.PlayerService

class MusicWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val ACTION_WIDGET_PLAYPAUSE = "ACTION_WIDGET_PLAYPAUSE"
        private const val ACTION_WIDGET_STOP = "ACTION_WIDGET_STOP"
        const val ACTION_PLAYER_STATE = "com.dofi.mireproductorconwidgetinteractivo.ACTION_PLAYER_STATE"
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        Log.d("MusicWidget", "onUpdate called for ${appWidgetIds.size} widgets")

        // Cargar el último estado conocido
        val prefs = context.getSharedPreferences("WidgetState", Context.MODE_PRIVATE)
        val title = prefs.getString("title", "MiReproductor")
        val isPlaying = prefs.getBoolean("isPlaying", false)
        val albumArtUri = prefs.getString("albumArtUri", null)

        Log.d("MusicWidget", "Loaded state - Title: $title, Playing: $isPlaying")

        for (appWidgetId in appWidgetIds) {
            updateWidgetView(context, appWidgetManager, appWidgetId, title, isPlaying, albumArtUri)
        }
    }

    private fun updateWidgetView(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        title: String?,
        isPlaying: Boolean,
        albumArtUri: String?
    ) {
        Log.d("MusicWidget", "Updating widget $appWidgetId - Title: $title, Playing: $isPlaying")

        val views = RemoteViews(context.packageName, R.layout.widget_music)

        // 1. Título
        views.setTextViewText(R.id.widget_title, title ?: "MiReproductor")

        // 2. Iconos de Botones
        val playIcon = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        views.setImageViewResource(R.id.widget_playpause, playIcon)
        views.setImageViewResource(R.id.widget_stop, R.drawable.ic_stop)

        // 3. Carátula del Álbum
        if (!albumArtUri.isNullOrEmpty()) {
            try {
                views.setImageViewUri(R.id.widget_album_art, Uri.parse(albumArtUri))
                Log.d("MusicWidget", "Set album art: $albumArtUri")
            } catch (e: Exception) {
                Log.e("MusicWidget", "Error setting album art", e)
                views.setImageViewResource(R.id.widget_album_art, R.drawable.ic_music)
            }
        } else {
            views.setImageViewResource(R.id.widget_album_art, R.drawable.ic_music)
        }

        // 4. Configurar clics
        views.setOnClickPendingIntent(R.id.widget_playpause, getPendingIntent(context, ACTION_WIDGET_PLAYPAUSE))
        views.setOnClickPendingIntent(R.id.widget_stop, getPendingIntent(context, ACTION_WIDGET_STOP))

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action

        Log.d("MusicWidget", "onReceive - Action: $action")

        // Manejo del Broadcast desde el PlayerService
        if (action == ACTION_PLAYER_STATE) {
            val title = intent.getStringExtra("title")
            val isPlaying = intent.getBooleanExtra("isPlaying", false)
            val albumArtUri = intent.getStringExtra("albumArtUri")

            Log.d("MusicWidget", "Received player state - Title: $title, Playing: $isPlaying")

            // Guardar el estado en SharedPreferences
            context.getSharedPreferences("WidgetState", Context.MODE_PRIVATE).edit().apply {
                putString("title", title)
                putBoolean("isPlaying", isPlaying)
                putString("albumArtUri", albumArtUri)
                apply()
            }

            // Actualizar todos los widgets
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, MusicWidgetProvider::class.java))

            Log.d("MusicWidget", "Updating ${ids.size} widgets")

            for (id in ids) {
                updateWidgetView(context, appWidgetManager, id, title, isPlaying, albumArtUri)
            }
            return
        }

        // Manejo de Clicks del Widget
        when (action) {
            ACTION_WIDGET_PLAYPAUSE -> {
                Log.d("MusicWidget", "Play/Pause clicked")
                val svcIntent = Intent(context, PlayerService::class.java).apply {
                    this.action = PlayerService.ACTION_PLAYPAUSE_TOGGLE
                }
                ContextCompat.startForegroundService(context, svcIntent)
            }
            ACTION_WIDGET_STOP -> {
                Log.d("MusicWidget", "Stop clicked")
                val svcIntent = Intent(context, PlayerService::class.java).apply {
                    this.action = PlayerService.ACTION_STOP
                }
                ContextCompat.startForegroundService(context, svcIntent)
            }
        }
    }

    private fun getPendingIntent(context: Context, action: String): PendingIntent {
        val intent = Intent(context, javaClass).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        Log.d("MusicWidget", "Widget enabled")
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        Log.d("MusicWidget", "Widget disabled")
    }
}