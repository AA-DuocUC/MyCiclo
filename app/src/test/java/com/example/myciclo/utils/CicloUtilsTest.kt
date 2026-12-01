package com.example.myciclo.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CicloUtilsTest {

    @Test
    fun sinHelechos_noEsPatronConHelechos() {
        assertFalse(esEstadoConHelechos("Sin helechos"))
        assertFalse(esEstadoConHelechos("Sin helechos (Infértil)"))
    }

    @Test
    fun patronDeHelechos_esDetectado() {
        assertTrue(esEstadoConHelechos("Patrón de helechos"))
        assertTrue(esEstadoConHelechos("patrón de helechos (fértil)"))
    }

    @Test
    fun patronMarcado_esDetectado() {
        assertTrue(esEstadoConHelechos("Patrón marcado (Pico Ovulación)"))
    }

    @Test
    fun invitado_tieneIdCero() {
        assertEquals(0L, idDeUsuario(null))
        assertEquals(0L, idDeUsuario(""))
        assertEquals(0L, idDeUsuario("   "))
    }

    @Test
    fun mismoEmail_dalMismoId() {
        assertEquals(idDeUsuario("ana@correo.cl"), idDeUsuario("ana@correo.cl"))
    }

    @Test
    fun emailConMayusculasYEspacios_dalMismoId() {
        assertEquals(idDeUsuario("ana@correo.cl"), idDeUsuario("  ANA@Correo.cl "))
    }

    @Test
    fun emailsDistintos_danIdsDistintos() {
        assertNotEquals(idDeUsuario("ana@correo.cl"), idDeUsuario("maria@correo.cl"))
    }

    @Test
    fun usuarioRegistrado_nuncaTieneIdDeInvitado() {
        assertTrue(idDeUsuario("ana@correo.cl") > 0L)
    }
}
