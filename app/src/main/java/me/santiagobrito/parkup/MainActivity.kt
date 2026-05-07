package me.santiagobrito.parkup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import me.santiagobrito.parkup.Screens.LoginScreen
import me.santiagobrito.parkup.Screens.RegisterScreen
import me.santiagobrito.parkup.ui.theme.ParkUpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ParkUpApp()
        }
    }
}

@Composable
fun ParkUpApp() {
    ParkUpTheme {
        Surface(modifier = Modifier.fillMaxSize()) {

            val navController = rememberNavController()
            val currentUser = Firebase.auth.currentUser

            // Si tienes tu API Key en strings.xml es mejor, si no, déjala aquí
            val mapsApiKey = "TU_API_KEY_AQUI"

            // Verificación inicial de sesión
            val startDestination = if (currentUser != null) "main" else "login"

            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.fillMaxSize()
            ) {

                // Pantalla de Login
                composable("login") {
                    LoginScreen(
                        onClickRegister = { navController.navigate("register") },
                        onSuccessfulLogin = {
                            navController.navigate("main") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }

                // Pantalla de Registro
                composable("register") {
                    RegisterScreen(
                        onClickBack = { navController.popBackStack() },
                        onSuccessfulRegister = {
                            navController.navigate("main") {
                                popUpTo("register") { inclusive = true }
                            }
                        }
                    )
                }

                // Contenedor principal (Home, Perfil, etc.)
                composable("main") {
                    MainScaffold(
                        mapsApiKey = mapsApiKey,
                        onLogout = {
                            Firebase.auth.signOut()
                            navController.navigate("login") {
                                popUpTo("main") { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
} // Conexión a Firebase activa