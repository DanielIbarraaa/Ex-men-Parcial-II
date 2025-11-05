// Archivo: Song.kt
package com.dofi.mireproductorconwidgetinteractivo // <-- ¡SIN ".data"!

data class Song(
    val id: Long,
    val title: String,
    val uri: String,
    val duration: Long, // Espera la duración en milisegundos
    val albumArtUri: String? // Opcional
)