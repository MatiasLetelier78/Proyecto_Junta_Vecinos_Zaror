package com.example.androidexample.data.Repository

import com.example.androidexample.data.Model.Usuarios
import com.example.androidexample.data.Remote.LoginRequest
import com.example.androidexample.data.Remote.RegistroRequest
import com.example.androidexample.data.Remote.UsuarioApi

class UsuariosRepository(private val api: UsuarioApi) {

    suspend fun registrar(nombre: String, email: String, clave: String): Usuarios =
        api.registrar(RegistroRequest(nombre, email, clave))

    suspend fun iniciarSesion(email: String, clave: String): Usuarios =
        api.login(LoginRequest(email, clave))
}
