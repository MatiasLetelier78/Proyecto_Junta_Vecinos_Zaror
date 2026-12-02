package com.example.androidexample.data.Remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()
    }

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val reservas: ReservaApi by lazy { retrofit(ApiConfig.RESERVAS_URL).create(ReservaApi::class.java) }
    val finanzas: MovimientoApi by lazy { retrofit(ApiConfig.FINANZAS_URL).create(MovimientoApi::class.java) }
    val usuarios: UsuarioApi by lazy { retrofit(ApiConfig.USUARIOS_URL).create(UsuarioApi::class.java) }
    val indicadores: IndicadoresApi by lazy { retrofit(ApiConfig.INDICADORES_URL).create(IndicadoresApi::class.java) }
}
