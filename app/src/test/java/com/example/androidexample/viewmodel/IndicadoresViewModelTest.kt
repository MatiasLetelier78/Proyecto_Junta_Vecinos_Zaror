package com.example.androidexample.viewmodel

import com.example.androidexample.data.Remote.Indicador
import com.example.androidexample.data.Remote.IndicadoresResponse
import com.example.androidexample.data.Repository.IndicadoresRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class IndicadoresViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<IndicadoresRepository>()

    @Test fun carga_dolar_uf_y_euro_desde_la_api_externa() {
        coEvery { repo.obtener() } returns IndicadoresResponse(
            uf = Indicador(codigo = "uf", valor = 39000.5),
            dolar = Indicador(codigo = "dolar", valor = 950.25),
            euro = Indicador(codigo = "euro", valor = 1020.0)
        )

        val vm = IndicadoresViewModel(repo)

        val e = vm.estado.value
        assertEquals(950.25, e.dolar!!, 0.001)
        assertEquals(39000.5, e.uf!!, 0.001)
        assertEquals(1020.0, e.euro!!, 0.001)
        assertFalse(e.cargando)
        assertNull(e.error)
    }

    @Test fun si_la_api_falla_deja_un_mensaje_de_error() {
        coEvery { repo.obtener() } throws IOException("sin internet")

        val vm = IndicadoresViewModel(repo)

        assertNotNull(vm.estado.value.error)
        assertNull(vm.estado.value.dolar)
        assertFalse(vm.estado.value.cargando)
    }

    @Test fun cargar_vuelve_a_consultar_la_api() {
        coEvery { repo.obtener() } returns IndicadoresResponse()
        val vm = IndicadoresViewModel(repo)
        vm.cargar()
        coVerify(exactly = 2) { repo.obtener() }   // init + cargar()
    }
}
