package com.dofi.mireproductorconwidgetinteractivo

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.dofi.mireproductorconwidgetinteractivo.databinding.ActivityPlayerBinding
import coil.load
import java.util.concurrent.TimeUnit

class PlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerBinding

    // Variables de estado persistentes
    private var songUri: String? = null
    private var isPlaying = false
    private var albumArtUri: String? = null
    private var songTitle: String? = null
    private var totalDurationMillis: Long = 0
    private var currentPositionMillis: Long = 0

    private val handler = Handler(Looper.getMainLooper())

    // Runnable para simular la actualización del progreso cada segundo
    private val updateSeekBar = object : Runnable {
        override fun run() {
            if (isPlaying && totalDurationMillis > 0) {
                currentPositionMillis += 1000

                if (currentPositionMillis >= totalDurationMillis) {
                    currentPositionMillis = 0
                    isPlaying = false
                    handler.removeCallbacks(this)
                    // ✨ Usa ícono en lugar de texto al finalizar la canción
                    binding.btnPlayPause.setIconResource(R.drawable.ic_play)
                }

                binding.sbProgress.progress = currentPositionMillis.toInt()
                binding.tvCurrentTime.text = formatDuration(currentPositionMillis)

                handler.postDelayed(this, 1000)
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. RECEPCIÓN DE DATOS DEL INTENT
        songTitle = intent.getStringExtra("song_title")
        songUri = intent.getStringExtra("song_uri")
        albumArtUri = intent.getStringExtra("album_art_uri")
        totalDurationMillis = intent.getLongExtra("song_duration", 210000)


        // 2. CONFIGURACIÓN INICIAL DE LA INTERFAZ
        binding.tvSongTitle.text = songTitle ?: "Título desconocido"
        binding.tvTotalTime.text = formatDuration(totalDurationMillis)
        binding.sbProgress.max = totalDurationMillis.toInt()
        binding.tvCurrentTime.text = formatDuration(0)

        // 3. CONFIGURACIÓN INICIAL DE ÍCONO (Para el estado inicial)
        // Asegúrate de que el botón empiece con el ícono correcto (Play)
        binding.btnPlayPause.setIconResource(R.drawable.ic_play)

        // 4. CARGAR CARÁTULA CON COIL
        albumArtUri?.let { uriString ->
            val imageUri = uriString.toUri()
            binding.ivAlbumArt.load(imageUri) {
                crossfade(true)
                placeholder(R.drawable.ic_music)
                error(R.drawable.ic_pause)
            }
        } ?: binding.ivAlbumArt.setImageResource(R.drawable.ic_music)


        // 5. LÓGICA DE CONTROLES
        binding.btnPlayPause.setOnClickListener {
            if (isPlaying) {
                startPlayerService(PlayerService.ACTION_PAUSE)
                // ✨ AL PAUSAR: Cambiar a ícono de Play
                binding.btnPlayPause.setIconResource(R.drawable.ic_play)
                // ✨ Remover texto
                binding.btnPlayPause.text = null
                handler.removeCallbacks(updateSeekBar)
            } else {
                startPlayerService(PlayerService.ACTION_PLAY)
                // ✨ AL REPRODUCIR: Cambiar a ícono de Pause
                binding.btnPlayPause.setIconResource(R.drawable.ic_pause)
                // ✨ Remover texto
                binding.btnPlayPause.text = null
                handler.post(updateSeekBar)
            }
            isPlaying = !isPlaying
        }

        binding.btnStop.setOnClickListener {
            startPlayerService(PlayerService.ACTION_STOP)
            isPlaying = false
            // ✨ AL DETENER: Cambiar a ícono de Play y quitar el texto
            binding.btnPlayPause.setIconResource(R.drawable.ic_play)
            binding.btnPlayPause.text = null
            binding.sbProgress.progress = 0
            binding.tvCurrentTime.text = formatDuration(0)
            currentPositionMillis = 0
            handler.removeCallbacks(updateSeekBar)
        }

        // 6. IMPLEMENTACIÓN DEL SEEKBAR LISTENER
        binding.sbProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    binding.tvCurrentTime.text = formatDuration(progress.toLong())
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                handler.removeCallbacks(updateSeekBar)
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                seekBar?.let {
                    currentPositionMillis = it.progress.toLong()
                    startPlayerService(PlayerService.ACTION_SEEK_TO)
                    if (isPlaying) handler.post(updateSeekBar)
                }
            }
        })
    }

    // Función de ayuda para formatear la duración
    private fun formatDuration(duration: Long): String {
        return String.format(
            "%d:%02d",
            TimeUnit.MILLISECONDS.toMinutes(duration),
            TimeUnit.MILLISECONDS.toSeconds(duration) -
                    TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration))
        )
    }

    // Función de ayuda para iniciar el servicio
    private fun startPlayerService(action: String) {
        val intent = Intent(this, PlayerService::class.java).apply {
            this.action = action
            if (action == PlayerService.ACTION_PLAY) {
                putExtra("song_uri", songUri)
                putExtra("song_title", songTitle)
                putExtra("album_art_uri", albumArtUri)
            }
            if (action == PlayerService.ACTION_SEEK_TO) {
                putExtra("seek_position", currentPositionMillis)
            }
        }
        ContextCompat.startForegroundService(this, intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateSeekBar)
    }
}