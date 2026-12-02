package com.example.androidexample.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test fun clave_correcta_verifica() {
        val h = PasswordHasher.hashPassword("Clave1234")
        assertTrue(PasswordHasher.verify("Clave1234", h))
    }

    @Test fun clave_incorrecta_falla() {
        val h = PasswordHasher.hashPassword("Clave1234")
        assertFalse(PasswordHasher.verify("otraClave", h))
    }

    @Test fun mismo_texto_genera_hashes_distintos_por_salt() {
        assertNotEquals(PasswordHasher.hashPassword("Clave1234"), PasswordHasher.hashPassword("Clave1234"))
    }

    @Test fun hash_corrupto_no_rompe() {
        assertFalse(PasswordHasher.verify("x", "basura"))
    }
}
