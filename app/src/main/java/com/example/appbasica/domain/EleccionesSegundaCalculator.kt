package com.example.appbasica.domain

data class SegundaVueltaResultado(
    val totalGeneral: Int,
    val totalesPorCandidato: List<Int>,
    val porcentajes: List<Double>,
    val ganadorPrimeraIndex: Int?, // si alguien > 50% en 1ª vuelta
    val finalista1Index: Int?,     // si no hay ganador: top 1
    val finalista2Index: Int?      // si no hay ganador: top 2
)

/**
 * Si alguien > 50% → hay ganador en 1ª.
 * Si no → devuelve los dos más votados (índices).
 */
fun calcularSegundaVuelta(votos: List<List<Int>>): SegundaVueltaResultado {
    require(votos.isNotEmpty()) { "Debe haber al menos 1 distrito" }
    val c = votos.first().size
    require(c > 0) { "Debe haber al menos 1 candidato" }
    require(votos.all { it.size == c }) { "Filas con distinto número de candidatos" }
    require(votos.flatten().all { it >= 0 }) { "Votos deben ser ≥ 0" }

    val totales = (0 until c).map { j -> votos.sumOf { fila -> fila[j] } }
    val totalGeneral = totales.sum()
    val porcentajes = if (totalGeneral == 0) List(c) { 0.0 } else totales.map { it * 100.0 / totalGeneral }

    val maxIdx: Int? = totales.withIndex().maxByOrNull { it.value }?.index
    val ganadorPrimera: Int? =
        if (totalGeneral > 0 && maxIdx != null && totales[maxIdx] > totalGeneral / 2.0) maxIdx else null

    return if (ganadorPrimera != null) {
        SegundaVueltaResultado(
            totalGeneral = totalGeneral,
            totalesPorCandidato = totales,
            porcentajes = porcentajes,
            ganadorPrimeraIndex = ganadorPrimera,
            finalista1Index = null,
            finalista2Index = null
        )
    } else {
        // ✅ orden seguro de índices
        val orden = totales.withIndex().sortedByDescending { it.value }.map { it.index }
        SegundaVueltaResultado(
            totalGeneral = totalGeneral,
            totalesPorCandidato = totales,
            porcentajes = porcentajes,
            ganadorPrimeraIndex = null,
            finalista1Index = orden.getOrNull(0),
            finalista2Index = orden.getOrNull(1)
        )
    }
}