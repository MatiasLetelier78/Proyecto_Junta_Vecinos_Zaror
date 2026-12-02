package com.example.androidexample.data

import com.example.androidexample.data.Remote.Indicador
import com.example.androidexample.data.Remote.IndicadoresApi
import com.example.androidexample.data.Remote.IndicadoresResponse
import com.example.androidexample.data.Repository.IndicadoresRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class IndicadoresRepositoryTest {

    @Test fun obtener_devuelve_la_respuesta_de_la_api_externa() = runTest {
        val api = mockk<IndicadoresApi>()
        val respuesta = IndicadoresResponse(dolar = Indicador(codigo = "dolar", valor = 950.0))
        coEvery { api.obtener() } returns respuesta

        val resultado = IndicadoresRepository(api).obtener()

        assertEquals(950.0, resultado.dolar!!.valor, 0.001)
    }
}
