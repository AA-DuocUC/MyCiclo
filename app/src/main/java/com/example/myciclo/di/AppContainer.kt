package com.example.myciclo.di

import android.content.Context
import com.example.myciclo.data.remote.RetrofitClient
import com.example.myciclo.data.repository.EducacionRepository
import com.example.myciclo.data.repository.SesionRepository
import com.example.myciclo.data.repository.SincronizacionRepository
import com.example.myciclo.data.repository.TokenStorePrefs
import com.example.myciclo.data.repository.UsuarioRepository
import com.example.myciclo.data.room.AppDatabase
import java.io.File

class AppContainer(context: Context) {
    private val database = AppDatabase.getInstance(context)
    private val tokens = TokenStorePrefs(context)

    val usuarioRepository = UsuarioRepository(database.usuarioDao(), RetrofitClient.usuarioApi, tokens)
    val sesionRepository = SesionRepository()
    val educacionRepository = EducacionRepository(RetrofitClient.api, database.educacionDao())

    // Diario, fotos y calendario de cada usuaria en el servidor de AWS.
    val sincronizacionRepository = SincronizacionRepository(
        RetrofitClient.datosApi,
        database.sincronizacionDao(),
        tokens,
        File(context.filesDir, "fotos")
    )
}
