package com.example.appbasica.ui.componets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Barra apilada H/M — representa visualmente el porcentaje
 * de hombres y mujeres con un degradado horizontal.
 */
@Composable
fun StackedBar(hPercent: Double, mPercent: Double) {
    Canvas(Modifier.fillMaxWidth().height(22.dp)) {
        val w = size.width
        val h = size.height
        val hp = (hPercent.coerceIn(0.0, 100.0) / 100.0).toFloat()
        val mp = (mPercent.coerceIn(0.0, 100.0) / 100.0).toFloat()

        // Degradado azul para hombres
        val brushH = Brush.horizontalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0288D1)))
        // Degradado rosa para mujeres
        val brushM = Brush.horizontalGradient(listOf(Color(0xFFF48FB1), Color(0xFFC2185B)))

        // Rectángulo para hombres (izquierda)
        drawRect(brush = brushH, size = Size(w * hp, h))
        // Rectángulo para mujeres (derecha)
        drawRect(brush = brushM, topLeft = Offset(w * hp, 0f), size = Size(w * mp, h))
    }
}
