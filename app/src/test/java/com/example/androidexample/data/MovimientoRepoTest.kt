package com.example.androidexample.data

import com.example.androidexample.data.Model.Movimiento
import com.example.androidexample.data.Remote.MovimientoApi
import com.example.androidexample.data.Repository.MovimientoRepo
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class MovimientoRepoTest {

    private val api = mockk<MovimientoApi>()
    private val repo = MovimientoRepo(api)

    private val m = Movimiento(id = 3, tipo = "GASTO", descripcion = "Luz", monto = 8000, fecha = "10/10/2026")

    @Test fun listar_devuelve_los_movimientos() = runTest {
        coEvery { api.listar() } returns listOf(m)
        assertEquals(listOf(m), repo.listar())
    }

    @Test fun registrar_envia_el_movimiento() = runTest {
        coEvery { api.crear(m) } returns m
        assertEquals(m, repo.registrar(m))
    }

    @Test fun actualizar_usa_el_id_del_movimiento() = runTest {
        coEvery { api.actualizar(3, m) } returns m
        assertEquals(m, repo.actualizar(m))
        coVerify { api.actualizar(3, m) }
    }

    @Test fun eliminar_ok() = runTest {
        coEvery { api.eliminar(3) } returns Response.success(Unit)
        repo.eliminar(3)
        coVerify(exactly = 1) { api.eliminar(3) }
    }

    @Test fun eliminar_con_error_lanza_HttpException() = runTest {
        coEvery { api.eliminar(3) } returns Response.error(500, "".toResponseBody(null))
        try {
            repo.eliminar(3)
            fail("Debía lanzar HttpException")
        } catch (e: HttpException) {
            assertEquals(500, e.code())
        }
    }
}
