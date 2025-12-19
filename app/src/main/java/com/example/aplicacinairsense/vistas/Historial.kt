package com.example.aplicacinairsense.vistas

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.IgnoreExtraProperties

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aplicacinairsense.R

@IgnoreExtraProperties
data class RegistroMedicion(
    var id: String? = null,
    var fecha: String? = null,
    var np_val: Double? = 0.0,
    var ng_val: Double? = 0.0,
    var np_aprobado: Int? = 0,
    var ng_aprobado: Int? = 0,
    var calidad_mostrada: Double? = 0.0,
    var sev_global: Int? = 2,
    var calidad_etiqueta: String? = "",
    var usuario_uid: String? = "" // Campo para vincular
)

@Composable
fun Historial(navController: NavController, auth: FirebaseAuth) {

    var listaMediciones by remember { mutableStateOf(emptyList<RegistroMedicion>()) }
    var isLoading by remember { mutableStateOf(true) }
    val currentUserUid = auth.currentUser?.uid

    LaunchedEffect(currentUserUid) {
        if (currentUserUid != null) {
            // SEGURIDAD Y FILTRADO
            val database = FirebaseDatabase.getInstance().getReference("mediciones")
                .orderByChild("usuario_uid")
                .equalTo(currentUserUid)

            database.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val items = mutableListOf<RegistroMedicion>()
                    for (child in snapshot.children) {
                        val reg = RegistroMedicion(
                            id = child.key,
                            fecha = child.child("fecha").getValue(String::class.java),
                            np_val = child.child("np_val").getValue(Double::class.java) ?: 0.0,
                            ng_val = child.child("ng_val").getValue(Double::class.java) ?: 0.0,
                            np_aprobado = child.child("np_aprobado").getValue(Int::class.java) ?: 0,
                            ng_aprobado = child.child("ng_aprobado").getValue(Int::class.java) ?: 0,
                            calidad_mostrada = child.child("calidad_mostrada").getValue(Double::class.java) ?: 0.0,
                            sev_global = child.child("sev_global").getValue(Int::class.java) ?: 2,
                            calidad_etiqueta = child.child("calidad_etiqueta").getValue(String::class.java) ?: "-",
                            usuario_uid = child.child("usuario_uid").getValue(String::class.java)
                        )
                        items.add(reg)
                    }

                    listaMediciones = items.reversed()
                    isLoading = false
                }

                override fun onCancelled(error: DatabaseError) {
                    isLoading = false
                }
            })
        }
    }

    // Funciones diseño y color
    @Composable
    fun getIconResource(isApproved: Int?) =
        painterResource(id = if (isApproved == 1) R.drawable.aprobado else R.drawable.precaucion)

    fun getSeverityColor(sev: Int?): Color {
        return when (sev) {
            0 -> Color(0xFF2E7D32) // Verde
            1 -> Color(0xFFF57F17) // Narnaja
            else -> Color(0xFFC62828) // Rojo
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(Color(0xFF74B9FF), Color(0xFFB3E5FC))))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mi Historial Personal",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 12.dp)
            )


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x4D000000), RoundedCornerShape(8.dp))
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Fecha/Hora", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                Text("NP", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                Text("NG", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                Text("Calidad", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else if (listaMediciones.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No tienes mediciones registradas.", color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    items(listaMediciones) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xF2FFFFFF)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Fecha
                                Column(modifier = Modifier.weight(1.2f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    val partes = item.fecha?.split(" ") ?: listOf("N/A", "")
                                    Text(partes[0], fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    if(partes.size > 1) Text(partes[1], fontSize = 10.sp, color = Color.Gray)
                                }

                                // NP (Polvo)
                                Column(modifier = Modifier.weight(0.8f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Image(painter = getIconResource(item.np_aprobado), contentDescription = null, modifier = Modifier.size(20.dp))
                                    Text("${item.np_val?.toInt()}", fontSize = 12.sp)
                                }

                                // NG (Gas)
                                Column(modifier = Modifier.weight(0.8f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Image(painter = getIconResource(item.ng_aprobado), contentDescription = null, modifier = Modifier.size(20.dp))
                                    Text("${item.ng_val?.toInt()}", fontSize = 12.sp)
                                }

                                // Calidad
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(item.calidad_etiqueta ?: "", fontSize = 10.sp, fontWeight = FontWeight.Black, color = getSeverityColor(item.sev_global))
                                    Text("${item.calidad_mostrada?.toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { navController.popBackStack() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007BFF)),
                modifier = Modifier.fillMaxWidth(0.9f).padding(vertical = 16.dp).height(50.dp),
                shape = CircleShape
            ) {
                Text("Volver al Inicio", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}