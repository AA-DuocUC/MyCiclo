package com.example.myciclo.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myciclo.MyApplication
import com.example.myciclo.data.room.AppDatabase
import com.example.myciclo.utils.idDeUsuario

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(
                myApplication().container.usuarioRepository,
                myApplication().container.sesionRepository
            )
        }
        initializer {
            RegistroViewModel(
                myApplication().container.usuarioRepository
            )
        }
        initializer {
            val db = AppDatabase.getInstance(myApplication().applicationContext)
            val container = myApplication().container
            val email = container.sesionRepository.emailActual.value
            DiarioViewModel(
                db.registroDiarioDao(),
                usuarioIdActual = idDeUsuario(email),
                sincronizar = { container.sincronizacionRepository.sincronizar(email) }
            )
        }
        initializer {
            val db = AppDatabase.getInstance(myApplication().applicationContext)
            val container = myApplication().container
            val email = container.sesionRepository.emailActual.value
            CalendarioViewModel(
                db.eventoCicloDao(),
                db.registroDiarioDao(),
                usuarioIdActual = idDeUsuario(email),
                sincronizar = { container.sincronizacionRepository.sincronizar(email) }
            )
        }
        initializer {
            EducacionViewModel(
                myApplication().container.educacionRepository
            )
        }
    }

    val FactoryInvitado = viewModelFactory {
        initializer {
            val db = AppDatabase.getInstance(myApplication().applicationContext)
            DiarioViewModel(
                db.registroDiarioDao(),
                usuarioIdActual = ID_USUARIO_INVITADO
            )
        }
        initializer {
            val db = AppDatabase.getInstance(myApplication().applicationContext)
            CalendarioViewModel(
                db.eventoCicloDao(),
                db.registroDiarioDao(),
                usuarioIdActual = ID_USUARIO_INVITADO
            )
        }
    }
}

fun CreationExtras.myApplication(): MyApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyApplication)