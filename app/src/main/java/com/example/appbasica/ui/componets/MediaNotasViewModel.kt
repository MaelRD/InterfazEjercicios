package com.example.appbasica.ui.screens

import androidx.lifecycle.ViewModel
import com.example.appbasica.domain.MediaNotas
import com.example.appbasica.domain.calcMediaNotas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MediaNotasUiState(
    val nText: String = "",
    val errorN: String? = null,
    val entradas: List<String> = emptyList(),   // textos
    val errores: List<String?> = emptyList(),   // error por campo
    val result: MediaNotas? = null
)

class MediaNotasViewModel : ViewModel() {
    private val _ui = MutableStateFlow(MediaNotasUiState())
    val ui: StateFlow<MediaNotasUiState> = _ui.asStateFlow()

    private fun onlyDigits(s: String) = s.filter { it.isDigit() }
    private fun sanitize(s: String) = s.filter { it.isDigit() || it == '.' || it == ',' }
    private fun parseD(s: String) = s.replace(",", "").toDoubleOrNull()

    fun onNChange(s: String) {
        _ui.update { it.copy(nText = onlyDigits(s), errorN = null, result = null) }
    }

    fun generarLista() {
        val n = _ui.value.nText.toIntOrNull()
        val err = when {
            _ui.value.nText.isBlank() -> "Requerido"
            n == null -> "Número inválido"
            n <= 0 -> "Debe ser > 0"
            n > 200 -> "Máximo 200"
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

    fun setNota(index: Int, value: String) {
        if (index !in _ui.value.entradas.indices) return
        val e = _ui.value.entradas.toMutableList()
        e[index] = sanitize(value)
        val errs = _ui.value.errores.toMutableList()
        errs[index] = null
        _ui.update { it.copy(entradas = e, errores = errs, result = null) }
    }

    private fun validarCampos(): Boolean {
        val errs = _ui.value.entradas.map { s ->
            val v = parseD(s)
            when {
                s.isBlank() -> "Requerido"
                v == null -> "Número inválido"
                v !in 0.0..10.0 -> "0.0 a 10.0"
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
        val notas = _ui.value.entradas.map { parseD(it)!! }
        val r = calcMediaNotas(notas)
        _ui.update { it.copy(result = r) }
    }

    fun limpiar() {
        _ui.value = MediaNotasUiState()
    }
}