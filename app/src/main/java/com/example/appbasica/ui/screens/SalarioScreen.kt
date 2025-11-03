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
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

@Composable
fun SalarioScreen(onBack: () -> Unit, vm: SalarioViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    var showHelp by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    // Formato moneda MXN (es-MX)
    val fmtMx = remember {
        NumberFormat.getCurrencyInstance(Locale("es","MX")).apply {
            currency = Currency.getInstance("MXN")
            maximumFractionDigits = 2
        }
    }

    fun share() {
        val r = state.result ?: return
        val nivel = state.nivelText.ifBlank { "?" }
        val text = buildString {
            appendLine("Nuevo salario por nivel")
            appendLine("Nivel: $nivel")
            appendLine("Salario nuevo: ${fmtMx.format(r.salarioNuevo)}")
            appendLine("Diferencia: ${fmtMx.format(r.diferencia)}")
            appendLine("Incremento: ${"%.1f".format(r.incrementoPorc * 100)}%")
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
                title = { Text("4) Nuevo salario por nivel") },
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
            // HERO — mismo look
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
                    Text("💼 Nuevo salario por nivel académico",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Selecciona nivel (1–4) e ingresa salario base (MXN).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Inputs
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
                    // Nivel (Dropdown simple basado en texto filtrado a dígitos)
                    ExposedDropdownMenuBox(
                        expanded = false, // sin menú: campo controlado por dígitos 1..4 (evitamos KeyboardOptions)
                        onExpandedChange = {}
                    ) {
                        OutlinedTextField(
                            value = state.nivelText,
                            onValueChange = vm::onNivelChange,
                            label = { Text("Nivel (1–4)") },
                            singleLine = true,
                            isError = state.errNivel != null,
                            supportingText = { state.errNivel?.let { Text(it) } },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                                .testTag("nivelField")
                        )
                    }

                    OutlinedTextField(
                        value = state.salarioBaseText,
                        onValueChange = vm::onSalarioChange,
                        label = { Text("Salario base (MXN)") },
                        singleLine = true,
                        isError = state.errSalario != null,
                        supportingText = { state.errSalario?.let { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("salarioField")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = vm::calcular,
                            modifier = Modifier.weight(1f).testTag("calcButton")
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
                        Text("Salario nuevo: ${fmtMx.format(r.salarioNuevo)}",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text("Diferencia: ${fmtMx.format(r.diferencia)}")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = {}, label = { Text("Nivel ${state.nivelText}") })
                            AssistChip(onClick = {}, label = { Text("${"%.1f".format(r.incrementoPorc * 100)}% incremento") })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { share() }) { Text("Compartir") }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showHelp) {
        ModalBottomSheet(onDismissRequest = { showHelp = false }) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ayuda — Nuevo salario por nivel", style = MaterialTheme.typography.titleMedium)
                Divider()
                Text("• Niveles e incrementos:")
                Text("  1 → 3.5%   ·   2 → 4.1%")
                Text("  3 → 4.8%   ·   4 → 5.3%")
                Text("• Reglas: nivel entre 1 y 4, salario base ≥ 0.")
                Text("• Cálculo: nuevo = base + (base × %), diferencia = base × %.")
                OutlinedButton(onClick = { showHelp = false }) { Text("Cerrar") }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}