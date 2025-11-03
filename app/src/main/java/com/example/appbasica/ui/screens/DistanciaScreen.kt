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
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun DistanciaScreen(onBack: () -> Unit) {
    // Locale es-MX con '.' decimal y ',' miles
    val symbols = DecimalFormatSymbols(Locale("es", "MX")).apply {
        decimalSeparator = '.'
        groupingSeparator = ','
    }
    val fmt = remember { DecimalFormat("#,##0.00", symbols) }

    var v by remember { mutableStateOf("") }
    var t by remember { mutableStateOf("") }
    var errV by remember { mutableStateOf<String?>(null) }
    var errT by remember { mutableStateOf<String?>(null) }
    var res by remember { mutableStateOf<Double?>(null) }
    var showHelp by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    fun sanitize(s: String) = s.filter { it.isDigit() || it == '.' || it == ',' }
    fun parseD(s: String) = s.replace(",", "").toDoubleOrNull()

    fun validar(): Boolean {
        val dv = parseD(v)
        val dt = parseD(t)
        errV = when {
            v.isBlank() -> "Requerido"
            dv == null -> "Número inválido"
            dv < 0 -> "Debe ser ≥ 0"
            else -> null
        }
        errT = when {
            t.isBlank() -> "Requerido"
            dt == null -> "Número inválido"
            dt < 0 -> "Debe ser ≥ 0"
            else -> null
        }
        return errV == null && errT == null
    }

    fun share(dist: Double) {
        val text = "Distancia = v × t\nv = $v m/s, t = $t s\nResultado: ${fmt.format(dist)} m"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        ctx.startActivity(Intent.createChooser(intent, "Compartir resultado"))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("1) Distancia = v·t") },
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
            // HERO — mismo estilo que Home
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
                    Text("🚀 Distancia recorrida", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Ingresa velocidad (m/s) y tiempo (s).",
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
                        value = v,
                        onValueChange = { v = sanitize(it) },
                        label = { Text("Velocidad (m/s)") },
                        isError = errV != null,
                        supportingText = { errV?.let { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vField")
                    )
                    OutlinedTextField(
                        value = t,
                        onValueChange = { t = sanitize(it) },
                        label = { Text("Tiempo (s)") },
                        isError = errT != null,
                        supportingText = { errT?.let { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tField")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                if (validar()) res = parseD(v)!! * parseD(t)!!
                            },
                            enabled = v.isNotBlank() && t.isNotBlank(),
                            modifier = Modifier.weight(1f).testTag("calcButton")
                        ) { Text("Calcular") }

                        OutlinedButton(
                            onClick = {
                                v = ""; t = ""; errV = null; errT = null; res = null
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Limpiar") }
                    }
                }
            }

            // Resultado
            res?.let { d ->
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("resultCard")
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Resultado", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${fmt.format(d)} m",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { share(d) }) { Text("Compartir") }
                            AssistChip(onClick = {}, label = { Text("v·t") })
                            AssistChip(onClick = {}, label = { Text("m/s · s = m") })
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // BottomSheet de ayuda (mismo patrón visual)
    if (showHelp) {
        ModalBottomSheet(onDismissRequest = { showHelp = false }) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ayuda — Distancia = v × t", style = MaterialTheme.typography.titleMedium)
                Divider()
                Text("• Fórmula: d = v × t")
                Text("• Unidades: velocidad en m/s, tiempo en s, distancia en m.")
                Text("• Ejemplo: v = 3 m/s, t = 5 s → d = 15 m.")
                Text("• Reglas: no se aceptan valores negativos y ambos campos son obligatorios.")
                OutlinedButton(onClick = { showHelp = false }) { Text("Cerrar") }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
