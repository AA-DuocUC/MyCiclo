package com.example.myciclo.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Servidor Spring Boot en AWS EC2 (IP elástica).
    // Para probar con el backend en tu PC desde el emulador, usa "http://10.0.2.2:8080/"
    const val BASE_URL = "http://3.210.11.39:8080/"

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: ApiService by lazy { retrofit.create(ApiService::class.java) }

    val usuarioApi: UsuarioApiService by lazy { retrofit.create(UsuarioApiService::class.java) }

    // Las fotos pesan más: este cliente espera más tiempo antes de rendirse.
    private val okHttpDatos = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val datosApi: DatosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpDatos)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DatosApiService::class.java)
    }
}
