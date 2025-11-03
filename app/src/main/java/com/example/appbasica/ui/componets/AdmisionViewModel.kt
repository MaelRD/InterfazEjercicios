package com.example.appbasica.ui.screens

import androidx.lifecycle.ViewModel
import com.example.appbasica.domain.AdmisionResult
import com.example.appbasica.domain.evaluarAdmision
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AdmisionUiState(
    val matricula: String = "",
    val carrera: String? = null,
    val promedioText: String = "",
    val errMatricula: String? = null,
    val errCarrera: String? = null,
    val errPromedio: String? = null,
    val result: AdmisionResult? = null,
    val dropdownExpanded: Boolean = false
)

class AdmisionViewModel : ViewModel() {
    private val _ui = MutableStateFlow(AdmisionUiState())
    val ui: StateFlow<AdmisionUiState> = _ui.asStateFlow()

    val carreras = listOf("Sistemas", "Industrial", "Contabilidad")

    private fun sanitizePromedio(s: String) = s.filter { it.isDigit() || it == '.' || it == ',' }
    private fun parseD(s: String) = s.replace(",", "").toDoubleOrNull()

    fun onMatriculaChange(s: String) {
        _ui.update { it.copy(matricula = s, errMatricula = null, result = null) }
    }

    fun onPromedioChange(s: String) {
        _ui.update { it.copy(promedioText = sanitizePromedio(s), errPromedio = null, result = null) }
    }

    fun onCarreraClick() {
        _ui.update { it.copy(dropdownExpanded = !it.dropdownExpanded) }
    }

    fun onCarreraSelect(c: String) {
        _ui.update { it.copy(carrera = c, dropdownExpanded = false, errCarrera = null, result = null) }
    }

    fun onDismissDropdown() {
        _ui.update { it.copy(dropdownExpanded = false) }
    }

    private fun validate(): Boolean {
        val prom = parseD(_ui.value.promedioText)
        val eMat = if (_ui.value.matricula.isBlank()) "Requerido" else null
        val eCar = if (_ui.value.carrera == null) "Selecciona una carrera" else null
        val ePro = when {
            _ui.value.promedioText.isBlank() -> "Requerido"
            prom == null -> "Número inválido"
            prom !in 0.0..10.0 -> "0.0 a 10.0"
            else -> null
        }
        _ui.update { it.copy(errMatricula = eMat, errCarrera = eCar, errPromedio = ePro) }
        return eMat == null && eCar == null && ePro == null
    }

    fun calcular() {
        if (!validate()) return
        val prom = parseD(_ui.value.promedioText)!!
        val res = evaluarAdmision(_ui.value.matricula, _ui.value.carrera!!, prom)
        _ui.update { it.copy(result = res) }
    }

    fun limpiar() {
        _ui.update { AdmisionUiState() }
    }
}