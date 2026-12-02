package com.example.androidexample.data.Repository

import com.example.androidexample.data.Remote.IndicadoresApi
import com.example.androidexample.data.Remote.IndicadoresResponse

/** Consume la API externa de indicadores económicos (no toca los datos propios). */
class IndicadoresRepository(private val api: IndicadoresApi) {
    suspend fun obtener(): IndicadoresResponse = api.obtener()
}
