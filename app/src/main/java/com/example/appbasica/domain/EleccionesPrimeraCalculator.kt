package com.example.appbasica.domain

data class EleccionesResultado(
    val totalesPorCandidato: List<Int>,
    val totalGeneral: Int,
    val porcentajes: List<Double>,
    val ganadorIndex: Int? // null si nadie supera 50%
)

/** Totales por candidato, % sobre el total y ganador si > 50%. */
fun calcularElecciones(votos: List<List<Int>>): EleccionesResultado {
    require(votos.isNotEmpty()) { "Debe haber al menos 1 distrito" }
    val c = votos.first().size
    require(c > 0) { "Debe haber al menos 1 candidato" }
    require(votos.all { it.size == c }) { "Todas las filas deben tener el mismo número de candidatos" }
    require(votos.flatten().all { it >= 0 }) { "Los votos deben ser ≥ 0" }

    val totales = (0 until c).map { j -> votos.sumOf { fila -> fila[j] } }
    val totalGeneral = totales.sum()
    val porcentajes = if (totalGeneral == 0) List(c) { 0.0 } else totales.map { it * 100.0 / totalGeneral }

    // ✅ sin usar Int? como Int
    val maxIdx = totales.argMaxOrNull()
    val ganador = maxIdx?.let { i ->
        if (totalGeneral > 0 && totales[i] > totalGeneral / 2.0) i else null
    }

    return EleccionesResultado(
        totalesPorCandidato = totales,
        totalGeneral = totalGeneral,
        porcentajes = porcentajes,
        ganadorIndex = ganador
    )
}