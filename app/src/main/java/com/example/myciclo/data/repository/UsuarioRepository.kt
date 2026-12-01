package com.example.myciclo.data.repository

import com.example.myciclo.data.remote.CredencialesDto
import com.example.myciclo.data.remote.UsuarioApiService
import com.example.myciclo.data.room.UsuarioDao
import com.example.myciclo.data.room.UsuarioEntity
import com.example.myciclo.utils.ClaveServidor
import com.example.myciclo.utils.PasswordHasher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Usuarios de la app.
 * Con servidor: el usuario se guarda en la base de datos del microservicio (contraseña con hash BCrypt)
 * y también en Room, para poder entrar sin conexión.
 * Sin servidor: funciona solo con Room.
 */
class UsuarioRepository(
    private val dao: UsuarioDao,
    private val api: UsuarioApiService? = null,
    // Guarda el token del servidor para sincronizar el diario y el calendario.
    private val tokens: TokenStore? = null
) {

    suspend fun registrar(email: String, password: String): Boolean {
        if (api != null) {
            try {
                val respuesta = api.registrarUsuario(CredencialesDto(email, claveParaServidor(email, password)))
                if (respuesta.code() == 409) return false // ya existe en el servidor
                respuesta.body()?.token?.let { tokens?.guardar(email, it) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Sin conexión: se registra solo en el teléfono.
            }
        }
        // El hash se hace fuera del hilo principal.
        val hash = withContext(Dispatchers.Default) { PasswordHasher.hashear(password) }
        return dao.insertar(UsuarioEntity(email, hash)) != -1L
    }

    suspend fun autenticar(email: String, password: String): Boolean {
        if (api != null) {
            try {
                val respuesta = api.loginUsuario(CredencialesDto(email, claveParaServidor(email, password)))
                if (respuesta.isSuccessful) {
                    respuesta.body()?.token?.let { tokens?.guardar(email, it) }
                    // Deja una copia local para poder entrar sin conexión.
                    if (dao.obtenerPorEmail(email) == null) {
                        val hash = withContext(Dispatchers.Default) { PasswordHasher.hashear(password) }
                        dao.insertar(UsuarioEntity(email, hash))
                    }
                    return true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Sin conexión: se valida con Room.
            }
        }

        val correcto = autenticarLocal(email, password)
        if (correcto) subirAlServidor(email, password)
        return correcto
    }

    private suspend fun autenticarLocal(email: String, password: String): Boolean {
        val usuario = dao.obtenerPorEmail(email) ?: return false

        if (PasswordHasher.esHash(usuario.password)) {
            return withContext(Dispatchers.Default) {
                PasswordHasher.verificar(password, usuario.password)
            }
        }

        // Usuario antiguo con la contraseña en texto plano:
        // se valida y, si es correcta, se convierte a hash para que no vuelva a quedar visible.
        if (usuario.password != password) return false
        val hash = withContext(Dispatchers.Default) { PasswordHasher.hashear(password) }
        dao.actualizarPassword(email, hash)
        return true
    }

    /** Usuarias creadas antes del servidor: se envían a la base de datos la primera vez que entran. */
    private suspend fun subirAlServidor(email: String, password: String) {
        if (api == null) return
        try {
            val respuesta = api.registrarUsuario(CredencialesDto(email, claveParaServidor(email, password)))
            respuesta.body()?.token?.let { tokens?.guardar(email, it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sin conexión: se intentará en el próximo inicio de sesión.
        }
    }

    /** Código irreversible que se envía al servidor: la contraseña real nunca sale del teléfono. */
    private suspend fun claveParaServidor(email: String, password: String): String =
        withContext(Dispatchers.Default) { ClaveServidor.derivar(email, password) }
}
