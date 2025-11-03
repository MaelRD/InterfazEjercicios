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
fun BilleteScreen(onBack: () -> Unit, vm: BilleteViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    var showHelp by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    // Formato MXN
    val fmtMx = remember {
        NumberFormat.getCurrencyInstance(Locale("es","MX")).apply {
            currency = Currency.getInstance("MXN")
            maximumFractionDigits = 2
        }
    }

    fun share() {
        val r = state.result ?: return
        val txt = buildString {
            appendLine("Precio de billete por distancia")
            appendLine("Distancia: ${state.distanciaText} km")
            appendLine("Tiempo: ${state.tiempoText} h")
            appendLine("Precio: ${fmtMx.format(r.precioFinal)}" + if (r.aplicaDescuento) " (con 20% desc.)" else "")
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
                title = { Text("6) Precio de billete") },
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
                    Text("✈️ Precio del billete por distancia",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "d × $20; si d > 500 km, 20% de descuento.",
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
                    OutlinedTextField(
                        value = state.distanciaText,
                        onValueChange = vm::onDistanciaChange,
                        label = { Text("Distancia (km)") },
                        singleLine = true,
                        isError = state.errDistancia != null,
                        supportingText = { state.errDistancia?.let { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dField")
                    )
                    OutlinedTextField(
                        value = state.tiempoText,
                        onValueChange = vm::onTiempoChange,
                        label = { Text("Tiempo (h)") },
                        singleLine = true,
                        isError = state.errTiempo != null,
                        supportingText = { state.errTiempo?.let { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tField")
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
                        Text("Precio final: ${fmtMx.format(r.precioFinal)}",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text("Precio base: ${fmtMx.format(r.precioBruto)}")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (r.aplicaDescuento) {
                                AssistChip(onClick = {}, label = { Text("Descuento 20% aplicado") })
                            } else {
                                AssistChip(onClick = {}, label = { Text("Sin descuento") })
                            }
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

    // Ayuda
    if (showHelp) {
        ModalBottomSheet(onDismissRequest = { showHelp = false }) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ayuda — Precio de billete", style = MaterialTheme.typography.titleMedium)
                Divider()
                Text("• Fórmula: precio = distancia(km) × 20 MXN.")
                Text("• Descuento: si distancia > 500 km, aplica 20% de descuento.")
                Text("• El tiempo (h) se captura y valida, pero no afecta el precio.")
                OutlinedButton(onClick = { showHelp = false }) { Text("Cerrar") }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}