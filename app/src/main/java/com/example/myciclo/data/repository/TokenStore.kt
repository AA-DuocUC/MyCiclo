package com.example.myciclo.data.repository

import android.content.Context

/** Guarda el token que entrega el servidor para cada usuaria (para sincronizar sus datos). */
interface TokenStore {
    fun guardar(email: String, token: String)
    fun obtener(email: String): String?
}

/** Implementación con SharedPreferences privadas de la app (persiste al cerrar la app). */
class TokenStorePrefs(context: Context) : TokenStore {

    private val prefs = context.applicationContext
        .getSharedPreferences("tokens_servidor", Context.MODE_PRIVATE)

    override fun guardar(email: String, token: String) {
        prefs.edit().putString(clave(email), token).apply()
    }

    override fun obtener(email: String): String? = prefs.getString(clave(email), null)

    private fun clave(email: String) = email.trim().lowercase()
}
