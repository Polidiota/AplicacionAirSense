package com.example.aplicacinairsense.vistas

import android.content.Context
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aplicacinairsense.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@Composable
fun RegisterScreen(navController: NavHostController, auth: FirebaseAuth) {

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    HeaderBar()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .padding(top = 120.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Registro",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        LoginInput(value = name, onValueChange = { name = it }, label = "Nombre Completo", icon = Icons.Default.Person)
        Spacer(modifier = Modifier.height(16.dp))

        LoginInput(value = email, onValueChange = { email = it }, label = "Email", icon = Icons.Default.Email)
        Spacer(modifier = Modifier.height(16.dp))

        LoginInput(value = password, onValueChange = { password = it }, label = "Contraseña", icon = Icons.Default.Lock, isPassword = true)
        Spacer(modifier = Modifier.height(16.dp))

        LoginInput(value = confirmPassword, onValueChange = { confirmPassword = it }, label = "Confirme Contraseña", icon = Icons.Default.Lock, isPassword = true)
        Spacer(modifier = Modifier.height(32.dp))

        GradientButton(
            text = "Registrarse",
            onClick = {
                validarYRegistrar(name, email, password, confirmPassword, auth, context) {
                    navController.popBackStack()
                    navController.navigate("login")
                }
            }
        )
    }
}

@Composable
fun HeaderBar() {
    Row(
        modifier = Modifier.fillMaxWidth().height(120.dp).background(brush = Brush.verticalGradient(colors = listOf(Color(0xFF007BFF), Color(0xFF00C6FF)))),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "Air Sense", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 24.dp))
        Box(modifier = Modifier.padding(end = 24.dp).size(100.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Image(painter = painterResource(id = R.drawable.logo), contentDescription = "Logo", modifier = Modifier.size(100.dp))
        }
    }
}

private fun validarYRegistrar(name: String, email: String, password: String, confirmPassword: String, auth: FirebaseAuth, context: Context, onSuccess: () -> Unit) {
    if (name.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
        Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
        return
    }
    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        Toast.makeText(context, "Correo inválido", Toast.LENGTH_SHORT).show()
        return
    }
    if (password.length < 6) {
        Toast.makeText(context, "Mínimo 6 caracteres", Toast.LENGTH_SHORT).show()
        return
    }
    if (password != confirmPassword) {
        Toast.makeText(context, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
        return
    }

    auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
        if (task.isSuccessful) {
            val uid = auth.currentUser?.uid
            if (uid != null) {
                val dbRef = FirebaseDatabase.getInstance().getReference("usuarios").child(uid)
                val userMap = hashMapOf("nombre" to name, "email" to email, "rol" to "usuario")

                dbRef.setValue(userMap).addOnCompleteListener { dbTask ->
                    if (dbTask.isSuccessful) {
                        Toast.makeText(context, "Registro exitoso", Toast.LENGTH_SHORT).show()
                        onSuccess()
                    }
                }
            }
        } else {
            Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
        }
    }
}