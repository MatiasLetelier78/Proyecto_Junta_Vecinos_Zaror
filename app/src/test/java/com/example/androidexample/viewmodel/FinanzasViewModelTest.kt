package com.example.androidexample.viewmodel

import com.example.androidexample.data.Model.Movimiento
import com.example.androidexample.data.Repository.MovimientoRepo
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class FinanzasViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<MovimientoRepo>(relaxed = true)

    private fun mov(id: Int, tipo: String, desc: String, monto: Int) =
        Movimiento(id = id, tipo = tipo, descripcion = desc, monto = monto, fecha = "10/10/2026")

    private val datos = listOf(
        mov(1, "INGRESO", "Arriendo sede", 10000),
        mov(2, "GASTO", "Cuenta de luz", 3000),
        mov(3, "INGRESO", "Cuota vecinos", 5000)
    )

    private fun vmConDatos(lista: List<Movimiento> = datos): FinanzasViewModel {
        coEvery { repo.listar() } returns lista
        return FinanzasViewModel(repo)
    }

    private fun llenar(vm: FinanzasViewModel) {
        vm.onTipo("GASTO")
        vm.onDescripcion("Pintura")
        vm.onMonto("4500")
        vm.onFecha("15/11/2026")
    }

    // ---------- READ ----------
    @Test fun calcula_ingresos_gastos_y_saldo() {
        val vm = vmConDatos()
        assertEquals(15000, vm.ingresos.value)
        assertEquals(3000, vm.gastos.value)
        assertEquals(12000, vm.saldo.value)
    }

    @Test fun sin_movimientos_todo_es_cero() {
        val vm = vmConDatos(emptyList())
        assertEquals(0, vm.saldo.value)
        assertTrue(vm.movimientos.value.isEmpty())
    }

    @Test fun el_buscador_filtra_por_descripcion() {
        val vm = vmConDatos()
        vm.onBusqueda("luz")
        assertEquals(1, vm.movimientos.value.size)
        assertEquals("Cuenta de luz", vm.movimientos.value.first().descripcion)
        vm.onBusqueda("")
        assertEquals(3, vm.movimientos.value.size)
    }

    @Test fun si_el_servidor_falla_muestra_error() {
        coEvery { repo.listar() } throws IOException("sin red")
        val vm = FinanzasViewModel(repo)
        assertNotNull(vm.error.value)
    }

    // ---------- Formulario / CREATE ----------
    @Test fun los_campos_se_validan_al_escribir() {
        val vm = vmConDatos()
        vm.onDescripcion("a")
        vm.onMonto("abc")
        vm.onFecha("32/13/2026")
        vm.onComprobante("content://foto")
        val f = vm.form.value
        assertNotNull(f.errorDescripcion)
        assertNotNull(f.errorMonto)
        assertNotNull(f.errorFecha)
        assertEquals("content://foto", f.comprobanteUri)
    }

    @Test fun guardar_con_datos_invalidos_no_llama_al_servidor() {
        val vm = vmConDatos()
        vm.guardar()
        coVerify(exactly = 0) { repo.registrar(any()) }
        assertFalse(vm.form.value.guardado)
    }

    @Test fun guardar_valido_registra_el_movimiento() {
        val vm = vmConDatos()
        llenar(vm)
        coEvery { repo.registrar(any()) } returns mov(9, "GASTO", "Pintura", 4500)

        vm.guardar()

        coVerify(exactly = 1) { repo.registrar(match { it.monto == 4500 && it.tipo == "GASTO" }) }
        assertTrue(vm.form.value.guardado)
        assertNull(vm.form.value.errorGeneral)
    }

    @Test fun guardar_con_error_de_red_no_marca_guardado() {
        val vm = vmConDatos()
        llenar(vm)
        coEvery { repo.registrar(any()) } throws IOException("sin red")

        vm.guardar()

        assertFalse(vm.form.value.guardado)
        assertNotNull(vm.form.value.errorGeneral)
        assertFalse(vm.form.value.cargando)
    }

    @Test fun limpiar_reinicia_el_formulario() {
        val vm = vmConDatos()
        llenar(vm)
        vm.limpiar()
        assertEquals("", vm.form.value.descripcion)
        assertEquals("INGRESO", vm.form.value.tipo)
    }

    // ---------- UPDATE ----------
    @Test fun actualizar_envia_el_movimiento_modificado() {
        val vm = vmConDatos()
        val editado = datos[0].copy(monto = 12000)
        vm.actualizar(editado)
        coVerify(exactly = 1) { repo.actualizar(editado) }
    }

    @Test fun actualizar_con_error_setea_error() {
        val vm = vmConDatos()
        coEvery { repo.actualizar(any()) } throws IOException("sin red")
        vm.actualizar(datos[0])
        assertNotNull(vm.error.value)
    }

    // ---------- DELETE ----------
    @Test fun eliminar_borra_en_el_servidor() {
        val vm = vmConDatos()
        vm.eliminar(datos[1])
        coVerify(exactly = 1) { repo.eliminar(2) }
    }

    @Test fun eliminar_con_error_setea_error() {
        val vm = vmConDatos()
        coEvery { repo.eliminar(any()) } throws IOException("sin red")
        vm.eliminar(datos[1])
        assertNotNull(vm.error.value)
    }
}
