package com.example.androidexample.data.Remote

import com.example.androidexample.data.Model.Movimiento
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Cliente del microservicio finanzas-service (puerto 8082). */
interface MovimientoApi {

    @GET("api/movimientos")
    suspend fun listar(): List<Movimiento>

    @POST("api/movimientos")
    suspend fun crear(@Body movimiento: Movimiento): Movimiento

    @PUT("api/movimientos/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body movimiento: Movimiento): Movimiento

    @DELETE("api/movimientos/{id}")
    suspend fun eliminar(@Path("id") id: Int): Response<Unit>
}
