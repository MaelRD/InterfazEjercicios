package com.example.appbasica.domain

data class MediaNotas(val media: Double, val aprobado: Boolean)

/** Calcula la media (0–10) y si aprueba con umbral 6.0. */
fun calcMediaNotas(notas: List<Double>, umbral: Double = 6.0): MediaNotas {
    require(notas.isNotEmpty()) { "Lista vacía" }
    require(notas.all { it in 0.0..10.0 }) { "Todas las notas deben estar en 0..10" }
    val media = notas.sum() / notas.size
    return MediaNotas(media = media, aprobado = media >= umbral)
}