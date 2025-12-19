package com.example.aplicacinairsense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aplicacinairsense.ui.theme.AplicaciónAirSenseTheme
import com.example.aplicacinairsense.vistas.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val auth: FirebaseAuth = Firebase.auth

            val currentUser = auth.currentUser
            val startDest = if (currentUser != null) "MainAppNav" else "login"

            AplicaciónAirSenseTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavHost(
                            navController = navController,
                            startDestination = startDest
                        ) {
                            composable(route = "login") {
                                LoginScreen(navController = navController, auth = auth)
                            }

                            composable(route = "RegisterScreen") {
                                RegisterScreen(navController = navController, auth = auth)
                            }

                            composable(route = "MainAppNav") {
                                MainAppNav()
                            }
                        }
                    }
                }
            }
        }
    }
}
