package com.madlab.deifa_vault.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.madlab.deifa_vault.presentation.screens.*
import java.net.URLDecoder
import com.madlab.deifa_vault.presentation.navigation.screens.MediaViewerScreen

@Composable
fun DeifaNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route // 🌟 START AT SPLASH SCREEN NOW
    ) {
        // 🌟 ADDED SPLASH SCREEN ROUTE
        composable(route = Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        // Clear Splash from history so back button closes app
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.PinSetup.route) { }

        composable(route = Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToForgot = { navController.navigate(Screen.SecurityCheck.route) }
            )
        }

        composable(route = Screen.SecurityCheck.route) {
            SecurityCheckScreen(onBackClick = { navController.popBackStack() })
        }

        composable(route = Screen.Home.route) {
            HomeScreen(
                onNavigateToChangePassword = { navController.navigate(Screen.ChangePassword.route) },
                onNavigateToUpdateAnswers = { navController.navigate(Screen.UpdateAnswers.route) },
                onNavigateToMediaViewer = { encodedPath ->
                    navController.navigate("${Screen.MediaViewer.route}/$encodedPath")
                },
                onLockVault = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.ChangePassword.route) {
            ChangePasswordScreen(onBackClick = { navController.popBackStack() })
        }

        composable(route = Screen.UpdateAnswers.route) {
            UpdateAnswersScreen(onBackClick = { navController.popBackStack() })
        }

        composable(
            route = "${Screen.MediaViewer.route}/{encodedPath}",
            arguments = listOf(navArgument("encodedPath") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedPath = backStackEntry.arguments?.getString("encodedPath") ?: ""
            val decodedPath = URLDecoder.decode(encodedPath, "UTF-8")

            MediaViewerScreen(
                filePath = decodedPath,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = Screen.Settings.route) { }
    }
}