package com.tibhukebus.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tibhukebus.app.data.auth.SessionState
import com.tibhukebus.app.data.auth.SupabaseAuthRepository
import com.tibhukebus.app.feature.auth.ForgotPasswordScreen
import com.tibhukebus.app.feature.auth.LoginScreen
import com.tibhukebus.app.feature.auth.RegisterScreen

/**
 * Root navigation: the auth screens, and the signed-in shell.
 * The session state is the single source of truth for moving between them, so logging in or out
 * from anywhere (including a refresh token that stops working) lands on the right screen.
 */
@Composable
fun AppNavHost(authRepository: SupabaseAuthRepository) {
    val navController = rememberNavController()
    val sessionState by authRepository.sessionState.collectAsState()
    val startDestination = remember {
        if (sessionState is SessionState.Authenticated) Routes.MAIN else Routes.LOGIN
    }

    LaunchedEffect(sessionState) {
        val current = navController.currentBackStackEntry?.destination?.route ?: return@LaunchedEffect
        when (sessionState) {
            is SessionState.Authenticated -> if (current != Routes.MAIN) {
                navController.navigate(Routes.MAIN) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
            SessionState.Unauthenticated -> if (current == Routes.MAIN) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
            SessionState.Loading -> Unit
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onRegister = { navController.navigate(Routes.REGISTER) },
                onForgot = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onLoggedIn = { /* AppNavHost reacts to the session change */ }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegistered = { /* AppNavHost reacts to the session change */ }
            )
        }
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.MAIN) { MainScaffold() }
    }
}
