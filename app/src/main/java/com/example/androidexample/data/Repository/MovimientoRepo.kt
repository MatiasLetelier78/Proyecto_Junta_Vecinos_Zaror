package com.example.androidexample.data.Repository

import com.example.androidexample.data.Model.Movimiento
import com.example.androidexample.data.Remote.MovimientoApi
import retrofit2.HttpException

class MovimientoRepo(private val api: MovimientoApi) {

    suspend fun listar(): List<Movimiento> = api.listar()
    suspend fun registrar(m: Movimiento): Movimiento = api.crear(m)
    suspend fun actualizar(m: Movimiento): Movimiento = api.actualizar(m.id, m)

    suspend fun eliminar(id: Int) {
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
