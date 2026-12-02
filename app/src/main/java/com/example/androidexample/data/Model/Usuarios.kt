package com.example.androidexample.data.Model

/** Usuario devuelto por usuarios-service. La clave nunca viaja de vuelta a la app. */
data class Usuarios(
    val id: Int = 0,
    val nombre: String,
    val email: String,
    val rol: String
)
