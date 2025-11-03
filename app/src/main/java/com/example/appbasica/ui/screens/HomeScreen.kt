@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.appbasica.ui

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.appbasica.Routes

data class ExerciseItem(val id: String, val title: String, val subtitle: String, val emoji: String)

@Composable
fun HomeScreen(nav: NavHostController) {
    val items = listOf(
        ExerciseItem(Routes.DISTANCIA, "Distancia = v·t", "Calcula la distancia recorrida", "🚀"),
        ExerciseItem(Routes.HM, "Porcentaje H/M", "Distribución entre hombres y mujeres", "👩‍🦰👨‍🦱"),
        ExerciseItem(Routes.ARROZ, "Arroz y Gambas", "Costos según comensales", "🍤"),
        ExerciseItem(Routes.SALARIO, "Nuevo Salario", "Aumento por nivel académico", "💼"),
        ExerciseItem(Routes.ADMISION, "Admisión", "Evalúa promedio mínimo por carrera", "🎓"),
        ExerciseItem(Routes.BILLETE, "Precio del Billete", "Costo según distancia y descuento", "✈️"),
        ExerciseItem(Routes.ANIOS, "Años Especiales", "Filtra años con condición especial", "📅"),
        ExerciseItem(Routes.MAYOR_MENOR, "Mayor / Menor / Media", "Analiza una lista de números", "📊"),
        ExerciseItem(Routes.MEDIA, "Media de Notas", "Promedio y aprobación", "📚"),
        ExerciseItem(Routes.ELECCIONES, "Elecciones (1ª vuelta)", "Totales y porcentaje de votos", "🗳️"),
        ExerciseItem(Routes.SEGUNDA, "Elecciones (2ª vuelta)", "Muestra los dos más votados", "🏁"),
        ExerciseItem(Routes.MAYOR_N, "Mayor de N números", "Encuentra el máximo de una lista", "🔢")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Icono app",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Ejercicios App",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { pad ->
        // Contenedor desplazable
        LazyColumn(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "👋 Bienvenido a EjerciciosApp",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Explora los 12 ejercicios interactivos 👇",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }

            // Tarjetas
            items(items) { ex ->
                ElevatedCard(
                    onClick = { nav.navigate(ex.id) },
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(ex.emoji, fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                            Column {
                                Text(ex.title, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                                Text(
                                    ex.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Abrir ejercicio",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Footer
            item {
                Spacer(Modifier.height(40.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Hecho con 💙 y Jetpack Compose",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
