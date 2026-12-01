package com.example.myciclo.utils

/**
 * Indica si el estado de saliva guardado en el diario corresponde a un patrón de helechos.
 * "Sin helechos" NO cuenta (aunque contenga la palabra "helechos"), y
 * "Patrón marcado (Pico Ovulación)" SÍ cuenta (aunque no diga "helecho").
 */
fun esEstadoConHelechos(estado: String): Boolean {
    val t = estado.lowercase()
    if (t.contains("sin helechos")) return false
    return t.contains("helecho") || t.contains("marcado") || t.contains("pico")
}

/**
 * Convierte el email de la sesión en el id numérico con que se guardan sus registros.
 * Sin sesión (invitado) devuelve 0. Para el mismo email siempre da el mismo id.
 */
fun idDeUsuario(email: String?): Long {
    if (email.isNullOrBlank()) return 0L
    val normalizado = email.trim().lowercase()
    return (normalizado.hashCode().toLong() and 0x7FFFFFFFL) + 1L
}
