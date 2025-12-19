package com.example.aplicacinairsense.vistas

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.aplicacinairsense.R
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(navController: NavController, auth: FirebaseAuth) {

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Image(painter = painterResource(id = R.drawable.logo), contentDescription = "Logo", modifier = Modifier.size(300.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LoginInput(value = email, onValueChange = { email = it }, label = "Correo Electrónico", icon = Icons.Default.Person)
            Spacer(modifier = Modifier.height(16.dp))
            LoginInput(value = password, onValueChange = { password = it }, label = "Contraseña", icon = Icons.Default.Lock, isPassword = true)
            Spacer(modifier = Modifier.height(32.dp))

            GradientButton(
                text = "Iniciar Sesión",
                onClick = {
                    validarCredencial(email, password, auth, context) {
                        navController.navigate("MainAppNav") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(32.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
            Text(text = "¿No Tienes Cuenta?", color = Color.DarkGray, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Regístrate", color = Color(0xFF007BFF), fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.clickable {
                navController.navigate("RegisterScreen")
            })
        }
    }
}

private fun validarCredencial(email: String, password: String, auth: FirebaseAuth, context: Context, onSuccess: () -> Unit) {
    if (email.isNotEmpty() && password.isNotEmpty()) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // SE QUITA LA VERIFICACIÓN DE EMAIL PARA ACCESO DIRECTO
                    Toast.makeText(context, "Sesión Iniciada", Toast.LENGTH_SHORT).show()
                    onSuccess()
                } else {
                    Toast.makeText(context, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                }
            }
    } else {
        Toast.makeText(context, "Ingresa el correo y la contraseña", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun LoginInput(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector, isPassword: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(0.9f), shape = RoundedCornerShape(25.dp),
        colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedIndicatorColor = Color(0xFF007BFF), cursorColor = Color(0xFF007BFF))
    )
}

@Composable
fun GradientButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick, contentPadding = PaddingValues(), colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(25.dp), modifier = Modifier.fillMaxWidth(0.9f).height(50.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(brush = Brush.verticalGradient(colors = listOf(Color(0xFF007BFF), Color(0xFF00C6FF)))).then(Modifier.wrapContentSize(Alignment.Center))) {
            Text(text = text, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
