package com.example.myciclo.data.remote

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Streaming

data class RegistroRemotoDto(
    val id: Long,
    val fecha: String,
    val diaDelCiclo: Int,
    val estadoCristalizacion: String,
    val notas: String?,
    val tieneFoto: Boolean
)

data class NuevoRegistroDto(
    val fecha: String,
    val diaDelCiclo: Int,
    val estadoCristalizacion: String,
    val notas: String
)

data class EventoRemotoDto(
    val id: Long,
    val fecha: Int,
    val tipo: String,
    val nota: String?
)

data class NuevoEventoDto(
    val fecha: Int,
    val tipo: String,
    val nota: String
)

/**
 * Diario, fotos y calendario de la usuaria en el microservicio (AWS).
 * Cada petición lleva "Authorization: Bearer <token>", así el servidor sabe de quién son los datos.
 */
interface DatosApiService {

    @GET("api/registros")
    suspend fun listarRegistros(@Header("Authorization") auth: String): List<RegistroRemotoDto>

    @POST("api/registros")
    suspend fun crearRegistro(
        @Header("Authorization") auth: String,
        @Body registro: NuevoRegistroDto
    ): RegistroRemotoDto

    @Multipart
    @PUT("api/registros/{id}/foto")
    suspend fun subirFoto(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
        @Part foto: MultipartBody.Part
    ): Response<Unit>

    @Streaming
    @GET("api/registros/{id}/foto")
    suspend fun descargarFoto(
        @Header("Authorization") auth: String,
        @Path("id") id: Long
    ): ResponseBody

    @GET("api/eventos")
    suspend fun listarEventos(@Header("Authorization") auth: String): List<EventoRemotoDto>

    @POST("api/eventos")
    suspend fun crearEvento(
        @Header("Authorization") auth: String,
        @Body evento: NuevoEventoDto
    ): EventoRemotoDto

    @DELETE("api/eventos/{id}")
    suspend fun eliminarEvento(
        @Header("Authorization") auth: String,
        @Path("id") id: Long
    ): Response<Unit>
}
