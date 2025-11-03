package com.example.appbasica.ui.screens

import androidx.lifecycle.ViewModel
import com.example.appbasica.domain.StatsInt
import com.example.appbasica.domain.calcStatsEnteros
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MayorMenorUiState(
    val nText: String = "",
    val errorN: String? = null,
    val entradas: List<String> = emptyList(),      // textos por campo
    val errores: List<String?> = emptyList(),      // error por campo
    val result: StatsInt? = null
)

class MayorMenorViewModel : ViewModel() {
    private val _ui = MutableStateFlow(MayorMenorUiState())
    val ui: StateFlow<MayorMenorUiState> = _ui.asStateFlow()

    private fun onlyDigits(s: String) = s.filter { it.isDigit() || (s.startsWith("-") && it != '-') }
        .let { if (s == "-") s else it } // permitir teclear '-' al inicio temporalmente

    fun onNChange(s: String) {
        _ui.update { it.copy(nText = s.filter { it.isDigit() }, errorN = null, result = null) }
    }

    fun generarLista() {
        val n = _ui.value.nText.toIntOrNull()
        val err = when {
            _ui.value.nText.isBlank() -> "Requerido"
            n == null -> "Número inválido"
            n <= 0 -> "Debe ser > 0"
            n > 200 -> "Máximo 200" // límite sano para UI
            else -> null
        }
        if (err != null) {
            _ui.update { it.copy(errorN = err) }
            return
        }
        _ui.update {
            it.copy(
                entradas = List(n!!) { "" },
                errores = List(n) { null },
                result = null
            )
        }
    }

    fun setNumero(index: Int, value: String) {
        if (index !in _ui.value.entradas.indices) return
        val newEntradas = _ui.value.entradas.toMutableList()
        newEntradas[index] = value.filter { it.isDigit() || it == '-' } // enteros
        val newErrores = _ui.value.errores.toMutableList()
        newErrores[index] = null
        _ui.update { it.copy(entradas = newEntradas, errores = newErrores, result = null) }
    }

    private fun validarCampos(): Boolean {
        val errs = _ui.value.entradas.map {
            when {
                it.isBlank() -> "Requerido"
                it == "-" -> "Número inválido"
                it.toIntOrNull() == null -> "Número inválido"
                else -> null
            }
        }
        _ui.update { it.copy(errores = errs) }
        return errs.all { it == null }
    }

    fun calcular() {
        if (_ui.value.entradas.isEmpty()) {
            _ui.update { it.copy(errorN = "Genera la lista primero") }
            return
        }
        if (!validarCampos()) return
        val nums = _ui.value.entradas.map { it.toInt() }
        val r = calcStatsEnteros(nums)
        _ui.update { it.copy(result = r) }
    }

    fun limpiar() {
        _ui.update { MayorMenorUiState() }
    }
}