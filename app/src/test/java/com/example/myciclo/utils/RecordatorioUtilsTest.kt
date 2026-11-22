package com.example.myciclo.utils

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordatorioUtilsTest {

    private fun millis(anio: Int, mes: Int, dia: Int, hora: Int, minuto: Int): Long {
        val c = Calendar.getInstance()
        c.clear()
        c.set(anio, mes, dia, hora, minuto, 0)
        return c.timeInMillis
    }

    @Test
    fun horaQueYaPasoHoy_seProgramaParaManana() {
        val ahora = millis(2026, Calendar.NOVEMBER, 22, 10, 0)

        val proximo = RecordatorioUtils.proximoDisparo(ahora, 8, 0)

        assertEquals(millis(2026, Calendar.NOVEMBER, 23, 8, 0), proximo)
    }

    @Test
    fun horaQueAunNoLlegaHoy_seProgramaParaHoy() {
        val ahora = millis(2026, Calendar.NOVEMBER, 22, 10, 0)

        val proximo = RecordatorioUtils.proximoDisparo(ahora, 12, 30)

        assertEquals(millis(2026, Calendar.NOVEMBER, 22, 12, 30), proximo)
    }

    @Test
    fun horaExactaDeAhora_seProgramaParaManana() {
        val ahora = millis(2026, Calendar.NOVEMBER, 22, 10, 0)

        val proximo = RecordatorioUtils.proximoDisparo(ahora, 10, 0)

        assertEquals(millis(2026, Calendar.NOVEMBER, 23, 10, 0), proximo)
    }

    @Test
    fun elProximoAvisoSiempreEstaEnElFuturo() {
        val ahora = millis(2026, Calendar.DECEMBER, 31, 23, 59)

        val proximo = RecordatorioUtils.proximoDisparo(ahora, 0, 0)

        assertTrue(proximo > ahora)
        assertEquals(millis(2027, Calendar.JANUARY, 1, 0, 0), proximo)
    }

    @Test
    fun formatearHora_agregaCeroALaIzquierda() {
        assertEquals("08:05", RecordatorioUtils.formatearHora(8, 5))
        assertEquals("20:00", RecordatorioUtils.formatearHora(20, 0))
    }
}
