package com.example.androidexample.viewmodel

import com.example.androidexample.data.Model.Usuarios
import com.example.androidexample.data.Repository.UsuariosRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class AuthViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<UsuariosRepository>()
    private val vm = AuthViewModel(repo)

    private val usuario = Usuarios(id = 4, nombre = "Ana Pérez", email = "ana@correo.cl", rol = "VECINO")

    private fun http(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody(null)))

    private fun llenarRegistro(clave: String = "clave1234", confirmar: String = clave) {
        vm.onNombre("Ana Pérez")
        vm.onEmailReg("ana@correo.cl")
        vm.onClaveReg(clave)
        vm.onConfirmar(confirmar)
    }

    // ---------- REGISTRO ----------
    @Test fun registro_con_campos_vacios_marca_errores_y_no_llama_al_servidor() {
        vm.registrar()
        val s = vm.registro.value
        assertNotNull(s.errorNombre)
        assertNotNull(s.errorEmail)
        assertNotNull(s.errorClave)
        assertNotNull(s.errorConfirmar)
        coVerify(exactly = 0) { repo.registrar(any(), any(), any()) }
    }

    @Test fun claves_distintas_dan_error_de_confirmacion() {
        llenarRegistro(clave = "clave1234", confirmar = "otraClave99")
        assertEquals("Las contraseñas no coinciden", vm.registro.value.errorConfirmar)
    }

    @Test fun cambiar_la_clave_revalida_la_confirmacion() {
        vm.onConfirmar("clave1234")
        vm.onClaveReg("clave1234")
        assertNull(vm.registro.value.errorConfirmar)
    }

    @Test fun email_invalido_da_error() {
        vm.onEmailReg("no-es-un-correo")
        assertNotNull(vm.registro.value.errorEmail)
    }

    @Test fun registro_valido_envia_los_datos_al_servidor() {
        coEvery { repo.registrar(any(), any(), any()) } returns usuario
        llenarRegistro()

        vm.registrar()

        coVerify(exactly = 1) { repo.registrar("Ana Pérez", "ana@correo.cl", "clave1234") }
        assertTrue(vm.registro.value.registroExitoso)
        assertFalse(vm.registro.value.cargando)
    }

    @Test fun registro_con_correo_repetido_muestra_error() {
        coEvery { repo.registrar(any(), any(), any()) } throws http(409)
        llenarRegistro()

        vm.registrar()

        assertEquals("Ese correo ya está registrado", vm.registro.value.errorGeneral)
        assertFalse(vm.registro.value.registroExitoso)
    }

    @Test fun registro_sin_conexion_muestra_mensaje_de_red() {
        coEvery { repo.registrar(any(), any(), any()) } throws IOException("sin red")
        llenarRegistro()

        vm.registrar()

        assertTrue(vm.registro.value.errorGeneral!!.startsWith("Sin conexión"))
        assertFalse(vm.registro.value.cargando)
    }

    @Test fun limpiarRegistro_reinicia_el_estado() {
        llenarRegistro()
        vm.limpiarRegistro()
        assertEquals("", vm.registro.value.nombre)
    }

    // ---------- LOGIN ----------
    @Test fun login_sin_datos_marca_errores() {
        vm.iniciarSesion()
        assertNotNull(vm.login.value.errorEmail)
        assertNotNull(vm.login.value.errorClave)
        coVerify(exactly = 0) { repo.iniciarSesion(any(), any()) }
    }

    @Test fun login_correcto_entrega_el_usuario() {
        coEvery { repo.iniciarSesion("ana@correo.cl", "clave1234") } returns usuario
        vm.onEmailLogin("Ana@Correo.cl")      // se normaliza a minúsculas
        vm.onClaveLogin("clave1234")

        vm.iniciarSesion()

        assertEquals(usuario, vm.login.value.usuario)
        assertNull(vm.login.value.errorGeneral)
    }

    @Test fun login_con_credenciales_incorrectas_muestra_error() {
        coEvery { repo.iniciarSesion(any(), any()) } throws http(401)
        vm.onEmailLogin("ana@correo.cl")
        vm.onClaveLogin("claveMala99")

        vm.iniciarSesion()

        assertNull(vm.login.value.usuario)
        assertEquals("Correo o clave incorrectos", vm.login.value.errorGeneral)
    }

    @Test fun login_sin_conexion_muestra_mensaje_de_red() {
        coEvery { repo.iniciarSesion(any(), any()) } throws IOException("sin red")
        vm.onEmailLogin("ana@correo.cl")
        vm.onClaveLogin("clave1234")

        vm.iniciarSesion()

        assertNull(vm.login.value.usuario)
        assertTrue(vm.login.value.errorGeneral!!.startsWith("Sin conexión"))
    }

    @Test fun limpiarLogin_reinicia_el_estado() {
        vm.onEmailLogin("ana@correo.cl")
        vm.limpiarLogin()
        assertEquals("", vm.login.value.email)
    }
}
