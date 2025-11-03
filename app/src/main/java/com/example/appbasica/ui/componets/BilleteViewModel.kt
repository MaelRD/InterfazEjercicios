package com.example.appbasica.ui.screens

import androidx.lifecycle.ViewModel
import com.example.appbasica.domain.TicketPrice
import com.example.appbasica.domain.calcPrecioBillete
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BilleteUiState(
    val distanciaText: String = "",
    val tiempoText: String = "",
    val errDistancia: String? = null,
    val errTiempo: String? = null,
    val result: TicketPrice? = null
)

class BilleteViewModel : ViewModel() {
    private val _ui = MutableStateFlow(BilleteUiState())
    val ui: StateFlow<BilleteUiState> = _ui.asStateFlow()

    private fun sanitizeNum(s: String) = s.filter { it.isDigit() || it == '.' || it == ',' }
    private fun parseD(s: String) = s.replace(",", "").toDoubleOrNull()

    fun onDistanciaChange(s: String) {
        _ui.update { it.copy(distanciaText = sanitizeNum(s), result = null, errDistancia = null) }
    }
    fun onTiempoChange(s: String) {
        _ui.update { it.copy(tiempoText = sanitizeNum(s), result = null, errTiempo = null) }
    }

    private fun validate(): Boolean {
        val d = parseD(_ui.value.distanciaText)
        val t = parseD(_ui.value.tiempoText)

        val eD = when {
            _ui.value.distanciaText.isBlank() -> "Requerido"
            d == null -> "Número inválido"
            d < 0 -> "Debe ser ≥ 0"
            else -> null
        }
        val eT = when {
            _ui.value.tiempoText.isBlank() -> "Requerido"
            t == null -> "Número inválido"
            t < 0 -> "Debe ser ≥ 0"
            else -> null
        }
        _ui.update { it.copy(errDistancia = eD, errTiempo = eT) }
        return eD == null && eT == null
    }

    fun calcular() {
        if (!validate()) return
        val d = parseD(_ui.value.distanciaText)!!
        val t = parseD(_ui.value.tiempoText)!!
        val r = calcPrecioBillete(d, t)
        _ui.update { it.copy(result = r) }
    }

    fun limpiar() {
        _ui.update { BilleteUiState() }
    }
}