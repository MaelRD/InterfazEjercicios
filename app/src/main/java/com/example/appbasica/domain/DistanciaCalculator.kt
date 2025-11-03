package com.example.appbasica.domain


class DistanciaCalculator {
    fun execute(v: Double, t: Double): Double {
        require(v >= 0) { "v>=0" }
        require(t >= 0) { "t>=0" }
        return v * t
    }
}
