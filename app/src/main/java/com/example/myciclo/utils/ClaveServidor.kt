package com.example.myciclo.utils

import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Convierte la contraseña en un código irreversible ANTES de enviarla al servidor.
 * Así la contraseña real nunca viaja por la red: el servidor solo recibe este código
 * (64 caracteres) y lo guarda con hash BCrypt.
 */
object ClaveServidor {

    private const val ALGORITMO = "PBKDF2WithHmacSHA1" // disponible desde Android 7 (API 24)
    private const val ITERACIONES = 60_000
    private const val LARGO_BITS = 256

    fun derivar(email: String, password: String): String {
        // La sal depende del email, así el mismo usuario siempre obtiene el mismo código.
        val sal = "myciclo:${email.trim().lowercase()}".toByteArray(Charsets.UTF_8)
        val spec = PBEKeySpec(password.toCharArray(), sal, ITERACIONES, LARGO_BITS)
        val bytes = SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).encoded
        return bytes.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }
}
