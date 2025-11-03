package com.example.appbasica.domain

data class TicketPrice(
    val precioBruto: Double,     // d * 20
    val precioFinal: Double,     // con descuento si aplica
    val aplicaDescuento: Boolean // d > 500 → 20%
)

/**
 * Precio base = distancia(km) * 20 MXN
 * Si distancia > 500 km → 20% de descuento.
 * tiempo(h) se valida (≥ 0) pero no afecta al precio (se incluye para cumplir enunciado).
 */
fun calcPrecioBillete(distanciaKm: Double, tiempoHoras: Double): TicketPrice {
    require(distanciaKm >= 0.0) { "distancia ≥ 0" }
    require(tiempoHoras >= 0.0) { "tiempo ≥ 0" }

    val bruto = distanciaKm * 20.0
    val descuento = if (distanciaKm > 500.0) 0.20 else 0.0
    val final = bruto * (1.0 - descuento)
    return TicketPrice(
        precioBruto = bruto,
        precioFinal = final,
        aplicaDescuento = descuento > 0.0
    )
}