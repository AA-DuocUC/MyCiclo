package com.example.myciclo.data

import com.example.myciclo.data.remote.DatosApiService
import com.example.myciclo.data.remote.EventoRemotoDto
import com.example.myciclo.data.remote.NuevoEventoDto
import com.example.myciclo.data.remote.NuevoRegistroDto
import com.example.myciclo.data.remote.RegistroRemotoDto
import com.example.myciclo.data.repository.SincronizacionRepository
import com.example.myciclo.data.repository.TokenStore
import com.example.myciclo.data.room.EventoCicloEntity
import com.example.myciclo.data.room.RegistroDiarioEntity
import com.example.myciclo.data.room.SincronizacionDao
import com.example.myciclo.utils.idDeUsuario
import kotlinx.coroutines.test.runTest
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.File
import java.nio.file.Files

private const val EMAIL = "ana@test.cl"

private class FakeTokens(private val token: String?) : TokenStore {
    override fun guardar(email: String, token: String) {}
    override fun obtener(email: String): String? = token
}

/** Servidor falso en memoria. */
private class FakeDatosApi : DatosApiService {
    val registros = mutableListOf<RegistroRemotoDto>()
    val eventos = mutableListOf<EventoRemotoDto>()
    val fotosSubidas = mutableListOf<Long>()
    var siguienteId = 100L

    override suspend fun listarRegistros(auth: String) = registros.toList()

    override suspend fun crearRegistro(auth: String, registro: NuevoRegistroDto): RegistroRemotoDto {
        val creado = RegistroRemotoDto(siguienteId++, registro.fecha, registro.diaDelCiclo,
            registro.estadoCristalizacion, registro.notas, false)
        registros += creado
        return creado
    }

    override suspend fun subirFoto(auth: String, id: Long, foto: MultipartBody.Part): Response<Unit> {
        fotosSubidas += id
        return Response.success(Unit)
    }

    override suspend fun descargarFoto(auth: String, id: Long): ResponseBody =
        ResponseBody.create(null, byteArrayOf(1, 2, 3))

    override suspend fun listarEventos(auth: String) = eventos.toList()

    override suspend fun crearEvento(auth: String, evento: NuevoEventoDto): EventoRemotoDto {
        val creado = EventoRemotoDto(siguienteId++, evento.fecha, evento.tipo, evento.nota)
        eventos += creado
        return creado
    }

    override suspend fun eliminarEvento(auth: String, id: Long): Response<Unit> {
        eventos.removeAll { it.id == id }
        return Response.success(Unit)
    }
}

/** Room falso en memoria. */
private class FakeSincronizacionDao : SincronizacionDao {
    val registros = mutableListOf<RegistroDiarioEntity>()
    val eventos = mutableListOf<EventoCicloEntity>()
    private var siguienteId = 1L

    override suspend fun registrosSinSubir(usuarioId: Long) =
        registros.filter { it.usuarioId == usuarioId && it.remoteId == null }

    override suspend fun fotosSinSubir(usuarioId: Long) = registros.filter {
        it.usuarioId == usuarioId && it.remoteId != null && it.fotoPath != null && !it.fotoSincronizada
    }

    override suspend fun remoteIdsRegistros(usuarioId: Long) =
        registros.filter { it.usuarioId == usuarioId }.mapNotNull { it.remoteId }

    override suspend fun marcarRegistroSubido(id: Long, remoteId: Long) {
        registros.replaceAll { if (it.id == id) it.copy(remoteId = remoteId) else it }
    }

    override suspend fun marcarFotoSubida(id: Long) {
        registros.replaceAll { if (it.id == id) it.copy(fotoSincronizada = true) else it }
    }

    override suspend fun insertarRegistro(registro: RegistroDiarioEntity): Long {
        val id = siguienteId++
        registros += registro.copy(id = id)
        return id
    }

    override suspend fun eventosSinSubir(usuarioId: Long) =
        eventos.filter { it.usuarioId == usuarioId && it.remoteId == null && !it.borradoPendiente }

    override suspend fun eventosPorBorrar(usuarioId: Long) =
        eventos.filter { it.usuarioId == usuarioId && it.borradoPendiente }

