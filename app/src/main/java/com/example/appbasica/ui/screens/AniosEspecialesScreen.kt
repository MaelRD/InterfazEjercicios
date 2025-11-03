@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.appbasica.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AniosScreen(onBack: () -> Unit, vm: AniosViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    var showHelp by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("7) Años especiales 2000–2099") },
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
                    Text(
                        "📅 Años que cumplen la condición dada",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Rango fijo 2000–2099. Presiona Calcular y navega por páginas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Acciones
            ElevatedCard(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .testTag("actionsCard")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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

            // Resultados
            if (state.isEmptyResult) {
                // Estado: sin resultados
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("emptyCard")
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Sin resultados en 2000–2099 con la regla actual.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        AssistChip(onClick = { showHelp = true }, label = { Text("Ver regla") })
                    }
                }
            } else if (state.calculados.isNotEmpty()) {
                val page = vm.paginaActual()
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("resultCard")
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Resultados", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Página ${state.pageIndex + 1} de ${vm.totalPaginas()}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier
                                .heightIn(max = 360.dp)
                                .testTag("list"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(page) { year ->
                                ElevatedCard(Modifier.fillMaxWidth()) {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Año")
                                        Text("$year", style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = vm::anterior,
                                enabled = state.pageIndex > 0,
                                modifier = Modifier.weight(1f)
                            ) { Text("Anterior") }
                            OutlinedButton(
                                onClick = vm::siguiente,
                                enabled = state.pageIndex < vm.totalPaginas() - 1,
                                modifier = Modifier.weight(1f)
                            ) { Text("Siguiente") }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // Sheet de ayuda
    if (showHelp) {
        ModalBottomSheet(onDismissRequest = { showHelp = false }) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ayuda — Años especiales", style = MaterialTheme.typography.titleMedium)
                Divider()
                Text("Condición exacta usada para i en 2000..2099:")
                Text("• i % 4 == 0  (múltiplo de 4)")
                Text("• (i / 100) % 13 == 0  (centenares divisible entre 13)")
                Text("• (i % 100) / 10 + (i % 10) == 13  (suma de decena+unidad = 13)")
                Text("Nota: En 2000–2099, (i/100) es 20; 20 % 13 ≠ 0, por eso no hay resultados.")
                OutlinedButton(onClick = { showHelp = false }) { Text("Cerrar") }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}