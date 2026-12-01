package com.example.myciclo.data.remote

import retrofit2.http.GET

data class GuiaDto(
    val id: Int,
    val titulo: String,
    val resumen: String,
    val contenido: String,
    val categoria: String
)

data class FaqDto(
    val id: Int,
    val pregunta: String,
    val respuesta: String
)

interface ApiService {
    @GET("api/guias")
    suspend fun obtenerGuias(): List<GuiaDto>

    @GET("api/faqs")
    suspend fun obtenerFaqs(): List<FaqDto>
}
