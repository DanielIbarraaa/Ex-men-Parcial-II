package com.dofi.mireproductorconwidgetinteractivo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.dofi.mireproductorconwidgetinteractivo.widget.MusicWidgetProvider

class PlayerService : Service() {

    private lateinit var player: ExoPlayer
    private var currentMediaUri: Uri? = null
    private var currentTitle: String = "MiReproductor"
    private var currentAlbumArtUri: String? = null
    private var isServiceStarted = false

    companion object {
        const val ACTION_PLAY = "com.dofi.mireproductor.ACTION_PLAY"
        const val ACTION_PAUSE = "com.dofi.mireproductor.ACTION_PAUSE"
        const val ACTION_STOP = "com.dofi.mireproductor.ACTION_STOP"
        const val ACTION_SEEK_TO = "com.dofi.mireproductorconwidgetinteractivo.action.SEEK_TO"
        const val ACTION_PLAYPAUSE_TOGGLE = "com.dofi.mireproductorconwidgetinteractivo.action.PLAYPAUSE_TOGGLE"

        private const val CHANNEL_ID = "PlayerServiceChannel"
        private const val NOTIFICATION_ID = 1
    }

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build()
        createNotificationChannel()
        Log.d("PlayerService", "Service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("PlayerService", "onStartCommand - Action: ${intent?.action}")

        // Iniciar foreground inmediatamente si no está iniciado
        if (!isServiceStarted) {
            startForeground(NOTIFICATION_ID, buildNotification())
            isServiceStarted = true
        }

        val action = intent?.action

        // Recibir metadatos y actualizar el estado interno
        val newTitle = intent?.getStringExtra("song_title")
        val newAlbumArtUri = intent?.getStringExtra("album_art_uri")

        if (newTitle != null) {
            currentTitle = newTitle
            saveCurrentState(newTitle, newAlbumArtUri)
        }
        if (newAlbumArtUri != null) {
            currentAlbumArtUri = newAlbumArtUri
        }

        val songUriString = if (action == ACTION_PLAY) intent?.getStringExtra("song_uri") else null

        // Manejar la acción principal
        when (action) {
            ACTION_PLAY -> handlePlay(songUriString)
            ACTION_PAUSE -> handlePause()
            ACTION_STOP -> handleStop()
            ACTION_PLAYPAUSE_TOGGLE -> handleToggle()
            ACTION_SEEK_TO -> handleSeekTo(intent)
        }

        // Actualizar UI externa (Notificación y Widget)
        startForeground(NOTIFICATION_ID, buildNotification())
        broadcastPlayerState(currentTitle, player.isPlaying, currentAlbumArtUri)

        return START_STICKY
    }

    private fun handlePlay(songUriString: String?) {
        if (songUriString != null) {
            val newUri = Uri.parse(songUriString)
            if (newUri != currentMediaUri) {
                currentMediaUri = newUri
                val mediaItem = MediaItem.fromUri(newUri)
                player.setMediaItem(mediaItem)
                player.prepare()
            }
        }
        if (!player.isPlaying) {
            player.play()
        }
        Log.d("PlayerService", "Playing: $currentTitle")
    }

    private fun handlePause() {
        player.pause()
        Log.d("PlayerService", "Paused")
    }

    private fun handleToggle() {
        if (player.isPlaying) {
            handlePause()
        } else {
            handlePlay(null)
        }
        Log.d("PlayerService", "Toggle - Now playing: ${player.isPlaying}")
    }

    private fun handleStop() {
        player.stop()
        currentMediaUri = null
        currentTitle = "MiReproductor"
        currentAlbumArtUri = null

        // Limpiar estado guardado
        clearCurrentState()

        // Notificar al widget antes de detener
        broadcastPlayerState(currentTitle, false, null)

        stopForeground(true)
        stopSelf()
        isServiceStarted = false
        Log.d("PlayerService", "Stopped")
    }

    private fun handleSeekTo(intent: Intent?) {
        val seekPosition = intent?.getLongExtra("seek_position", -1L)
        if (seekPosition != null && seekPosition >= 0) {
            player.seekTo(seekPosition)
        }
    }

    private fun broadcastPlayerState(title: String, isPlaying: Boolean, albumArtUri: String?) {
        Log.d("PlayerService", "Broadcasting state - Title: $title, Playing: $isPlaying")

        val intent = Intent(MusicWidgetProvider.ACTION_PLAYER_STATE).apply {
            // Usar la acción explícita en lugar de setPackage
            component = android.content.ComponentName(
                applicationContext,
                MusicWidgetProvider::class.java
            )
            putExtra("title", title)
            putExtra("isPlaying", isPlaying)
            putExtra("albumArtUri", albumArtUri)
        }
        sendBroadcast(intent)
    }

    private fun saveCurrentState(title: String?, albumArtUri: String?) {
        getSharedPreferences("PlayerState", Context.MODE_PRIVATE).edit().apply {
            putString("last_title", title ?: currentTitle)
            putString("last_album_art", albumArtUri)
            apply()
        }
    }

    private fun clearCurrentState() {
        getSharedPreferences("PlayerState", Context.MODE_PRIVATE).edit().clear().apply()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Reproductor de Música",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val playPauseIcon = if (player.isPlaying) R.drawable.ic_play else R.drawable.ic_pause
        val playPauseTitle = if (player.isPlaying) "Pausar" else "Reproducir"

        val playPauseAction = NotificationCompat.Action(
            playPauseIcon,
            playPauseTitle,
            null
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                return NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_music)
                    .setContentTitle(currentTitle)
                    .build()
            }
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(currentTitle)
            .setContentText("Reproduciendo")
            .setSmallIcon(R.drawable.ic_music)
            .addAction(playPauseAction)
            .setStyle(androidx.media.app.NotificationCompat.MediaStyle().setShowActionsInCompactView(0))
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        player.release()
        Log.d("PlayerService", "Service destroyed")
    }
}