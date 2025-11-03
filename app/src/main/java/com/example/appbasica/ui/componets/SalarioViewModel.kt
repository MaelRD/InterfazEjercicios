package com.example.appbasica.ui.screens

import androidx.lifecycle.ViewModel
import com.example.appbasica.domain.NuevoSalario
import com.example.appbasica.domain.calcNuevoSalario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SalarioUiState(
    val nivelText: String = "",          // mostramos texto, validamos a Int
    val salarioBaseText: String = "",    // con punto y comas
    val errNivel: String? = null,
    val errSalario: String? = null,
    val result: NuevoSalario? = null
)

class SalarioViewModel : ViewModel() {
    private val _ui = MutableStateFlow(SalarioUiState())
    val ui: StateFlow<SalarioUiState> = _ui.asStateFlow()

    private fun onlyDigits(s: String) = s.filter { it.isDigit() }
    private fun sanitizeMoney(s: String) = s.filter { it.isDigit() || it == '.' || it == ',' }
    private fun parseD(s: String) = s.replace(",", "").toDoubleOrNull()

    fun onNivelChange(s: String) {
        _ui.update { it.copy(nivelText = onlyDigits(s), result = null, errNivel = null) }
    }

    fun onSalarioChange(s: String) {
        _ui.update { it.copy(salarioBaseText = sanitizeMoney(s), result = null, errSalario = null) }
    }

    private fun validate(): Boolean {
        val nivel = _ui.value.nivelText.toIntOrNull()
        val salario = parseD(_ui.value.salarioBaseText)

        val eNivel = when {
            _ui.value.nivelText.isBlank() -> "Requerido"
            nivel == null -> "Número inválido"
            nivel !in 1..4 -> "Debe ser 1 a 4"
            else -> null
        }
        val eSal = when {
            _ui.value.salarioBaseText.isBlank() -> "Requerido"
            salario == null -> "Número inválido"
            salario < 0 -> "Debe ser ≥ 0"
            else -> null
        }

        _ui.update { it.copy(errNivel = eNivel, errSalario = eSal) }
        return eNivel == null && eSal == null
    }

    fun calcular() {
        if (!validate()) return
        val nivel = _ui.value.nivelText.toInt()
        val salario = parseD(_ui.value.salarioBaseText)!!
        val r = calcNuevoSalario(nivel, salario)
        _ui.update { it.copy(result = r) }
    }

    fun limpiar() {
        _ui.update { SalarioUiState() }
    }
}