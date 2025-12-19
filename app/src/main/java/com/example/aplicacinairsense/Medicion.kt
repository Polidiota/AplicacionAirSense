package com.example.aplicacinsense

import com.google.firebase.firestore.DocumentId

data class Medicion(
    @DocumentId val id: String = "",
    val fecha: String = "",
    val np: Double = 0.0, // Nivel de Polvo
    val ng: Double = 0.0, // Nivel de Gases
    val calidad: String = "" // Calidad del Aire (Regular, Bueno, Malo)
)