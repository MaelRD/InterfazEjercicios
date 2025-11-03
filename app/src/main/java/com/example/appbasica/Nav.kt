package com.example.appbasica

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appbasica.ui.*
import com.example.appbasica.ui.screens.*

object Routes {
    const val HOME = "home"
    const val DISTANCIA = "distancia"
    const val HM = "hm"
    const val ARROZ = "arroz"
    const val SALARIO = "salario"
    const val ADMISION = "admision"
    const val BILLETE = "billete"
    const val ANIOS = "anios"
    const val MAYOR_MENOR = "mayor_menor"
    const val MEDIA = "media"
    const val ELECCIONES = "elecciones"
    const val SEGUNDA = "segunda"
    const val MAYOR_N = "mayor_n"
}

@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.HOME) {

        // 🏠 Pantalla principal
        composable(Routes.HOME) { HomeScreen(nav) }

        // 📏 Ejercicios
        composable(Routes.DISTANCIA) { DistanciaScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.HM) { HmScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.ARROZ) { ArrozScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.SALARIO) { SalarioScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.ADMISION) { AdmisionScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.BILLETE) { BilleteScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.ANIOS) { AniosScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.MAYOR_MENOR) { MayorMenorScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.MEDIA) { MediaNotasScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.ELECCIONES) { EleccionesScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.SEGUNDA) { SegundaVueltaScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.MAYOR_N) { MayorNScreen(onBack = { nav.popBackStack() }) }
    }
}
