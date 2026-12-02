package com.example.androidexample.data.Model

/** Modelo de movimiento financiero. Viaja en JSON hacia/desde finanzas-service. */
data class Movimiento(
    val id: Int = 0,
    val tipo: String,
    val descripcion: String,
    val monto: Int,
    val fecha: String,
    val comprobante: String? = null
)
