package com.example.androidexample.util

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadoresTest {
    @Test fun clave_corta_da_error() = assertNotNull(Validadores.clave("abc"))
    @Test fun clave_valida_ok() = assertNull(Validadores.clave("abcdefgh"))

    @Test fun monto_cero_o_texto_da_error() {
        assertNotNull(Validadores.monto("0"))
        assertNotNull(Validadores.monto("abc"))
    }
    @Test fun monto_positivo_ok() = assertNull(Validadores.monto("15000"))

    @Test fun hora_formato() {
        assertNull(Validadores.hora("18:30"))
        assertNotNull(Validadores.hora("25:00"))
        assertNotNull(Validadores.hora("8:30"))
    }

    @Test fun personas_limites() {
        assertNotNull(Validadores.cantidadPersonas("0"))
        assertNotNull(Validadores.cantidadPersonas("101"))
        assertNull(Validadores.cantidadPersonas("40"))
    }

    @Test fun rut_valido_e_invalido() {
        assertNull(Validadores.rut("12.345.678-5"))
        assertNotNull(Validadores.rut("12.345.678-9"))
    }

    @Test fun motivo_y_descripcion_vacios() {
        assertNotNull(Validadores.motivo(" "))
        assertNotNull(Validadores.descripcion("ab"))
    }
}
