@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.appbasica.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EleccionesScreen(
    onBack: () -> Unit,
    vm: EleccionesViewModel = viewModel()
) {
    val ui by vm.ui.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🗳️ Elecciones – Primera vuelta") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier
                .padding(pad)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                OutlinedTextField(
                    value = ui.dText,
                    onValueChange = vm::onDChange,
                    label = { Text("Número de distritos") },
                    isError = ui.errD != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { ui.errD?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = ui.cText,
                    onValueChange = vm::onCChange,
                    label = { Text("Número de candidatos") },
                    isError = ui.errC != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { ui.errC?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = vm::generarTabla) { Text("Generar tabla") }
                    OutlinedButton(onClick = vm::limpiar) { Text("Limpiar") }
                }
            }

            if (ui.celdas.isNotEmpty()) {
                items(ui.celdas.size) { i ->
                    Text("Distrito ${i + 1}", style = MaterialTheme.typography.titleMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ui.celdas[i].forEachIndexed { j, txt ->
                            OutlinedTextField(
                                value = txt,
                                onValueChange = { vm.setVoto(i, j, it) },
                                label = { Text("Candidato ${j + 1}") },
                                isError = ui.errores.getOrNull(i)?.getOrNull(j) != null,
                                supportingText = {
                                    ui.errores.getOrNull(i)?.getOrNull(j)?.let { Text(it) }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item {
                    Button(onClick = vm::calcular, modifier = Modifier.fillMaxWidth()) {
                        Text("Calcular resultado")
                    }
                }
            }

            ui.result?.let { r ->
                item {
                    Divider(Modifier.padding(vertical = 12.dp))
                    Text("Resultados totales", style = MaterialTheme.typography.titleMedium)
                    r.totalesPorCandidato.forEachIndexed { i, v ->
                        Text("Candidato ${i + 1}: $v votos (${r.porcentajes[i]}%)")
                    }
                    Spacer(Modifier.height(8.dp))
                    if (r.ganadorIndex != null)
                        Text("✅ Ganador: Candidato ${r.ganadorIndex + 1}")
                    else
                        Text("⚠️ No hay ganador en primera vuelta.")
                }
            }
        }
    }
}