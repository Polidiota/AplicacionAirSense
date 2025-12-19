package com.example.aplicacinairsense.vistas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aplicacinairsense.BottomNavItem
import com.example.aplicacinairsense.R
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

data class DatosFirebase(
    val np_aprobado: Int = 0,
    val ng_aprobado: Int = 0,
    val np_val: Double = 0.0,
    val ng_val: Double = 0.0,
    val sev_global: Int = 2,
    val calidad_mostrada: Any? = "N/A"
)

@Composable
fun getIconResource(isApproved: Int) =
    painterResource(id = if (isApproved == 1) R.drawable.aprobado else R.drawable.precaucion)

@Composable
fun Resultado(navController: NavController) {

    var datosActuales by remember { mutableStateOf(DatosFirebase()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val database = FirebaseDatabase.getInstance().getReference("mediciones")

        database.limitToLast(1).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    for (child in snapshot.children) {
                        val np = child.child("np_aprobado").getValue(Int::class.java) ?: 0
                        val ng = child.child("ng_aprobado").getValue(Int::class.java) ?: 0
                        val sev = child.child("sev_global").getValue(Int::class.java) ?: 2
                        val calidad = child.child("calidad_mostrada").value

                        val npVal = child.child("np_val").getValue(Double::class.java) ?: 0.0
                        val ngVal = child.child("ng_val").getValue(Double::class.java) ?: 0.0

                        datosActuales = DatosFirebase(
                            np_aprobado = np,
                            ng_aprobado = ng,
                            np_val = npVal,
                            ng_val = ngVal,
                            sev_global = sev,
                            calidad_mostrada = calidad
                        )
                    }
                }
                isLoading = false
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
            }
        })
    }

    val (calidadEtiqueta, calidadColor) = when (datosActuales.sev_global) {
        0 -> "Bueno" to Color(0xFF00FF00)   // Verde
        1 -> "Regular" to Color(0xFFFFEB3B) // Amarillo
        else -> "Malo" to Color(0xFFFF0000) // Rojo
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF74B9FF),
                            Color(0xFFB3E5FC)
                        )
                    )
                )
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Air Sense - Tiempo Real",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Niveles de\nPolvo (NP)",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            painter = getIconResource(datosActuales.np_aprobado),
                            contentDescription = "Icono polvo",
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (datosActuales.np_aprobado == 1) "Aprobado" else "Alto",
                            color = if (datosActuales.np_aprobado == 1) Color(0xFFE0E0E0) else Color(0xFFFFCCCC),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = String.format("%.1f", datosActuales.np_val),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Niveles de\nGases (NG)",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            painter = getIconResource(datosActuales.ng_aprobado),
                            contentDescription = "Icono gases",
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (datosActuales.ng_aprobado == 1) "Aprobado" else "Alto",
                            color = if (datosActuales.ng_aprobado == 1) Color(0xFFE0E0E0) else Color(0xFFFFCCCC),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = String.format("%.1f", datosActuales.ng_val),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Calidad del Aire Actual",
                        fontSize = 22.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val iconoGlobal = if (datosActuales.sev_global == 0) R.drawable.aprobado else R.drawable.precaucion

                    Image(
                        painter = painterResource(id = iconoGlobal),
                        contentDescription = "Ícono calidad aire",
                        modifier = Modifier.size(80.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${datosActuales.calidad_mostrada}",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = calidadColor
                    )

                    Text(
                        text = calidadEtiqueta,
                        fontSize = 26.sp,
                        color = calidadColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        navController.navigate(BottomNavItem.HOME.route) {
                            popUpTo("resultado") { inclusive = true }
                        }
                    },
                    contentPadding = PaddingValues(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(55.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF007BFF), Color(0xFF4FC3F7))
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Volver al Menú",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}