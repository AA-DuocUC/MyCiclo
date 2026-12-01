package com.example.myciclo.data

import com.example.myciclo.data.remote.ApiService
import com.example.myciclo.data.remote.FaqDto
import com.example.myciclo.data.remote.GuiaDto
import com.example.myciclo.data.repository.EducacionRepository
import com.example.myciclo.data.room.EducacionDao
import com.example.myciclo.data.room.FaqEntity
import com.example.myciclo.data.room.GuiaEntity
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** DAO falso que guarda todo en memoria. */
private class FakeEducacionDao : EducacionDao() {
    val guias = MutableStateFlow<List<GuiaEntity>>(emptyList())
    val faqs = MutableStateFlow<List<FaqEntity>>(emptyList())

    override fun obtenerGuias(): Flow<List<GuiaEntity>> = guias
    override fun obtenerFaqs(): Flow<List<FaqEntity>> = faqs
    override suspend fun contarGuias(): Int = guias.value.size
    override suspend fun insertarGuias(guias: List<GuiaEntity>) { this.guias.value = guias }
    override suspend fun insertarFaqs(faqs: List<FaqEntity>) { this.faqs.value = faqs }
    override suspend fun borrarGuias() { guias.value = emptyList() }
    override suspend fun borrarFaqs() { faqs.value = emptyList() }
}

/** API falsa que responde con datos fijos. */
private class FakeApiOk : ApiService {
    override suspend fun obtenerGuias() =
        listOf(GuiaDto(1, "Guía del servidor", "resumen", "contenido", "Ciclo"))

    override suspend fun obtenerFaqs() =
        listOf(FaqDto(1, "¿Pregunta del servidor?", "Respuesta"))
}

/** API falsa que simula no tener internet. */
private class FakeApiSinConexion : ApiService {
    override suspend fun obtenerGuias(): List<GuiaDto> = throw IOException("sin conexión")
    override suspend fun obtenerFaqs(): List<FaqDto> = throw IOException("sin conexión")
}

class EducacionRepositoryTest {

    private lateinit var dao: FakeEducacionDao

    @Before
    fun preparar() {
        dao = FakeEducacionDao()
    }

    @Test
    fun conServidor_guardaElContenidoDescargado() = runBlocking {
        val repo = EducacionRepository(FakeApiOk(), dao)

        val exito = repo.sincronizar()

        assertTrue(exito)
        assertEquals("Guía del servidor", dao.guias.value.first().titulo)
        assertEquals("¿Pregunta del servidor?", dao.faqs.value.first().pregunta)
    }

    @Test
    fun sinServidorYSinDatos_cargaElContenidoIncluidoEnLaApp() = runBlocking {
        val repo = EducacionRepository(FakeApiSinConexion(), dao)

        val exito = repo.sincronizar()

        assertFalse(exito)
        assertEquals(EducacionSemilla.guias.size, dao.guias.value.size)
        assertEquals(EducacionSemilla.faqs.size, dao.faqs.value.size)
    }

    @Test
    fun sinServidorYConDatos_noSobrescribeLoYaGuardado() = runBlocking {
        dao.guias.value = listOf(GuiaEntity(99, "Guardada antes", "r", "c", "Ciclo"))
        val repo = EducacionRepository(FakeApiSinConexion(), dao)

        val exito = repo.sincronizar()

        assertFalse(exito)
        assertEquals(1, dao.guias.value.size)
        assertEquals("Guardada antes", dao.guias.value.first().titulo)
    }

    @Test
    fun contenidoIncluido_noEstaVacio() {
        assertTrue(EducacionSemilla.guias.isNotEmpty())
        assertTrue(EducacionSemilla.faqs.isNotEmpty())
    }
}
