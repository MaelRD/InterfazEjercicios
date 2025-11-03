package com.example.appbasica.ui.screens

import androidx.lifecycle.ViewModel
import com.example.appbasica.domain.MayorNResultado
import com.example.appbasica.domain.mayorDeN
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MayorNUiState(
    val nText: String = "",
    val errN: String? = null,
    val entradas: List<String> = emptyList(),          // textos de los n campos
    val errores: List<String?> = emptyList(),          // errores por campo
    val resultado: MayorNResultado? = null
)

class MayorNViewModel : ViewModel() {

    private val _ui = MutableStateFlow(MayorNUiState())
    val ui: StateFlow<MayorNUiState> = _ui.asStateFlow()

    /** Permite dígitos, coma, punto y un '-' inicial para negativos. */
    private fun sanitizeDouble(input: String): String {
        val sb = StringBuilder()
        input.forEachIndexed { index, c ->
            val ok = c.isDigit() || c == '.' || c == ',' || (c == '-' && index == 0)
            if (ok) sb.append(c)
        }
        return sb.toString()
    }

    private fun parseD(s: String): Double? =
        s.replace(",", "").toDoubleOrNull()

    fun onNChange(s: String) {
        val soloDigitos = s.filter { it.isDigit() }
        _ui.update { it.copy(nText = soloDigitos, errN = null, resultado = null) }
    }

    fun generarCampos() {
        val n = _ui.value.nText.toIntOrNull()
        val e = when {
            _ui.value.nText.isBlank() -> "Requerido"
            n == null -> "Número inválido"
            n <= 0 -> "Debe ser > 0"
            n > 100 -> "Máximo 100 números"
            else -> null
        }
        if (e != null) {
            _ui.update { it.copy(errN = e) }
            return
        }
        _ui.update {
            it.copy(
                entradas = List(n!!) { "" },
                errores  = List(n) { null },
                resultado = null,
                errN = null
            )
        }
    }

    fun onValorChange(index: Int, value: String) {
        if (index !in _ui.value.entradas.indices) return
        val nuevas = _ui.value.entradas.toMutableList()
        val errs = _ui.value.errores.toMutableList()
        nuevas[index] = sanitizeDouble(value)
        errs[index] = null
        _ui.update { it.copy(entradas = nuevas, errores = errs, resultado = null) }
    }

    private fun validar(): Boolean {
        val errs = _ui.value.errores.toMutableList()
        var ok = true
        _ui.value.entradas.forEachIndexed { i, txt ->
            val v = parseD(txt)
            val e = when {
                txt.isBlank() -> "Requerido"
                v == null -> "Número inválido"
                else -> null
            }
            errs[i] = e
            if (e != null) ok = false
        }
        _ui.update { it.copy(errores = errs) }
        return ok
    }

    fun calcular() {
        if (_ui.value.entradas.isEmpty()) {
            _ui.update { it.copy(errN = "Primero indica n y genera los campos") }
            return
        }
        if (!validar()) return
        val lista = _ui.value.entradas.map { parseD(it)!! }
        val r = mayorDeN(lista)
        _ui.update { it.copy(resultado = r) }
    }

    fun limpiar() {
        _ui.value = MayorNUiState()
    }
}