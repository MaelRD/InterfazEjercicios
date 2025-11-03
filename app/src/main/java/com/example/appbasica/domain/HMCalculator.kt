package com.example.appbasica.domain

data class HMResult(val porcentajeH: Double, val porcentajeM: Double)

class HMCalculator {
    fun execute(n: Int, seleccion: List<Char>): HMResult {
        require(n > 0) { "n>0" }
        require(seleccion.size == n) { "size==n" }
        val h = seleccion.count { it.equals('H', true) }
        val m = n - h
        return HMResult(h * 100.0 / n, m * 100.0 / n)
    }

    fun porcentajesHM(marcas: List<Char>): Pair<Double, Double> {
        require(marcas.isNotEmpty()) { "n debe ser > 0" }
        val h = marcas.count { it.uppercaseChar() == 'H' }
        val n = marcas.size
        val ph = (h * 100.0) / n
        return ph to (100.0 - ph)
    }
}
