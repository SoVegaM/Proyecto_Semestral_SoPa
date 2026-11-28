package com.example.app_gruposopa

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.app_gruposopa.navigation.AppNavHost
import com.example.app_gruposopa.navigation.AppScreen
import com.example.app_gruposopa.navigation.NavigationEvent
import com.example.app_gruposopa.notificaciones.Recordatorio
import com.example.app_gruposopa.ui.theme.App_GrupoSoPaTheme
import com.example.app_gruposopa.ui.viewmodels.MainViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Íconos del sistema oscuros: la app siempre tiene fondo claro
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val tamanoTexto by mainViewModel.tamanoTexto.collectAsState()
            val altoContraste by mainViewModel.altoContraste.collectAsState()
            val textoNegrita by mainViewModel.textoNegrita.collectAsState()

            App_GrupoSoPaTheme(
                tamanoTexto = tamanoTexto,
                altoContraste = altoContraste,
                textoNegrita = textoNegrita
            ) {
                val navController = rememberNavController()

                // Escucha los eventos de navegación que emite el ViewModel
                LaunchedEffect(Unit) {
                    mainViewModel.navigationEvents.collectLatest { event ->
                        when (event) {
                            is NavigationEvent.NavigateTo -> {
                                navController.navigate(event.route) {
                                    event.popUpToRoute?.let {
                                        popUpTo(it) {
                                            inclusive = event.inclusive
                                            saveState = event.saveState
                                        }
                                    }
                                    launchSingleTop = event.singleTop
                                    restoreState = event.saveState
                                }
                            }
                            // Solo vuelve si hay una pantalla atrás. Si se toca dos veces Volver
                            // se sacaba también Inicio y la app quedaba en blanco
                            is NavigationEvent.PopBackStack -> {
                                if (navController.previousBackStackEntry != null) navController.popBackStack()
                            }
                            is NavigationEvent.NavigateUp -> navController.navigateUp()
                        }
                    }
                }

                AppNavHost(navController = navController, mainViewModel = mainViewModel)

                // Si se abrió desde el recordatorio, va directo a ese video.
                // Usa navController porque el ViewModel aún no tiene quién escuche sus eventos
                LaunchedEffect(Unit) {
                    intent.getStringExtra(Recordatorio.config.extraVideoId)?.let { videoId ->
                        intent.removeExtra(Recordatorio.config.extraVideoId)
                        navController.navigate(AppScreen.Inicio.route) {
                            popUpTo(AppScreen.Bienvenida.route) { inclusive = true }
                        }
                        navController.navigate(AppScreen.Detalle.crearRuta(videoId))
                    }
                }
            }
        }
    }
}
