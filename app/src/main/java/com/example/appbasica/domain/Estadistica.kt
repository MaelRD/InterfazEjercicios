package com.example.appbasica.domain

data class StatsInt(
    val mayor: Int,
    val menor: Int,
    val media: Double
)

/** Calcula mayor, menor y media para una lista no vacía de enteros. */
fun calcStatsEnteros(nums: List<Int>): StatsInt {
    require(nums.isNotEmpty()) { "Lista vacía" }
    val mayor = nums.maxOrNull()!!
    val menor = nums.minOrNull()!!
    val media = nums.sum().toDouble() / nums.size.toDouble()
    return StatsInt(mayor, menor, media)
}