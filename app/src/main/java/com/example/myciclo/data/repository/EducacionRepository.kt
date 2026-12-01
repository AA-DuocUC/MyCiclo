package com.example.myciclo.data.repository

import com.example.myciclo.data.EducacionSemilla
import com.example.myciclo.data.remote.ApiService
import com.example.myciclo.data.room.EducacionDao
import com.example.myciclo.data.room.FaqEntity
import com.example.myciclo.data.room.GuiaEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class EducacionRepository(
    private val api: ApiService,
    private val dao: EducacionDao
) {
    val guias: Flow<List<GuiaEntity>> = dao.obtenerGuias()
    val faqs: Flow<List<FaqEntity>> = dao.obtenerFaqs()

    /** Descarga el contenido del servidor y lo guarda en Room. Devuelve false si no hubo conexión. */
    suspend fun sincronizar(): Boolean {
        return try {
            val guiasRemotas = api.obtenerGuias().map {
                GuiaEntity(it.id, it.titulo, it.resumen, it.contenido, it.categoria)
            }
            val faqsRemotas = api.obtenerFaqs().map {
                FaqEntity(it.id, it.pregunta, it.respuesta)
            }
            dao.reemplazarContenido(guiasRemotas, faqsRemotas)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sin servidor: si la app aún no tiene contenido, carga el que viene incluido.
            if (dao.contarGuias() == 0) {
                dao.reemplazarContenido(EducacionSemilla.guias, EducacionSemilla.faqs)
            }
            false
        }
    }
}
