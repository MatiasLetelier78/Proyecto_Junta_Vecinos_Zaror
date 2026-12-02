package com.example.androidexample.data.Remote

import com.example.androidexample.data.Model.Reserva
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Respuesta de GET api/reservas/ocupada */
data class OcupadaResponse(val ocupada: Boolean)

/** Cliente del microservicio reservas-service (puerto 8081). */
interface ReservaApi {

    @GET("api/reservas")
    suspend fun listar(): List<Reserva>

    @GET("api/reservas")
    suspend fun listarPorUsuario(@Query("usuarioId") usuarioId: Int): List<Reserva>

    @GET("api/reservas/ocupada")
    suspend fun ocupada(@Query("fecha") fecha: String): OcupadaResponse

    @POST("api/reservas")
    suspend fun crear(@Body reserva: Reserva): Reserva

    @PUT("api/reservas/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body reserva: Reserva): Reserva

    @PATCH("api/reservas/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Int, @Query("valor") valor: String): Reserva

    @DELETE("api/reservas/{id}")
    suspend fun eliminar(@Path("id") id: Int): Response<Unit>
}
