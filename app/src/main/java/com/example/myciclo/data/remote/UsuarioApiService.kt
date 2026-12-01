package com.example.myciclo.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class CredencialesDto(
    val email: String,
    val password: String
)

data class UsuarioDto(
    val id: Long,
    val email: String,
    // Solo viene al registrarse o iniciar sesión: identifica a la usuaria en /api/registros y /api/eventos.
    val token: String? = null
)

/** CRUD de usuarios en el microservicio Spring Boot (base de datos en AWS). */
interface UsuarioApiService {

    @POST("api/usuarios")
    suspend fun registrarUsuario(@Body credenciales: CredencialesDto): Response<UsuarioDto>

    @POST("api/usuarios/login")
    suspend fun loginUsuario(@Body credenciales: CredencialesDto): Response<UsuarioDto>

    @GET("api/usuarios")
    suspend fun listarUsuarios(): List<UsuarioDto>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body credenciales: CredencialesDto
    ): Response<UsuarioDto>

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long): Response<Unit>
}
