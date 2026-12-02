package com.example.androidexample.data

import com.example.androidexample.data.Model.Usuarios
import com.example.androidexample.data.Remote.LoginRequest
import com.example.androidexample.data.Remote.RegistroRequest
import com.example.androidexample.data.Remote.UsuarioApi
import com.example.androidexample.data.Repository.UsuariosRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class UsuariosRepositoryTest {

    private val api = mockk<UsuarioApi>()
    private val repo = UsuariosRepository(api)
    private val u = Usuarios(id = 4, nombre = "Ana", email = "ana@correo.cl", rol = "VECINO")

    @Test fun registrar_envia_nombre_correo_y_clave() = runTest {
        coEvery { api.registrar(RegistroRequest("Ana", "ana@correo.cl", "clave1234")) } returns u

        val resultado = repo.registrar("Ana", "ana@correo.cl", "clave1234")

        assertEquals(u, resultado)
        coVerify(exactly = 1) { api.registrar(RegistroRequest("Ana", "ana@correo.cl", "clave1234")) }
    }

    @Test fun iniciarSesion_envia_correo_y_clave() = runTest {
        coEvery { api.login(LoginRequest("ana@correo.cl", "clave1234")) } returns u

        assertEquals(u, repo.iniciarSesion("ana@correo.cl", "clave1234"))
    }
}
