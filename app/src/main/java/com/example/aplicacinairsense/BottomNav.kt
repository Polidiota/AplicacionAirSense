package com.example.aplicacinairsense

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home_nav", "Inicio", Icons.Filled.Home),
    HISTORY("history_nav", "Historial", Icons.Filled.List)
}