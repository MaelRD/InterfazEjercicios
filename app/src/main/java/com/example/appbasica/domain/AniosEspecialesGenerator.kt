package com.example.appbasica.domain

/**
 * Regla tal cual: i % 4 == 0 &&
 *                 (i / 100 % 13 == 0) &&
 *                 (i % 100 / 10 + i % 10 == 13)
 * Rango fijo: 2000..2099
 */
fun calcularAniosEspeciales(): List<Int> {
    val out = mutableListOf<Int>()
    for (i in 2000..2099) {
        val cond =
            (i % 4 == 0) &&
                    ((i / 100) % 13 == 0) &&
                    ((i % 100) / 10 + (i % 10) == 13)
        if (cond) out += i
    }
    return out
}