package com.example.myciclo.recordatorio

import android.content.Context

/** Guarda en el teléfono si el recordatorio está activo y a qué hora. */
class RecordatorioPrefs(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("recordatorio", Context.MODE_PRIVATE)

    var activo: Boolean
        get() = prefs.getBoolean("activo", false)
        set(valor) = prefs.edit().putBoolean("activo", valor).apply()

    var hora: Int
        get() = prefs.getInt("hora", 20)
        set(valor) = prefs.edit().putInt("hora", valor).apply()

    var minuto: Int
        get() = prefs.getInt("minuto", 0)
        set(valor) = prefs.edit().putInt("minuto", valor).apply()
}
