@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.appbasica.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appbasica.ui.componets.StackedBar

@Composable
fun HmScreen(onBack: () -> Unit, vm: HmViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    val ctx = LocalContext.current
    var showHelp by remember { mutableStateOf(false) }

    fun share() {
        val h = state.hPercent ?: return
        val m = state.mPercent ?: return
        val text = buildString {
            appendLine("Porcentajes H/M")
            appendLine("n = ${state.seleccion.size}")
            appendLine("H: ${"%.2f".format(h)}% · M: ${"%.2f".format(m)}%")
        }
        vm.setLastShared(text)
        ctx.startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                },
                "Compartir resultados"
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("2) Porcentajes H/M") },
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
            // HERO — mismo estilo que Distancia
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
                    Text("👥 Porcentajes H/M", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Genera la lista y marca H o M por alumno.",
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
                        value = state.nText,
                        onValueChange = vm::onNChange,
                        label = { Text("Cantidad de alumnos (n)") },
                        singleLine = true,
                        isError = state.errorN != null,
                        supportingText = { state.errorN?.let { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nField")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = vm::generarLista,
                            modifier = Modifier.weight(1f).testTag("genButton")
                        ) { Text("Generar lista") }
                        OutlinedButton(
                            onClick = vm::limpiar,
                            modifier = Modifier.weight(1f)
                        ) { Text("Limpiar") }
                    }
                }
            }

            // Lista de selección H/M
            if (state.seleccion.isNotEmpty()) {
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("listCard")
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Selecciona sexo por alumno",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier
                                .heightIn(max = 320.dp)
                                .semantics { contentDescription = "Lista de alumnos para selección H o M" },
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(state.seleccion) { idx, c ->
                                ElevatedCard(Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Alumno ${idx + 1}", modifier = Modifier.weight(1f))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(end = 8.dp)
                                            ) {
                                                RadioButton(
                                                    selected = (c == 'H'),
                                                    onClick = { vm.setSexo(idx, 'H') }
                                                )
                                                Text("H")
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                RadioButton(
                                                    selected = (c == 'M'),
                                                    onClick = { vm.setSexo(idx, 'M') }
                                                )
                                                Text("M")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Button(
                                onClick = vm::calcular,
                                enabled = state.canCalc,
                                modifier = Modifier.weight(1f).testTag("calcButton")
                            ) { Text("Calcular") }
                            OutlinedButton(
                                onClick = { if (state.hPercent != null) share() },
                                enabled = state.hPercent != null,
                                modifier = Modifier.weight(1f)
                            ) { Text("Compartir") }
                        }
                    }
                }
            }

            // Resultado
            if (state.hPercent != null && state.mPercent != null) {
                Spacer(Modifier.height(12.dp))
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("resultCard")
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Resultados", style = MaterialTheme.typography.titleMedium)
                        Text("H: ${"%.2f".format(state.hPercent)}% · M: ${"%.2f".format(state.mPercent)}%")
                        StackedBar(
                            hPercent = state.hPercent ?: 0.0,
                            mPercent = state.mPercent ?: 0.0
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = {}, label = { Text("n = ${state.seleccion.size}") })
                            AssistChip(onClick = {}, label = { Text("H ${"%.0f".format(state.hPercent)}%") })
                            AssistChip(onClick = {}, label = { Text("M ${"%.0f".format(state.mPercent)}%") })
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
                Text("Ayuda — Porcentajes H/M", style = MaterialTheme.typography.titleMedium)
                Divider()
                Text("• Genera la lista con n > 0.")
                Text("• Marca H o M para cada alumno.")
                Text("• %H = (#H / n) × 100; %M = 100 − %H.")
                Text("• Valida que toda la lista esté completa.")
                OutlinedButton(onClick = { showHelp = false }) { Text("Cerrar") }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
