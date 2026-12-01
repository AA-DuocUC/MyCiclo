package com.example.myciclo.data.repository

import com.example.myciclo.data.remote.DatosApiService
import com.example.myciclo.data.remote.NuevoEventoDto
import com.example.myciclo.data.remote.NuevoRegistroDto
import com.example.myciclo.data.room.EventoCicloEntity
import com.example.myciclo.data.room.RegistroDiarioEntity
import com.example.myciclo.data.room.SincronizacionDao
import com.example.myciclo.utils.idDeUsuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.BufferedSink
import java.io.File

/**
 * Sincroniza el diario (con fotos) y el calendario de la usuaria con el servidor de AWS.
 *
 * La app sigue leyendo siempre desde Room (funciona sin internet). Al sincronizar:
 *  1. SUBE lo que se guardó en el teléfono y aún no está en el servidor (y borra lo marcado para borrar).
 *  2. BAJA lo que está en el servidor y falta en el teléfono (por ejemplo, al entrar desde otro celular).
 */
class SincronizacionRepository(
    private val api: DatosApiService,
    private val dao: SincronizacionDao,
    private val tokens: TokenStore,
    private val carpetaFotos: File
) {
    // Evita que dos sincronizaciones al mismo tiempo suban dos veces el mismo registro.
    private val mutex = Mutex()

    /** Devuelve true si se pudo sincronizar todo; false si no hay sesión en el servidor o no hay conexión. */
    suspend fun sincronizar(email: String?): Boolean {
        if (email.isNullOrBlank()) return false
        val token = tokens.obtener(email) ?: return false
        val auth = "Bearer $token"
        val usuarioId = idDeUsuario(email)

        return mutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    subirCambios(auth, usuarioId)
                    bajarFaltantes(auth, usuarioId)
                    true
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    false // Sin conexión o servidor apagado: se reintenta la próxima vez.
                }
            }
        }
    }

    private suspend fun subirCambios(auth: String, usuarioId: Long) {
        // Eventos que la usuaria borró: primero del servidor, después del teléfono.
        for (evento in dao.eventosPorBorrar(usuarioId)) {
            val remoteId = evento.remoteId
            if (remoteId != null) {
                val respuesta = api.eliminarEvento(auth, remoteId)
                if (!respuesta.isSuccessful && respuesta.code() != 404) continue
            }
            dao.borrarEvento(evento.id)
        }

        for (registro in dao.registrosSinSubir(usuarioId)) {
            val creado = api.crearRegistro(
                auth,
                NuevoRegistroDto(registro.fecha, registro.diaDelCiclo, registro.estadoCristalizacion, registro.notas)
            )
            dao.marcarRegistroSubido(registro.id, creado.id)
        }

        for (registro in dao.fotosSinSubir(usuarioId)) {
            val remoteId = registro.remoteId ?: continue
            val archivo = File(registro.fotoPath ?: continue)
            if (!archivo.exists()) {
                dao.marcarFotoSubida(registro.id) // La foto ya no está en el teléfono: no hay nada que subir.
                continue
            }
            val parte = MultipartBody.Part.createFormData("foto", archivo.name, ArchivoComoCuerpo(archivo))
            if (api.subirFoto(auth, remoteId, parte).isSuccessful) {
                dao.marcarFotoSubida(registro.id)
            }
        }

        for (evento in dao.eventosSinSubir(usuarioId)) {
            val creado = api.crearEvento(auth, NuevoEventoDto(evento.fecha, evento.tipo, evento.nota))
            dao.marcarEventoSubido(evento.id, creado.id)
        }
    }

    private suspend fun bajarFaltantes(auth: String, usuarioId: Long) {
        val registrosLocales = dao.remoteIdsRegistros(usuarioId).toSet()
        for (remoto in api.listarRegistros(auth)) {
            if (remoto.id in registrosLocales) continue
            val rutaFoto = if (remoto.tieneFoto) descargarFoto(auth, remoto.id) else null
            dao.insertarRegistro(
                RegistroDiarioEntity(
                    usuarioId = usuarioId,
                    fecha = remoto.fecha,
                    diaDelCiclo = remoto.diaDelCiclo,
                    estadoCristalizacion = remoto.estadoCristalizacion,
                    fotoPath = rutaFoto,
                    notas = remoto.notas ?: "",
                    remoteId = remoto.id,
                    fotoSincronizada = true
                )
            )
        }

        val eventosLocales = dao.remoteIdsEventos(usuarioId).toSet()
        for (remoto in api.listarEventos(auth)) {
            if (remoto.id in eventosLocales) continue
            dao.insertarEvento(
                EventoCicloEntity(
                    usuarioId = usuarioId,
                    fecha = remoto.fecha,
                    tipo = remoto.tipo,
                    nota = remoto.nota ?: "",
                    remoteId = remoto.id
                )
            )
        }
    }

    /** Guarda la foto del servidor en la carpeta privada de la app. Devuelve la ruta o null si falla. */
    private suspend fun descargarFoto(auth: String, remoteId: Long): String? {
        return try {
            carpetaFotos.mkdirs()
            val destino = File(carpetaFotos, "nube_$remoteId.jpg")
            api.descargarFoto(auth, remoteId).use { cuerpo ->
                destino.outputStream().use { salida -> cuerpo.byteStream().copyTo(salida) }
            }
            destino.absolutePath
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }
}

/** Envía un archivo como cuerpo de la petición sin cargarlo completo en memoria. */
private class ArchivoComoCuerpo(private val archivo: File) : RequestBody() {
    override fun contentType(): MediaType? = null
    override fun contentLength(): Long = archivo.length()
    override fun writeTo(sink: BufferedSink) {
        archivo.inputStream().use { entrada -> entrada.copyTo(sink.outputStream()) }
    }
}
