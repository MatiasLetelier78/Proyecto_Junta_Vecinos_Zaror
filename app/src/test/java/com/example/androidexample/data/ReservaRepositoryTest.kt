package com.example.androidexample.data

import com.example.androidexample.data.Model.Reserva
import com.example.androidexample.data.Remote.OcupadaResponse
import com.example.androidexample.data.Remote.ReservaApi
import com.example.androidexample.data.Repository.ReservaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ReservaRepositoryTest {

    private val api = mockk<ReservaApi>()
    private val repo = ReservaRepository(api)

    private val r = Reserva(
        id = 5, usuarioId = 1, fecha = "25/12/2030", horaInicio = "18:00",
        cantidadPersonas = 10, motivo = "Cumple", usaCocina = true, requireRecordatorio = false
    )

    @Test fun listar_devuelve_lo_que_responde_el_servidor() = runTest {
        coEvery { api.listar() } returns listOf(r)
        assertEquals(listOf(r), repo.listar())
    }

    @Test fun deUsuario_pide_solo_las_del_vecino() = runTest {
        coEvery { api.listarPorUsuario(1) } returns listOf(r)
        assertEquals(listOf(r), repo.deUsuario(1))
    }

    @Test fun crear_envia_la_reserva() = runTest {
        coEvery { api.crear(r) } returns r
        assertEquals(r, repo.crear(r))
    }

    @Test fun actualizar_usa_el_id_de_la_reserva() = runTest {
        coEvery { api.actualizar(5, r) } returns r
        assertEquals(r, repo.actualizar(r))
        coVerify { api.actualizar(5, r) }
    }

    @Test fun aprobar_y_rechazar_cambian_el_estado() = runTest {
        coEvery { api.cambiarEstado(5, "APROBADA") } returns r.copy(estado = "APROBADA")
        coEvery { api.cambiarEstado(5, "RECHAZADA") } returns r.copy(estado = "RECHAZADA")
        assertEquals("APROBADA", repo.aprobar(5).estado)
        assertEquals("RECHAZADA", repo.rechazar(5).estado)
    }

    @Test fun fechaOcupada_traduce_la_respuesta() = runTest {
        coEvery { api.ocupada("25/12/2030") } returns OcupadaResponse(true)
        coEvery { api.ocupada("26/12/2030") } returns OcupadaResponse(false)
        assertTrue(repo.fechaOcupada("25/12/2030"))
        assertFalse(repo.fechaOcupada("26/12/2030"))
    }

    @Test fun eliminar_ok_no_lanza_error() = runTest {
        coEvery { api.eliminar(5) } returns Response.success(Unit)
        repo.eliminar(5)
        coVerify(exactly = 1) { api.eliminar(5) }
    }

    @Test fun eliminar_con_error_http_lanza_HttpException() = runTest {
        coEvery { api.eliminar(5) } returns Response.error(404, "".toResponseBody(null))
        try {
            repo.eliminar(5)
            fail("Debía lanzar HttpException")
        } catch (e: HttpException) {
            assertEquals(404, e.code())
        }
    }
}
