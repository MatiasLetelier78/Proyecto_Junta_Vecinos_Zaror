package com.example.androidexample.data.Model

/** Modelo de reserva. Viaja en JSON hacia/desde reservas-service. */
data class Reserva(
    val id: Int = 0,
    val usuarioId: Int,
    val fecha: String,
    val horaInicio: String,
    val cantidadPersonas: Int,
    val motivo: String,
    val usaCocina: Boolean,
    val requireRecordatorio: Boolean,
    val estado: String = "PENDIENTE"
)
