package com.example.androidexample.util

import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class ErrorRedTest {

    private fun http(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody(null)))

    @Test fun sin_conexion_da_mensaje_de_red() {
        assertTrue(IOException("timeout").mensajeRed().startsWith("Sin conexión"))
    }

    @Test fun errores_http_dan_mensajes_segun_el_codigo() {
        assertEquals("No se encontró el registro en el servidor", http(404).mensajeRed())
        assertEquals("La operación entra en conflicto con datos existentes", http(409).mensajeRed())
        assertEquals("El servidor rechazó los datos (400)", http(400).mensajeRed())
        assertEquals("Error del servidor (500)", http(500).mensajeRed())
    }

    @Test fun otro_error_da_mensaje_generico() {
        assertEquals("Ocurrió un error inesperado", IllegalStateException("x").mensajeRed())
    }

    @Test fun llamarApi_devuelve_exito() = runTest {
        assertEquals(42, llamarApi { 42 }.getOrNull())
    }

    @Test fun llamarApi_captura_errores() = runTest {
        val r = llamarApi<Int> { throw IOException("sin red") }
        assertTrue(r.isFailure)
        assertTrue(r.exceptionOrNull() is IOException)
    }

    @Test fun llamarApi_no_traga_la_cancelacion() = runTest {
        try {
            llamarApi<Int> { throw CancellationException("cancelado") }
            fail("Debía propagar CancellationException")
        } catch (e: CancellationException) {
            assertEquals("cancelado", e.message)
        }
    }
}
