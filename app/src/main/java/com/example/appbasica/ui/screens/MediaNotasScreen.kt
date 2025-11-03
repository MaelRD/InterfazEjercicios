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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun MediaNotasScreen(onBack: () -> Unit, vm: MediaNotasViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    var showHelp by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    // Formato es-MX con 2 decimales
    val symbols = DecimalFormatSymbols(Locale("es","MX")).apply {
        decimalSeparator = '.'
        groupingSeparator = ','
    }
    val fmt2 = remember { DecimalFormat("#,##0.00", symbols) }

    fun share() {
        val r = state.result ?: return
        val txt = buildString {
            appendLine("Media de notas")
            appendLine("n = ${state.entradas.size}")
            appendLine("Media: ${fmt2.format(r.media)}")
            appendLine(if (r.aprobado) "Aprobado" else "Reprobado")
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
                title = { Text("9) Media de notas (0–10)") },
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
                    Text("📝 Media de notas (0–10)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Define n, captura n calificaciones y calcula la media.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Card n + acciones
            ElevatedCard(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .testTag("inputsCard")
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.nText,
                        onValueChange = vm::onNChange,
                        label = { Text("Cantidad n") },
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

            // Lista de notas
            if (state.entradas.isNotEmpty()) {
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("listCard")
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Captura ${state.entradas.size} notas (0–10, 2 decimales máx.)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(state.entradas) { idx, value ->
                                ElevatedCard(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("Nota ${idx + 1}")
                                        OutlinedTextField(
                                            value = value,
                                            onValueChange = { vm.setNota(idx, it) },
                                            singleLine = true,
                                            isError = state.errores.getOrNull(idx) != null,
                                            supportingText = {
                                                state.errores.getOrNull(idx)?.let { e -> Text(e) }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("item_$idx")
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = vm::calcular,
                                modifier = Modifier.weight(1f).testTag("calcButton")
                            ) { Text("Calcular") }
                            OutlinedButton(
                                onClick = { if (state.result != null) share() },
                                enabled = state.result != null,
                                modifier = Modifier.weight(1f)
                            ) { Text("Compartir") }
                        }
                    }
                }
            }

            // Resultado
            state.result?.let { r ->
                Spacer(Modifier.height(12.dp))
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("resultCard")
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Resultado", style = MaterialTheme.typography.titleMedium)
                        Text("Media: ${fmt2.format(r.media)}",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        val label = if (r.aprobado) "Aprobado" else "Reprobado"
                        val color = if (r.aprobado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        AssistChip(
                            onClick = {},
                            label = { Text(label) },
                            colors = AssistChipDefaults.assistChipColors(labelColor = color)
                        )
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
                Text("Ayuda — Media de notas", style = MaterialTheme.typography.titleMedium)
                Divider()
                Text("• Media = (suma de notas) / n.")
                Text("• Cada nota debe estar en el rango 0.0 a 10.0.")
                Text("• Se considera 'Aprobado' si la media ≥ 6.0.")
                OutlinedButton(onClick = { showHelp = false }) { Text("Cerrar") }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}