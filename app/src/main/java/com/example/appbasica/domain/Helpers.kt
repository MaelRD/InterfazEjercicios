package com.example.appbasica.domain

/**
 * Devuelve el índice del valor máximo de la lista o null si está vacía.
 */
fun List<Int>.argMaxOrNull(): Int? {
    return this.withIndex().maxByOrNull { it.value }?.index
}