// Archivo: MainActivity.kt
package com.dofi.mireproductorconwidgetinteractivo

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.dofi.mireproductorconwidgetinteractivo.SongAdapter
import com.dofi.mireproductorconwidgetinteractivo.Song
import com.dofi.mireproductorconwidgetinteractivo.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val sampleSongs = mutableListOf<Song>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Obtenemos el nombre del paquete una sola vez
        val resourceUriBase = "android.resource://${packageName}"

        // 🚀 URI COMPLETA PARA LA CARÁTULA EN DRAWABLE
        val albumArtUri = "${resourceUriBase}/drawable/breach"
        val albumArtUri2 = "${resourceUriBase}/drawable/eternal"
        val albumArtUri3 = "${resourceUriBase}/drawable/yours"
        val albumArtUri4 = "${resourceUriBase}/drawable/es"
        val albumArtUri5 = "${resourceUriBase}/drawable/hom"

        // Prepara lista de ejemplo
        sampleSongs.add(
            Song(
                id = 1,
                title = "Backslide",
                uri = "${resourceUriBase}/raw/sample_song",
                duration = 200000,
                albumArtUri = albumArtUri // ✨ ¡USAMOS LA URI CREADA AQUÍ!
            )
        )
        sampleSongs.add(
            Song(
                id = 2,
                title = "Fantasize",
                uri = "${resourceUriBase}/raw/fantasize",
                duration = 193000,
                albumArtUri = albumArtUri2 // ✨ ¡Y AQUÍ TAMBIÉN!
            )
        )
        sampleSongs.add(
            Song(
                id = 3,
                title = "Twilight zone",
                uri = "${resourceUriBase}/raw/twilight",
                duration = 199000,
                albumArtUri = albumArtUri4 // ✨ ¡Y AQUÍ TAMBIÉN!
            )
        )
        sampleSongs.add(
            Song(
                id = 4,
                title = "Honeymoon avenue",
                uri = "${resourceUriBase}/raw/honeymoon",
                duration = 180000,
                albumArtUri = albumArtUri3 // ✨ ¡Y AQUÍ TAMBIÉN!
            )
        )
        sampleSongs.add(
            Song(
                id = 4,
                title = "Lovely",
                uri = "${resourceUriBase}/raw/lovely",
                duration = 185000,
                albumArtUri = albumArtUri5 // ✨ ¡Y AQUÍ TAMBIÉN!
            )
        )
        sampleSongs.add(
            Song(
                id = 4,
                title = "Before you start yor day",
                uri = "${resourceUriBase}/raw/before",
                duration = 190000,
                albumArtUri = albumArtUri5 // ✨ ¡Y AQUÍ TAMBIÉN!
            )
        )

        // --- ¡CREACIÓN DEL ADAPTADOR SIMPLIFICADA! ---
        val adapter = SongAdapter(sampleSongs)

        binding.rvSongs.layoutManager = LinearLayoutManager(this)
        binding.rvSongs.adapter = adapter
    }
}