package com.example.aplicacinairsense.vistas

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.aplicacinairsense.BottomNavItem
import com.google.firebase.auth.FirebaseAuth

@Composable
fun MainAppNav() {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    Scaffold(
        bottomBar = {
            AirSenseBottomBar(navController = navController)
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = BottomNavItem.HOME.route,
            modifier = Modifier.padding(padding)
        ) {

            composable(BottomNavItem.HOME.route) {
                HomeScreen(navController = navController, auth = auth)
            }

            composable(BottomNavItem.HISTORY.route) {
                Historial(navController = navController, auth = auth)
            }

            composable("escaner") { Escaner(navController = navController) }
            composable("resultado") { Resultado(navController = navController) }
        }
    }
}

//BOTTOM BAR
@Composable
fun AirSenseBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        BottomNavItem.entries.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(item.icon, contentDescription = item.label)
                },
                label = {
                    Text(item.label)
                }
            )
        }
    }
}