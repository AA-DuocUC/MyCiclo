package com.example.myciclo.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun emailValido_esAceptado() {
        assertTrue(esEmailValido("usuaria@correo.cl"))
        assertTrue(esEmailValido("ana.perez+eva@duocuc.cl"))
    }

    @Test
    fun emailConEspaciosAlBordes_seAcepta() {
        assertTrue(esEmailValido("  usuaria@correo.cl  "))
    }

    @Test
    fun emailSinArroba_esRechazado() {
        assertFalse(esEmailValido("usuariacorreo.cl"))
    }

    @Test
    fun emailSinDominio_esRechazado() {
        assertFalse(esEmailValido("usuaria@"))
        assertFalse(esEmailValido("usuaria@correo"))
    }

    @Test
    fun emailVacio_esRechazado() {
        assertFalse(esEmailValido(""))
    }

    @Test
    fun passwordCorta_esRechazada() {
        assertFalse(esPasswordValida("12345"))
    }

    @Test
    fun passwordConLargoMinimo_esAceptada() {
        assertTrue(esPasswordValida("123456"))
        assertTrue(esPasswordValida("una-clave-larga"))
    }
}