    override suspend fun remoteIdsEventos(usuarioId: Long) =
        eventos.filter { it.usuarioId == usuarioId }.mapNotNull { it.remoteId }

    override suspend fun marcarEventoSubido(id: Long, remoteId: Long) {
        eventos.replaceAll { if (it.id == id) it.copy(remoteId = remoteId) else it }
    }

    override suspend fun borrarEvento(id: Long) {
        eventos.removeAll { it.id == id }
    }

    override suspend fun insertarEvento(evento: EventoCicloEntity): Long {
        val id = siguienteId++
        eventos += evento.copy(id = id)
        return id
    }
}

class SincronizacionRepositoryTest {

    private val usuarioId = idDeUsuario(EMAIL)
    private val carpeta: File = Files.createTempDirectory("fotos").toFile()

    @Test
    fun sinTokenNoSincroniza() = runTest {
        val repo = SincronizacionRepository(FakeDatosApi(), FakeSincronizacionDao(), FakeTokens(null), carpeta)
        assertFalse(repo.sincronizar(EMAIL))
    }

    @Test
    fun subeRegistrosFotosYEventosPendientes() = runTest {
        val api = FakeDatosApi()
        val dao = FakeSincronizacionDao()
        val foto = File(carpeta, "muestra.jpg").apply { writeBytes(byteArrayOf(9, 9)) }
        dao.insertarRegistro(RegistroDiarioEntity(usuarioId = usuarioId, fecha = "1", diaDelCiclo = 12,
            estadoCristalizacion = "Helechos", fotoPath = foto.absolutePath, notas = "nota"))
        dao.insertarEvento(EventoCicloEntity(usuarioId = usuarioId, fecha = 20261201, tipo = "INICIO_CICLO"))

        val repo = SincronizacionRepository(api, dao, FakeTokens("abc"), carpeta)
        assertTrue(repo.sincronizar(EMAIL))

        assertEquals(1, api.registros.size)
        assertEquals("nota", api.registros[0].notas)
        assertEquals(1, api.fotosSubidas.size)
        assertEquals(1, api.eventos.size)
        assertNotNull(dao.registros[0].remoteId)
        assertTrue(dao.registros[0].fotoSincronizada)
        assertNotNull(dao.eventos[0].remoteId)

        // Una segunda sincronización no duplica nada.
        assertTrue(repo.sincronizar(EMAIL))
        assertEquals(1, api.registros.size)
        assertEquals(1, dao.registros.size)
        assertEquals(1, api.eventos.size)
    }

    @Test
    fun bajaLoQueFaltaEnElTelefono() = runTest {
        val api = FakeDatosApi()
        api.registros += RegistroRemotoDto(7, "1", 14, "Patrón marcado", "desde otro celular", true)
        api.eventos += EventoRemotoDto(8, 20261130, "FASE_LUTEA", "")
        val dao = FakeSincronizacionDao()

        val repo = SincronizacionRepository(api, dao, FakeTokens("abc"), carpeta)
        assertTrue(repo.sincronizar(EMAIL))

        assertEquals(1, dao.registros.size)
        assertEquals(7L, dao.registros[0].remoteId)
        assertEquals("desde otro celular", dao.registros[0].notas)
        assertTrue(File(dao.registros[0].fotoPath!!).exists())
        assertEquals(1, dao.eventos.size)
        assertEquals(usuarioId, dao.eventos[0].usuarioId)
    }

    @Test
    fun borraDelServidorLosEventosMarcados() = runTest {
        val api = FakeDatosApi()
        api.eventos += EventoRemotoDto(50, 20261201, "OTRO", "")
        val dao = FakeSincronizacionDao()
        dao.insertarEvento(EventoCicloEntity(usuarioId = usuarioId, fecha = 20261201, tipo = "OTRO",
            remoteId = 50, borradoPendiente = true))

        val repo = SincronizacionRepository(api, dao, FakeTokens("abc"), carpeta)
        assertTrue(repo.sincronizar(EMAIL))

        assertTrue(api.eventos.isEmpty())
        assertTrue(dao.eventos.isEmpty())
    }
}
