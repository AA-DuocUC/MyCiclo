package com.example.myciclo.recordatorio

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.myciclo.utils.RecordatorioUtils

/** Programa o cancela el aviso diario usando el reloj del sistema (AlarmManager). */
object RecordatorioScheduler {

    private const val CODIGO_PEDIDO = 1001

    fun programar(context: Context, hora: Int, minuto: Int) {
        val app = context.applicationContext
        val alarmas = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val primerAviso = RecordatorioUtils.proximoDisparo(System.currentTimeMillis(), hora, minuto)
        alarmas.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            primerAviso,
            AlarmManager.INTERVAL_DAY,
            intencionPendiente(app)
        )
    }

    fun cancelar(context: Context) {
        val app = context.applicationContext
        val alarmas = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmas.cancel(intencionPendiente(app))
    }

    /** Se usa al encender el teléfono: las alarmas se pierden y hay que volver a programarlas. */
    fun reprogramarSiCorresponde(context: Context) {
        val prefs = RecordatorioPrefs(context)
        if (prefs.activo) {
            programar(context, prefs.hora, prefs.minuto)
        }
    }

    private fun intencionPendiente(context: Context): PendingIntent {
        val intent = Intent(context, RecordatorioReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            CODIGO_PEDIDO,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}
