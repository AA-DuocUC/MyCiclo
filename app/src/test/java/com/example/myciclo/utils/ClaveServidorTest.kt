package com.example.myciclo.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClaveServidorTest {

    @Test
    fun elCodigoTiene64CaracteresHexadecimales() {
        val clave = ClaveServidor.derivar("ana@correo.cl", "123456")

        assertEquals(64, clave.length)
        assertTrue(clave.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun laContrasenaRealNoViajaEnElCodigo() {
        val clave = ClaveServidor.derivar("ana@correo.cl", "miClaveSecreta")

        assertFalse(clave.contains("miClaveSecreta"))
    }

    @Test
    fun mismosDatos_danElMismoCodigo() {
        assertEquals(
            ClaveServidor.derivar("ana@correo.cl", "123456"),
            ClaveServidor.derivar("ana@correo.cl", "123456")
        )
    }

    @Test
    fun emailConMayusculasYEspacios_daElMismoCodigo() {
        assertEquals(
            ClaveServidor.derivar("ana@correo.cl", "123456"),
            ClaveServidor.derivar("  ANA@Correo.cl ", "123456")
        )
    }

    @Test
    fun contrasenasDistintas_danCodigosDistintos() {
        assertNotEquals(
            ClaveServidor.derivar("ana@correo.cl", "123456"),
            ClaveServidor.derivar("ana@correo.cl", "654321")
        )
    }

    @Test
    fun emailsDistintos_danCodigosDistintos() {
        assertNotEquals(
            ClaveServidor.derivar("ana@correo.cl", "123456"),
            ClaveServidor.derivar("maria@correo.cl", "123456")
        )
    }
}
