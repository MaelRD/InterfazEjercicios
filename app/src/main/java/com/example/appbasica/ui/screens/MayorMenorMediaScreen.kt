@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.appbasica.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MayorMenorScreen(onBack: () -> Unit, vm: MayorMenorViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    var showHelp by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    // Formato es-MX: 2 decimales
    val symbols = DecimalFormatSymbols(Locale("es","MX")).apply {
        decimalSeparator = '.'
        groupingSeparator = ','
    }
    val fmt2 = remember { DecimalFormat("#,##0.00", symbols) }

    fun share() {
        val r = state.result ?: return
        val txt = buildString {
            appendLine("Mayor, menor y media")
            appendLine("n = ${state.entradas.size}")
            appendLine("Mayor: ${r.mayor}")
            appendLine("Menor: ${r.menor}")
            appendLine("Media: ${fmt2.format(r.media)}")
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
                title = { Text("8) Mayor / Menor / Media") },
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
            // HERO — consistente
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
                    Text("📊 Mayor, menor y media",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Define n y captura n enteros. Calcula y observa el minigráfico.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Card de n + acciones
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
                        label = { Text("Cantidad n (enteros)") },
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

            // Lista dinámica
            if (state.entradas.isNotEmpty()) {
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("listCard")
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Captura los ${{ state.entradas.size }} números",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(state.entradas) { idx, value ->
                                ElevatedCard(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("Número ${idx + 1}")
                                        OutlinedTextField(
                                            value = value,
                                            onValueChange = { vm.setNumero(idx, it) },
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

            // Resultado + mini gráfico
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
                        Text("Mayor: ${r.mayor}")
                        Text("Menor: ${r.menor}")
                        Text("Media: ${fmt2.format(r.media)}")
                        // Mini gráfico de puntos (sparkline puntual)
                        Spacer(Modifier.height(8.dp))
                        DotPlot(
                            values = state.entradas.mapNotNull { it.toIntOrNull() },
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = {}, label = { Text("n = ${state.entradas.size}") })
                            AssistChip(onClick = {}, label = { Text("μ ≈ ${fmt2.format(r.media)}") })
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
                Text("Ayuda — Mayor, menor y media", style = MaterialTheme.typography.titleMedium)
                Divider()
                Text("• Mayor: el valor más grande de la lista.")
                Text("• Menor: el valor más pequeño.")
                Text("• Media: suma de todos / n.")
                Text("• Debes generar la lista con n > 0 y llenar todos los campos con enteros.")
                OutlinedButton(onClick = { showHelp = false }) { Text("Cerrar") }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/** Minigráfico: puntos en línea, normalizados al rango [menor.mayor]. */
@Composable
private fun DotPlot(values: List<Int>, color: Color, height: Dp = 64.dp) {
    if (values.isEmpty()) return
    val min = values.minOrNull()!!
    val max = values.maxOrNull()!!
    val range = (max - min).coerceAtLeast(1) // evitar div/0

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .testTag("dotPlot")
    ) {
        val w = size.width
        val h = size.height
        val stepX = if (values.size == 1) 0f else w / (values.size - 1).toFloat()
        val radius = 4f

        values.forEachIndexed { i, v ->
            val norm = (v - min).toFloat() / range.toFloat()
            val y = h - (norm * h) // 0 arriba, 1 abajo → invertimos
            val x = stepX * i
            drawCircle(
                color = color,
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}