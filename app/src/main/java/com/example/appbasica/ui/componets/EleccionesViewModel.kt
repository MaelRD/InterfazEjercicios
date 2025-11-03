package com.example.appbasica.ui.screens

import androidx.lifecycle.ViewModel
import com.example.appbasica.domain.EleccionesResultado
import com.example.appbasica.domain.calcularElecciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EleccionesUiState(
    val dText: String = "",
    val cText: String = "",
    val errD: String? = null,
    val errC: String? = null,
    val celdas: List<MutableList<String>> = emptyList(), // d × c
    val errores: List<MutableList<String?>> = emptyList(),
    val result: EleccionesResultado? = null
)

class EleccionesViewModel : ViewModel() {

    private val _ui = MutableStateFlow(EleccionesUiState())
    val ui: StateFlow<EleccionesUiState> = _ui.asStateFlow()

    private fun sanitizeInt(s: String) = s.filter { it.isDigit() }
    private fun parseI(s: String) = s.toIntOrNull()

    fun onDChange(s: String) {
        _ui.update { it.copy(dText = sanitizeInt(s), errD = null, result = null) }
    }

    fun onCChange(s: String) {
        _ui.update { it.copy(cText = sanitizeInt(s), errC = null, result = null) }
    }

    fun generarTabla() {
        val d = _ui.value.dText.toIntOrNull()
        val c = _ui.value.cText.toIntOrNull()

        val eD = when {
            _ui.value.dText.isBlank() -> "Requerido"
            d == null -> "Número inválido"
            d <= 0 -> "Debe ser > 0"
            d > 100 -> "Máximo 100 distritos"
            else -> null
        }
        val eC = when {
            _ui.value.cText.isBlank() -> "Requerido"
            c == null -> "Número inválido"
            c <= 0 -> "Debe ser > 0"
            c > 20 -> "Máximo 20 candidatos"
            else -> null
        }

        // Si hay errores, no sigas
        if (eD != null || eC != null) {
            _ui.update { it.copy(errD = eD, errC = eC) }
            return
        }

        // A partir de aquí YA es seguro usar !!
        val dVal = d!!
        val cVal = c!!

        val tabla = List(dVal) { MutableList(cVal) { "" } }
        val errs = List(dVal) { MutableList<String?>(cVal) { null } }

        _ui.update {
            it.copy(
                celdas = tabla,
                errores = errs,
                result = null,
                errD = null,
                errC = null
            )
        }
    }

    fun setVoto(i: Int, j: Int, value: String) {
        if (i !in _ui.value.celdas.indices) return
        if (j !in _ui.value.celdas[i].indices) return

        val tabla = _ui.value.celdas.map { it.toMutableList() }.toMutableList()
        val errs = _ui.value.errores.map { it.toMutableList() }.toMutableList()

        tabla[i][j] = sanitizeInt(value)
        errs[i][j] = null

        _ui.update { it.copy(celdas = tabla, errores = errs, result = null) }
    }

    private fun validarTabla(): Boolean {
        val errs = _ui.value.errores.map { it.toMutableList() }.toMutableList()
        var ok = true
        _ui.value.celdas.forEachIndexed { i, fila ->
            fila.forEachIndexed { j, txt ->
                val v = parseI(txt)
                val e = when {
                    txt.isBlank() -> "Requerido"
                    v == null -> "Número inválido"
                    v < 0 -> "Debe ser ≥ 0"
                    else -> null
                }
                errs[i][j] = e
                if (e != null) ok = false
            }
        }
        _ui.update { it.copy(errores = errs) }
        return ok
    }

    fun calcular() {
        if (_ui.value.celdas.isEmpty()) {
            _ui.update { it.copy(errD = "Genera la tabla primero") }
            return
        }
        if (!validarTabla()) return

        val votos = _ui.value.celdas.map { fila -> fila.map { it.toInt() } }
        val r = calcularElecciones(votos)
        _ui.update { it.copy(result = r) }
    }

    fun limpiar() {
        _ui.value = EleccionesUiState()
    }
}