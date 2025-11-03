package com.example.appbasica.domain

data class SalarioOut(val nuevo: Double, val diferencia: Double)

data class NuevoSalario(
    val salarioNuevo: Double,
    val diferencia: Double,
    val incrementoPorc: Double // 0.035, 0.041, 0.048, 0.053
)


fun calcNuevoSalario(nivel: Int, salarioBase: Double): NuevoSalario {
    require(nivel in 1..4) { "nivel debe estar entre 1 y 4" }
    require(salarioBase >= 0.0) { "salarioBase debe ser ≥ 0" }

    val inc = when (nivel) {
        1 -> 0.035
        2 -> 0.041
        3 -> 0.048
        else -> 0.053
    }
    val diff = salarioBase * inc
    val nuevo = salarioBase + diff
    return NuevoSalario(nuevo, diff, inc)
}

