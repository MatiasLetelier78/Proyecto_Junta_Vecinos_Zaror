package com.example.androidexample.util

import com.example.androidexample.data.Model.Usuarios
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SesionTest {
    @Test fun guarda_y_cierra_la_sesion() {
        Sesion.usuario = Usuarios(id = 1, nombre = "Ana", email = "a@b.cl", rol = "VECINO")
        assertEquals("Ana", Sesion.usuario?.nombre)
        Sesion.cerrar()
        assertNull(Sesion.usuario)
    }
}
