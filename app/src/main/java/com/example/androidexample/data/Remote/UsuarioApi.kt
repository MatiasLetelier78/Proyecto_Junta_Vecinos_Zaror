package com.example.androidexample.data.Remote

import com.example.androidexample.data.Model.Usuarios
import retrofit2.http.Body
import retrofit2.http.POST

data class RegistroRequest(val nombre: String, val email: String, val clave: String)
data class LoginRequest(val email: String, val clave: String)

/** Cliente del microservicio usuarios-service (puerto 8083). */
interface UsuarioApi {

    // 201 si se crea, 409 si el correo ya existe
    @POST("api/usuarios/registro")
    suspend fun registrar(@Body request: RegistroRequest): Usuarios

    // 200 con el usuario, 401 si correo o clave no calzan
    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Usuarios
}
