package com.example.androidexample.viewmodel

import com.example.androidexample.data.Model.Reserva
import com.example.androidexample.data.Repository.ReservaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReservaViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<ReservaRepository>(relaxed = true)

    private fun reserva(id: Int, usuarioId: Int, estado: String = "PENDIENTE") = Reserva(
        id = id, usuarioId = usuarioId, fecha = "25/12/2030", horaInicio = "18:00",
        cantidadPersonas = 10, motivo = "Cumpleaños", usaCocina = false,
        requireRecordatorio = true, estado = estado
    )

    private fun fechaFutura(): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            .format(Date(System.currentTimeMillis() + 7L * 24 * 3600 * 1000))

    private fun vmConLista(lista: List<Reserva> = emptyList()): ReservaViewModel {
        coEvery { repo.listar() } returns lista
        return ReservaViewModel(repo)
    }

    private fun llenarFormulario(vm: ReservaViewModel, fecha: String = fechaFutura()) {
        vm.onFecha(fecha)
        vm.onHora("18:30")
        vm.onPersonas("20")
        vm.onMotivo("Reunión de vecinos")
    }

    // ---------- READ ----------
    @Test fun al_iniciar_carga_las_reservas_del_servidor() {
        val vm = vmConLista(listOf(reserva(1, 1), reserva(2, 2)))
        assertEquals(2, vm.todas.value.size)
        assertNull(vm.error.value)
    }

    @Test fun si_el_servidor_no_responde_muestra_error() {
        coEvery { repo.listar() } throws IOException("sin red")
        val vm = ReservaViewModel(repo)
        assertTrue(vm.todas.value.isEmpty())
        assertNotNull(vm.error.value)
    }

    @Test fun deUsuario_filtra_solo_sus_reservas() = runTest {
        val vm = vmConLista(listOf(reserva(1, 1), reserva(2, 2), reserva(3, 1)))
        val mias = vm.deUsuario(1).first()
        assertEquals(listOf(1, 3), mias.map { it.id })
    }

    @Test fun cargar_refresca_la_lista() {
        val vm = vmConLista(listOf(reserva(1, 1)))
        coEvery { repo.listar() } returns listOf(reserva(1, 1), reserva(2, 1))
        vm.cargar()
        assertEquals(2, vm.todas.value.size)
    }

    // ---------- Formulario ----------
    @Test fun los_campos_del_formulario_se_actualizan() {
        val vm = vmConLista()
        vm.onFecha("01/01/2000")
        vm.onHora("25:00")
        vm.onPersonas("0")
        vm.onMotivo(" ")
        vm.onUsaCocina(true)
        vm.onRecordatorio(false)
        val f = vm.form.value
        assertNotNull(f.errorFecha)      // fecha pasada
        assertNotNull(f.errorHora)
        assertNotNull(f.errorPersonas)
        assertNotNull(f.errorMotivo)
        assertTrue(f.usaCocina)
        assertFalse(f.recordatorio)
    }

    // ---------- CREATE ----------
    @Test fun crear_con_formulario_vacio_no_llama_al_servidor() {
        val vm = vmConLista()
        vm.crear(1)
        coVerify(exactly = 0) { repo.crear(any()) }
        assertNotNull(vm.form.value.errorFecha)
        assertFalse(vm.form.value.guardada)
    }

    @Test fun crear_valido_envia_la_reserva_y_queda_guardada() {
        val vm = vmConLista()
        llenarFormulario(vm)
        coEvery { repo.fechaOcupada(any()) } returns false
        coEvery { repo.crear(any()) } returns reserva(9, 1)

        vm.crear(1)

        coVerify(exactly = 1) { repo.crear(match { it.usuarioId == 1 && it.cantidadPersonas == 20 }) }
        assertTrue(vm.form.value.guardada)
        assertFalse(vm.form.value.cargando)
    }

    @Test fun crear_en_fecha_ocupada_muestra_error_y_no_crea() {
        val vm = vmConLista()
        llenarFormulario(vm)
        coEvery { repo.fechaOcupada(any()) } returns true

        vm.crear(1)

        coVerify(exactly = 0) { repo.crear(any()) }
        assertEquals("Esa fecha ya tiene una reserva aprobada", vm.form.value.errorGeneral)
        assertFalse(vm.form.value.guardada)
    }

    @Test fun crear_con_error_de_red_muestra_mensaje() {
        val vm = vmConLista()
        llenarFormulario(vm)
        coEvery { repo.fechaOcupada(any()) } throws IOException("sin red")

        vm.crear(1)

        assertNotNull(vm.form.value.errorGeneral)
        assertFalse(vm.form.value.guardada)
        assertFalse(vm.form.value.cargando)
    }

    @Test fun limpiar_reinicia_el_formulario() {
        val vm = vmConLista()
        llenarFormulario(vm)
        vm.limpiar()
        assertEquals("", vm.form.value.fecha)
        assertEquals("", vm.form.value.motivo)
    }

    // ---------- UPDATE ----------
    @Test fun aprobar_con_fecha_libre_aprueba_y_avisa() {
        val vm = vmConLista(listOf(reserva(5, 1)))
        coEvery { repo.fechaOcupada(any()) } returns false
        var resultado: Boolean? = null

        vm.aprobar(reserva(5, 1)) { resultado = it }

        coVerify(exactly = 1) { repo.aprobar(5) }
        assertEquals(true, resultado)
    }

    @Test fun aprobar_con_fecha_ocupada_no_aprueba() {
        val vm = vmConLista(listOf(reserva(5, 1)))
        coEvery { repo.fechaOcupada(any()) } returns true
        var resultado: Boolean? = null

        vm.aprobar(reserva(5, 1)) { resultado = it }

        coVerify(exactly = 0) { repo.aprobar(any()) }
        assertEquals(false, resultado)
    }

    @Test fun aprobar_con_error_de_red_setea_error() {
        val vm = vmConLista(listOf(reserva(5, 1)))
        coEvery { repo.fechaOcupada(any()) } throws IOException("sin red")

        vm.aprobar(reserva(5, 1)) { }

        assertNotNull(vm.error.value)
    }

    @Test fun rechazar_cambia_el_estado_en_el_servidor() {
        val vm = vmConLista(listOf(reserva(7, 1)))
        vm.rechazar(reserva(7, 1))
        coVerify(exactly = 1) { repo.rechazar(7) }
    }

    @Test fun rechazar_con_error_setea_error() {
        val vm = vmConLista(listOf(reserva(7, 1)))
        coEvery { repo.rechazar(any()) } throws IOException("sin red")
        vm.rechazar(reserva(7, 1))
        assertNotNull(vm.error.value)
    }

    // ---------- DELETE ----------
    @Test fun cancelar_elimina_la_reserva_en_el_servidor() {
        val vm = vmConLista(listOf(reserva(3, 1)))
        vm.cancelar(reserva(3, 1))
        coVerify(exactly = 1) { repo.eliminar(3) }
    }

    @Test fun cancelar_con_error_setea_error() {
        val vm = vmConLista(listOf(reserva(3, 1)))
        coEvery { repo.eliminar(any()) } throws IOException("sin red")
        vm.cancelar(reserva(3, 1))
        assertNotNull(vm.error.value)
    }
}
