package com.example.androidexample.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ValidadoresExtraTest {

    private fun enDias(d: Int): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            .format(Date(System.currentTimeMillis() + d * 24L * 3600 * 1000))

    @Test fun email() {
        assertNull(Validadores.email("ana@correo.cl"))
        assertNotNull(Validadores.email("ana@correo"))
        assertNotNull(Validadores.email("sin-arroba.cl"))
        assertNotNull(Validadores.email(" "))
    }

    @Test fun nombre() {
        assertNull(Validadores.nombre("Ana"))
        assertNotNull(Validadores.nombre("Al"))
        assertNotNull(Validadores.nombre(""))
    }

    @Test fun confirmar_clave() {
        assertNull(Validadores.confirmarClave("abc12345", "abc12345"))
        assertNotNull(Validadores.confirmarClave("abc12345", "otra"))
        assertNotNull(Validadores.confirmarClave("abc12345", ""))
    }

    @Test fun telefono() {
        assertNull(Validadores.telefono("912345678"))
        assertNull(Validadores.telefono("+56912345678"))
        assertNotNull(Validadores.telefono("12345"))
        assertNotNull(Validadores.telefono(""))
    }

    @Test fun tipo_de_movimiento() {
        assertNull(Validadores.tipoMovimiento("INGRESO"))
        assertNull(Validadores.tipoMovimiento("gasto"))
        assertNotNull(Validadores.tipoMovimiento("OTRO"))
        assertNotNull(Validadores.tipoMovimiento(""))
    }

    @Test fun fecha_de_reserva() {
        assertNull(Validadores.fecha(enDias(5)))
        assertEquals("La fecha no puede ser pasada", Validadores.fecha("01/01/2000"))
        assertNotNull(Validadores.fecha("2030-01-01"))
        assertNotNull(Validadores.fecha(""))
    }

    @Test fun fecha_de_movimiento_acepta_pasadas() {
        assertNull(Validadores.fechaMovimiento("01/01/2020"))
        assertNotNull(Validadores.fechaMovimiento("31/02/2020"))
        assertNotNull(Validadores.fechaMovimiento(""))
    }

    @Test fun rut_con_formato_invalido() {
        assertNotNull(Validadores.rut(""))
        assertNotNull(Validadores.rut("abc"))
    }
}
