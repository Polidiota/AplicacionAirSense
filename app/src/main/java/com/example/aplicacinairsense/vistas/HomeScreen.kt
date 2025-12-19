package com.example.aplicacinairsense.vistas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aplicacinairsense.R
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(navController: NavController, auth: FirebaseAuth) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE0F7FA),
                        Color.White
                    )
                )
            )
    ) {
        HeaderBar()

        // --- SECCIÓN DE ICONOS DE ACCIÓN ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 136.dp, start = 24.dp, end = 24.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Compartir",
                tint = Color(0XFF007BFF),
                modifier = Modifier
                    .size(35.dp)
                    .clickable { }
            )

            Spacer(modifier = Modifier.width(20.dp))

            Icon(
                imageVector = Icons.Default.ExitToApp,
                contentDescription = "Cerrar Sesión",
                tint = Color(0XFF007BFF),
                modifier = Modifier
                    .size(35.dp)
                    .clickable {
                        auth.signOut()

                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
            )
        }

        // --- CONTENIDO CENTRAL ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 180.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Empezar Escaneo\ndel Área",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                lineHeight = 38.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Image(
                painter = painterResource(id = R.drawable.on_button),
                contentDescription = "Botón Para Escanear",
                modifier = Modifier
                    .size(280.dp)
                    .clickable {
                        navController.navigate("escaner")
                    }
            )

            GradientButton(
                text = "Historial",
                onClick = { navController.navigate("historial") }
            )
        }
    }
}
