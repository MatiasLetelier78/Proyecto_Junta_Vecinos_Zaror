package com.example.androidexample.data.Remote

/**
 * Direcciones de los servicios.
 *
 * - Emulador de Android Studio: "10.0.2.2" apunta al localhost del PC.
 * - Celular físico: cambia HOST por la IP de tu PC en la red WiFi (ej. "192.168.1.50")
 *   y deja el celular y el PC en la misma red.
 */
object ApiConfig {
    // Para Celular Físico y Emulador en la misma red WiFi de tu PC:
    const val HOST = "192.168.1.126"

    const val RESERVAS_URL = "http://$HOST:8081/"      // reservas-service
    const val FINANZAS_URL = "http://$HOST:8082/"      // finanzas-service
    const val USUARIOS_URL = "http://$HOST:8083/"      // usuarios-service
    const val INDICADORES_URL = "https://mindicador.cl/" // API externa (UF, dólar, euro)
}
