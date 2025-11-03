package com.example.appbasica.ui.screens

import androidx.lifecycle.ViewModel
import com.example.appbasica.domain.HMCalculator
import kotlinx.coroutines.flow.*

data class HmUiState(
    val nText: String = "",
    val errorN: String? = null,
    val seleccion: List<Char> = emptyList(), // 'H' o 'M'
    val hPercent: Double? = null,
    val mPercent: Double? = null,
    val canCalc: Boolean = false,
    val lastShared: String? = null
)

class HmViewModel : ViewModel() {
    private val calc = HMCalculator()
    private val _ui = MutableStateFlow(HmUiState())
    val ui: StateFlow<HmUiState> = _ui.asStateFlow()

    private fun onlyDigits(s: String) = s.filter { it.isDigit() }

    fun onNChange(new: String) {
        _ui.update { it.copy(nText = onlyDigits(new)) }
        validate()
    }

    fun generarLista() {
        val n = _ui.value.nText.toIntOrNull()
        if (n == null || n <= 0) {
            _ui.update { it.copy(errorN = "Requerido (> 0)") }
            return
        }
        _ui.update { it.copy(seleccion = List(n) { 'H' }, errorN = null, hPercent = null, mPercent = null) }
        validate()
    }

    fun setSexo(idx: Int, sexo: Char) {
        if (idx !in _ui.value.seleccion.indices) return
        val list = _ui.value.seleccion.toMutableList()
        list[idx] = if (sexo.uppercaseChar() == 'M') 'M' else 'H'
        _ui.update { it.copy(seleccion = list) }
        validate()
    }

    private fun validate() {
        val n = _ui.value.nText.toIntOrNull()
        val err = when {
            _ui.value.nText.isBlank() -> "Requerido"
            n == null -> "Número inválido"
            n <= 0 -> "> 0"
            else -> null
        }
        val okSize = n != null && _ui.value.seleccion.size == n
        _ui.update { it.copy(errorN = err, canCalc = (err == null && okSize)) }
    }

    fun calcular() {
        if (!_ui.value.canCalc) return
        val n = _ui.value.nText.toInt()
        val result = calc.execute(n, _ui.value.seleccion)
        _ui.update { it.copy(hPercent = result.porcentajeH, mPercent = result.porcentajeM) }
    }

    fun limpiar() {
        _ui.update { HmUiState() }
    }

    fun setLastShared(msg: String) {
        _ui.update { it.copy(lastShared = msg) }
    }
}
