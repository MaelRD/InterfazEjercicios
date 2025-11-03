package com.example.appbasica.domain


data class ArrozGambas(
    val kgArroz: Double,
    val kgGambas: Double,
    val costoTotal: Double
)

class ArrozGambasCalculator {
    fun execute(
        comensales: Int,
        precioKgArroz: Double,
        precioKgGambas: Double
    ): ArrozGambas {
        require(comensales > 0) { "comensales debe ser > 0" }
        require(precioKgArroz >= 0.0) { "precioKgArroz debe ser ≥ 0" }
        require(precioKgGambas >= 0.0) { "precioKgGambas debe ser ≥ 0" }

        val grupos = comensales / 4.0
        val arroz = grupos * 0.5
        val gambas = grupos * 0.25
        val costo = arroz * precioKgArroz + gambas * precioKgGambas
        return ArrozGambas(arroz, gambas, costo)
    }
}
