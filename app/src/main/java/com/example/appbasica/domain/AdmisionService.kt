package com.example.appbasica.domain

data class AdmisionResult(
    val aceptado: Boolean,
    val carrera: String,
    val promedio: Double,
    val mensaje: String
)

private val REQS = mapOf(
    "Sistemas" to 8.5,
    "Industrial" to 8.0,
    "Contabilidad" to 7.5
)

fun evaluarAdmision(matricula: String, carrera: String, promedio: Double): AdmisionResult {
    require(matricula.isNotBlank()) { "Matrícula requerida" }
    require(carrera in REQS.keys) { "Carrera inválida" }
    require(promedio in 0.0..10.0) { "Promedio fuera de rango" }

    val min = REQS.getValue(carrera)
    val ok = promedio >= min
    val msg = if (ok) "Aceptado en $carrera" else "No cumple requisitos"
    return AdmisionResult(ok, carrera, promedio, msg)
}