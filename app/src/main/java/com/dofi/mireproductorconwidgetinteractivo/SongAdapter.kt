package com.dofi.mireproductorconwidgetinteractivo

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.dofi.mireproductorconwidgetinteractivo.Song
import com.dofi.mireproductorconwidgetinteractivo.databinding.ItemSongBinding
import coil.load
import java.util.concurrent.TimeUnit

// Quitamos el "onItemClick" lambda
class SongAdapter(
    private val songs: List<Song>
) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    // --- ViewHolder ---
    inner class SongViewHolder(val binding: ItemSongBinding) : RecyclerView.ViewHolder(binding.root) {

        // --- ¡EL CLIC ESTÁ AQUÍ! ---
        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val song = songs[position]

                    Log.d("SongAdapter_CLICK", "¡CLIC! Abriendo PlayerActivity para: ${song.title}")

                    // Asegúrate de que PlayerActivity exista y el import esté correcto
                    val intent = Intent(itemView.context, PlayerActivity::class.java).apply {
                        putExtra("song_title", song.title)
                        putExtra("song_uri", song.uri)
                        // ✨ CORRECCIÓN CRÍTICA: Debes enviar la URI de la carátula
                        putExtra("album_art_uri", song.albumArtUri)
                        // También envía la duración para el SeekBar
                        putExtra("song_duration", song.duration)
                    }
                    itemView.context.startActivity(intent)
                }
            }
        }
    }

    // --- onCreateViewHolder ---
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val binding = ItemSongBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SongViewHolder(binding)
    }

    // --- onBindViewHolder ---
    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        val song = songs[position]

        // 1. Asignación de textos
        holder.binding.tvName.text = song.title
        holder.binding.tvDuration.text = formatDuration(song.duration)

        // 2. Subtítulo (tv_artist)
        holder.binding.tvArtist.text = if (song.uri.startsWith("android.resource")) {
            "Recurso Local"
        } else {
            "URL Web Externa"
        }

        // 3. Carga de la Carátula (iv_icon) con Coil
        song.albumArtUri?.let { uriString ->
            val imageUri = uriString.toUri()

            holder.binding.ivIcon.load(imageUri) {
                crossfade(true)
                placeholder(R.drawable.ic_music)
                error(R.drawable.ic_pause)
            }
        } ?: run {
            holder.binding.ivIcon.setImageResource(R.drawable.ic_music)
        }
    }

    // --- getItemCount ---
    override fun getItemCount(): Int {
        return songs.size
    }

    // --- Función de ayuda ---
    private fun formatDuration(duration: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(duration)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(duration) -
                TimeUnit.MINUTES.toSeconds(minutes)
        return String.format("%d:%02d", minutes, seconds)
    }
}
