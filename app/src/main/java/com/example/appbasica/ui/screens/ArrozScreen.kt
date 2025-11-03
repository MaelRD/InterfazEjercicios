@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.appbasica.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appbasica.domain.ArrozGambas
import com.example.appbasica.domain.ArrozGambasCalculator
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

@Composable
fun ArrozScreen(onBack: () -> Unit, vm: ArrozViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    var showHelp by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    // Formatos es-MX (decimal . y miles ,)
    val numSymbols = DecimalFormatSymbols(Locale("es","MX")).apply {
        decimalSeparator = '.'
        groupingSeparator = ','
    }
    val fmtKg = remember { DecimalFormat("#,##0.00", numSymbols) }
    val fmtMx = remember {
        NumberFormat.getCurrencyInstance(Locale("es","MX")).apply {
            currency = Currency.getInstance("MXN")
            maximumFractionDigits = 2
        }
    }

    fun share(r: ArrozGambas) {
        val text = buildString {
            appendLine("Arroz y Gambas — cálculo")
            appendLine("Comensales: ${state.comensales}")
            appendLine("Arroz: ${fmtKg.format(r.kgArroz)} kg")
            appendLine("Gambas: ${fmtKg.format(r.kgGambas)} kg")
            appendLine("Costo total: ${fmtMx.format(r.costoTotal)}")
        }
        ctx.startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                },
                "Compartir resultado"
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("3) Arroz y Gambas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { showHelp = true }) {
                        Icon(Icons.Filled.Info, contentDescription = "Ayuda")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
        ) {
            // HERO — mismo look que Distancia/HM
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        )
                    )
                    .padding(vertical = 18.dp, horizontal = 16.dp)
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text("🍤 Arroz y gambas para comensales",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Ingresa comensales y precios por kg. Calcula kg y costo total (MXN).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tarjeta de inputs
            ElevatedCard(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .testTag("inputsCard")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = state.comensales,
                        onValueChange = vm::onComensalesChange,
                        label = { Text("Comensales") },
                        singleLine = true,
                        isError = state.errN != null,
                        supportingText = { state.errN?.let { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nField")
                    )
                    OutlinedTextField(
                        value = state.precioArroz,
                        onValueChange = vm::onPrecioArrozChange,
                        label = { Text("Precio/kg arroz (MXN)") },
                        singleLine = true,
                        isError = state.errPA != null,
                        supportingText = { state.errPA?.let { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pArrozField")
                    )
                    OutlinedTextField(
                        value = state.precioGambas,
                        onValueChange = vm::onPrecioGambasChange,
                        label = { Text("Precio/kg gambas (MXN)") },
                        singleLine = true,
                        isError = state.errPG != null,
                        supportingText = { state.errPG?.let { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pGambasField")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = vm::calcular,
                            modifier = Modifier.weight(1f).testTag("calcButton"),
                        ) { Text("Calcular") }
                        OutlinedButton(
                            onClick = vm::limpiar,
                            modifier = Modifier.weight(1f)
                        ) { Text("Limpiar") }
                    }
                }
            }

            // Resultado
            state.result?.let { r ->
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("resultCard")
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Resultado", style = MaterialTheme.typography.titleMedium)
                        Text("Arroz: ${fmtKg.format(r.kgArroz)} kg")
                        Text("Gambas: ${fmtKg.format(r.kgGambas)} kg")
                        Text("Costo total: ${fmtMx.format(r.costoTotal)}", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { share(r) }) { Text("Compartir") }
                            AssistChip(onClick = {}, label = { Text("n/4 × 0.5 kg (arroz)") })
                            AssistChip(onClick = {}, label = { Text("n/4 × 0.25 kg (gambas)") })
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // BottomSheet de ayuda
    if (showHelp) {
        ModalBottomSheet(onDismissRequest = { showHelp = false }) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ayuda — Arroz y Gambas", style = MaterialTheme.typography.titleMedium)
                Divider()
                Text("• Fórmulas:")
                Text("  - Arroz = (n / 4) × 0.5  kg")
                Text("  - Gambas = (n / 4) × 0.25 kg")
                Text("  - Costo total = (Arroz × $/kg) + (Gambas × $/kg)")
                Text("• Reglas: n > 0 y precios ≥ 0. Usa punto (.) como separador decimal.")
                OutlinedButton(onClick = { showHelp = false }) { Text("Cerrar") }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}


data class ArrozUiState(
    val comensales: String = "",
    val precioArroz: String = "",
    val precioGambas: String = "",
    val errN: String? = null,
    val errPA: String? = null,
    val errPG: String? = null,
    val result: ArrozGambas? = null
)

class ArrozViewModel : androidx.lifecycle.ViewModel() {
    private val calc = ArrozGambasCalculator()
    private val _ui = kotlinx.coroutines.flow.MutableStateFlow(ArrozUiState())
    val ui: kotlinx.coroutines.flow.StateFlow<ArrozUiState> = _ui

    private fun onlyDigits(s: String) = s.filter { it.isDigit() } // para n
    private fun sanitizeMoney(s: String) = s.filter { it.isDigit() || it == '.' || it == ',' }
    private fun parseD(s: String) = s.replace(",", "").toDoubleOrNull()

    fun onComensalesChange(s: String) {
        _ui.value = _ui.value.copy(comensales = onlyDigits(s), result = null, errN = null)
    }
    fun onPrecioArrozChange(s: String) {
        _ui.value = _ui.value.copy(precioArroz = sanitizeMoney(s), result = null, errPA = null)
    }
    fun onPrecioGambasChange(s: String) {
        _ui.value = _ui.value.copy(precioGambas = sanitizeMoney(s), result = null, errPG = null)
    }

    private fun validate(): Boolean {
        val n = _ui.value.comensales.toIntOrNull()
        val pa = parseD(_ui.value.precioArroz)
        val pg = parseD(_ui.value.precioGambas)

        val errN = when {
            _ui.value.comensales.isBlank() -> "Requerido"
            n == null -> "Número inválido"
            n <= 0 -> "Debe ser > 0"
            else -> null
        }
        val errPA = when {
            _ui.value.precioArroz.isBlank() -> "Requerido"
            pa == null -> "Número inválido"
            pa < 0 -> "Debe ser ≥ 0"
            else -> null
        }
        val errPG = when {
            _ui.value.precioGambas.isBlank() -> "Requerido"
            pg == null -> "Número inválido"
            pg < 0 -> "Debe ser ≥ 0"
            else -> null
        }

        _ui.value = _ui.value.copy(errN = errN, errPA = errPA, errPG = errPG)
        return errN == null && errPA == null && errPG == null
    }

    fun calcular() {
        if (!validate()) return
        val n = _ui.value.comensales.toInt()
        val pa = parseD(_ui.value.precioArroz)!!
        val pg = parseD(_ui.value.precioGambas)!!
        val r = calc.execute(n, pa, pg)
        _ui.value = _ui.value.copy(result = r)
    }

    fun limpiar() {
        _ui.value = ArrozUiState()
    }
}
