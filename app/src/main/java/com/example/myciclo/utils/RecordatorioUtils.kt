package com.example.myciclo.utils

import java.util.Calendar
import java.util.Locale

object RecordatorioUtils {

    /** Próxima vez (en milisegundos) que toca avisar a la hora indicada, siempre en el futuro. */
    fun proximoDisparo(ahoraMillis: Long, hora: Int, minuto: Int): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = ahoraMillis
        c.set(Calendar.HOUR_OF_DAY, hora)
        c.set(Calendar.MINUTE, minuto)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        if (c.timeInMillis <= ahoraMillis) {
            c.add(Calendar.DAY_OF_YEAR, 1)
        }
        return c.timeInMillis
    }

    /** Ej: (8, 5) -> "08:05" */
    fun formatearHora(hora: Int, minuto: Int): String =
        String.format(Locale.US, "%02d:%02d", hora, minuto)
}
