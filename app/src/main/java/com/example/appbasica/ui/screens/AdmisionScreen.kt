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
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun AdmisionScreen(onBack: () -> Unit, vm: AdmisionViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    val ctx = LocalContext.current
    var showHelp by remember { mutableStateOf(false) }

    // Formato es-MX para promedio (2 decimales al mostrar)
    val symbols = DecimalFormatSymbols(Locale("es","MX")).apply {
        decimalSeparator = '.'
        groupingSeparator = ','
    }
    val fmt2 = remember { DecimalFormat("#,##0.00", symbols) }

    fun share() {
        val r = state.result ?: return
        val txt = buildString {
            appendLine("Admisión por carrera")
            appendLine("Matrícula: ${state.matricula}")
            appendLine("Carrera: ${r.carrera}")
            appendLine("Promedio: ${fmt2.format(r.promedio)}")
            appendLine("Resultado: ${r.mensaje}")
        }
        ctx.startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, txt)
                },
                "Compartir resultado"
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("5) Admisión por carrera") },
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
            // HERO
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
                    Text("🎓 Evaluación de admisión",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Matrícula, carrera y promedio (0–10).",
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
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.matricula,
                        onValueChange = vm::onMatriculaChange,
                        label = { Text("Matrícula") },
                        singleLine = true,
                        isError = state.errMatricula != null,
                        supportingText = { state.errMatricula?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth().testTag("matField")
                    )

                    // Dropdown de carrera (Material3 Exposed)
                    ExposedDropdownMenuBox(
                        expanded = state.dropdownExpanded,
                        onExpandedChange = { vm.onCarreraClick() }
                    ) {
                        OutlinedTextField(
                            value = state.carrera ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Carrera") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = state.dropdownExpanded) },
                            isError = state.errCarrera != null,
                            supportingText = { state.errCarrera?.let { Text(it) } },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                                .testTag("carreraField")
                        )
                        ExposedDropdownMenu(
                            expanded = state.dropdownExpanded,
                            onDismissRequest = vm::onDismissDropdown
                        ) {
                            vm.carreras.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c) },
                                    onClick = { vm.onCarreraSelect(c) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.promedioText,
                        onValueChange = vm::onPromedioChange,
                        label = { Text("Promedio (0–10)") },
                        singleLine = true,
                        isError = state.errPromedio != null,
                        supportingText = { state.errPromedio?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth().testTag("promField")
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
                        val color = if (r.aceptado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        AssistChip(
                            onClick = {},
                            label = { Text(r.mensaje) },
                            colors = AssistChipDefaults.assistChipColors(
                                labelColor = color
                            )
                        )
                        Text("Carrera: ${r.carrera}")
                        Text("Promedio: ${fmt2.format(r.promedio)}")
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { share() }) { Text("Compartir") }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // Ayuda
    if (showHelp) {
        ModalBottomSheet(onDismissRequest = { showHelp = false }) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ayuda — Admisión por carrera", style = MaterialTheme.typography.titleMedium)
                Divider()
                Text("• Catálogo de requisitos:")
                Text("  - Sistemas ≥ 8.5")
                Text("  - Industrial ≥ 8.0")
                Text("  - Contabilidad ≥ 7.5")
                Text("• Ingresar promedio entre 0.0 y 10.0.")
                Text("• La matrícula es obligatoria.")
                OutlinedButton(onClick = { showHelp = false }) { Text("Cerrar") }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}