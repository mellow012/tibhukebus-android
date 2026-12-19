package com.tibhukebus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tibhukebus.app.foundation.TibhukebusTheme
import com.tibhukebus.app.foundation.auth.ForgotPasswordScreen
import com.tibhukebus.app.foundation.auth.LoginScreen
import com.tibhukebus.app.foundation.auth.RegisterScreen
import com.tibhukebus.app.foundation.auth.SessionState
import com.tibhukebus.app.foundation.auth.SupabaseAuthRepository
import com.tibhukebus.app.foundation.home.HomeScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var authRepository: SupabaseAuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TibhukebusTheme {
                AppNavigation(authRepository)
            }
        }
    }
}

@Composable
fun AppNavigation(authRepository: SupabaseAuthRepository) {
    val navController = rememberNavController()
    val sessionState by authRepository.sessionState.collectAsState(SessionState.Loading)

    if (sessionState == SessionState.Loading) {
        TibhukeSplashScreen()
        return
    }

    val start = if (sessionState is SessionState.Authenticated) "home" else "login"

    NavHost(navController = navController, startDestination = start) {
        composable("login") {
            LoginScreen(
                onRegister = { navController.navigate("register") },
                onForgot = { navController.navigate("forgot") },
                onLoggedIn = {
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            )
        }
        composable("register") {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegistered = {
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            )
        }
        composable("forgot") { ForgotPasswordScreen(onBack = { navController.popBackStack() }) }
        composable("home") {
            HomeScreen(onLoggedOut = {
                navController.navigate("login") { popUpTo("home") { inclusive = true } }
            })
        }
    }
}

@Composable
fun TibhukeSplashScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.tibhukebus_logo_transparent),
                contentDescription = null,
                modifier = Modifier.width(200.dp)
            )
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    }
}
