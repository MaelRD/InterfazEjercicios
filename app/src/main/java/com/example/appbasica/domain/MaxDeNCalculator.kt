package com.example.appbasica.domain

data class MayorNResultado(
    val max: Double,
    val index1Based: Int // posición 1..n donde apareció el máximo
)

/** Devuelve el máximo y el índice (1-based). Si la lista viene vacía lanza IllegalArgumentException. */
fun mayorDeN(valores: List<Double>): MayorNResultado {
    require(valores.isNotEmpty()) { "Debe haber al menos un número" }
    var max = Double.NEGATIVE_INFINITY
    var idx = -1
    for (i in valores.indices) {
        if (valores[i] > max) {
            max = valores[i]
            idx = i
        }
    }
    return MayorNResultado(max = max, index1Based = idx + 1)
}