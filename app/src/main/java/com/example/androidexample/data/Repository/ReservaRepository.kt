package com.example.androidexample.data.Repository

import com.example.androidexample.data.Model.Reserva
import com.example.androidexample.data.Remote.ReservaApi
import retrofit2.HttpException

class ReservaRepository(private val api: ReservaApi) {

    suspend fun listar(): List<Reserva> = api.listar()
    suspend fun deUsuario(id: Int): List<Reserva> = api.listarPorUsuario(id)
    suspend fun crear(reserva: Reserva): Reserva = api.crear(reserva)
    suspend fun actualizar(reserva: Reserva): Reserva = api.actualizar(reserva.id, reserva)
    suspend fun aprobar(id: Int): Reserva = api.cambiarEstado(id, "APROBADA")
    suspend fun rechazar(id: Int): Reserva = api.cambiarEstado(id, "RECHAZADA")
    suspend fun fechaOcupada(fecha: String): Boolean = api.ocupada(fecha).ocupada

    suspend fun eliminar(id: Int) {
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
