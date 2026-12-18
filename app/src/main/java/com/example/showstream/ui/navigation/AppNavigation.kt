package com.example.showstream.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.showstream.ui.login.LoginScreen
import com.example.showstream.ui.series.SeriesScreen
import com.example.showstream.ui.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SERIES = "series"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = { loggedIn ->
                    val destination = if (loggedIn) Routes.SERIES else Routes.LOGIN
                    navController.navigate(destination) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.SERIES) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SERIES) {
            SeriesScreen(
                onShowClick = { /* El detalle lo añadimos en la Tarea 3 */},
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SERIES) { inclusive = true }
                    }
                }
            )
        }
    }
}
