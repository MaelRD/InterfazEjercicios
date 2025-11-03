package com.example.appbasica.ui.screens

import androidx.lifecycle.ViewModel
import com.example.appbasica.domain.calcularAniosEspeciales
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max
import kotlin.math.min

data class AniosUiState(
    val calculados: List<Int> = emptyList(),
    val pageIndex: Int = 0,
    val pageSize: Int = 20,
    val isEmptyResult: Boolean = false
)

class AniosViewModel : ViewModel() {
    private val _ui = MutableStateFlow(AniosUiState())
    val ui: StateFlow<AniosUiState> = _ui.asStateFlow()

    fun calcular() {
        val list = calcularAniosEspeciales()
        _ui.update {
            it.copy(
                calculados = list,
                pageIndex = 0,
                isEmptyResult = list.isEmpty()
            )
        }
    }

    fun siguiente() {
        val total = _ui.value.calculados.size
        val lastPage = if (total == 0) 0 else (total - 1) / _ui.value.pageSize
        _ui.update { s -> s.copy(pageIndex = min(s.pageIndex + 1, lastPage)) }
    }

    fun anterior() {
        _ui.update { s -> s.copy(pageIndex = max(s.pageIndex - 1, 0)) }
    }

    fun limpiar() {
        _ui.value = AniosUiState()
    }

    fun paginaActual(): List<Int> {
        val s = _ui.value
        val from = s.pageIndex * s.pageSize
        val to = min(from + s.pageSize, s.calculados.size)
        return if (from in 0..to && to <= s.calculados.size) s.calculados.subList(from, to) else emptyList()
    }

    fun totalPaginas(): Int {
        val total = _ui.value.calculados.size
        if (total == 0) return 1
        return (total - 1) / _ui.value.pageSize + 1
    }
}