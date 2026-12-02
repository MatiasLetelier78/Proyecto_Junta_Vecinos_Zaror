package com.example.androidexample.data.Remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

data class Indicador(
    val codigo: String? = null,
    val nombre: String? = null,
    @SerializedName("unidad_medida") val unidadMedida: String? = null,
    val fecha: String? = null,
    val valor: Double = 0.0
)

data class IndicadoresResponse(
    val fecha: String? = null,
    val uf: Indicador? = null,
    val dolar: Indicador? = null,
    val euro: Indicador? = null
)

/** API externa pública: https://mindicador.cl/api (indicadores económicos de Chile). */
interface IndicadoresApi {
    @GET("api")
    suspend fun obtener(): IndicadoresResponse
}
