package com.example.androidexample.util

import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Ejecuta una llamada de red y devuelve Result (sin tragarse la cancelación de corrutinas). */
suspend fun <T> llamarApi(bloque: suspend () -> T): Result<T> =
    try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

/** Mensaje legible para mostrar en pantalla. */
fun Throwable.mensajeRed(): String = when (this) {
    is HttpException -> when (code()) {
        404 -> "No se encontró el registro en el servidor"
        409 -> "La operación entra en conflicto con datos existentes"
        in 400..499 -> "El servidor rechazó los datos (${code()})"
        else -> "Error del servidor (${code()})"
    }
    is IOException -> "Sin conexión con el servidor. Revisa que esté encendido y la red"
    else -> "Ocurrió un error inesperado"
}
