package com.example.myciclo.utils

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Test

class FechaUtilsTest {

    @Test
    fun codificar_armaFormatoYyyyMmDd() {
        // El mes va de 0 a 11: 0 = enero
        assertEquals(20260103, FechaUtils.codificar(2026, 0, 3))
        assertEquals(20261231, FechaUtils.codificar(2026, 11, 31))
    }

    @Test
    fun anioMesDia_descomponenLaFecha() {
        val fecha = 20260929
        assertEquals(2026, FechaUtils.anio(fecha))
        assertEquals(8, FechaUtils.mes(fecha))
        assertEquals(29, FechaUtils.dia(fecha))
    }

    @Test
    fun diasEnMes_consideraAnioBisiesto() {
        assertEquals(29, FechaUtils.diasEnMes(2024, 1))
        assertEquals(28, FechaUtils.diasEnMes(2026, 1))
        assertEquals(31, FechaUtils.diasEnMes(2026, 0))
        assertEquals(30, FechaUtils.diasEnMes(2026, 3))
    }

    @Test
    fun primerDiaSemana_empiezaEnLunes() {
        // 1 de enero de 2026 fue jueves: lunes = 0 ... jueves = 3
        assertEquals(3, FechaUtils.primerDiaSemana(2026, 0))
    }

    @Test
    fun diaSemana_devuelveElDiaCorrecto() {
        assertEquals(5, FechaUtils.diaSemana(20260103)) // sábado
        assertEquals(1, FechaUtils.diaSemana(20260929)) // martes
    }

    @Test
    fun formatear_devuelveTextoLegible() {
        assertEquals("3 de enero de 2026", FechaUtils.formatear(20260103))
    }

    @Test
    fun formatearConDiaSemana_incluyeElDia() {
        assertEquals("martes, 29 de septiembre", FechaUtils.formatearConDiaSemana(20260929))
    }

    @Test
    fun desdeMillis_conviertemillisAFecha() {
        val c = Calendar.getInstance()
        c.clear()
        c.set(2026, Calendar.JANUARY, 3, 12, 0, 0)
        assertEquals(20260103, FechaUtils.desdeMillis(c.timeInMillis))
    }

    @Test
    fun nombresMes_tieneDoceMeses() {
        assertEquals(12, FechaUtils.NOMBRES_MES.size)
        assertEquals("Enero", FechaUtils.NOMBRES_MES.first())
        assertEquals("Diciembre", FechaUtils.NOMBRES_MES.last())
    }
}
