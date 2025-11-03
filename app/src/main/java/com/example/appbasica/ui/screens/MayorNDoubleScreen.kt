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
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun MayorNScreen(
    onBack: () -> Unit,
    vm: MayorNViewModel = viewModel()
) {
    val ui by vm.ui.collectAsState()

    // Formato es-MX (.,)
    val symbols = remember {
        DecimalFormatSymbols(Locale("es","MX")).apply {
            decimalSeparator = '.'
            groupingSeparator = ','
        }
    }
    val fmt = remember { DecimalFormat("#,##0.####", symbols) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("12) Mayor de N números (Double)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar")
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
                    value = ui.nText,
                    onValueChange = vm::onNChange,
                    label = { Text("Cantidad n") },
                    isError = ui.errN != null,
                    supportingText = { ui.errN?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = vm::generarCampos,
                        modifier = Modifier.weight(1f)
                    ) { Text("Generar") }
                    OutlinedButton(
                        onClick = vm::limpiar,
                        modifier = Modifier.weight(1f)
                    ) { Text("Limpiar") }
                }
            }

            if (ui.entradas.isNotEmpty()) {
                items(ui.entradas.size) { i ->
                    OutlinedTextField(
                        value = ui.entradas[i],
                        onValueChange = { vm.onValorChange(i, it) },
                        label = { Text("Número ${i + 1}") },
                        isError = ui.errores.getOrNull(i) != null,
                        supportingText = { ui.errores.getOrNull(i)?.let { e -> Text(e) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Button(
                        onClick = vm::calcular,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Calcular máximo") }
                }
            }

            ui.resultado?.let { r ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Column(Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Resultado", style = MaterialTheme.typography.titleMedium)
                            Text("Máximo: ${fmt.format(r.max)}")
                            Text("Apareció en la posición: ${r.index1Based}")
                        }
                    }
                }
            }
        }
    }
}