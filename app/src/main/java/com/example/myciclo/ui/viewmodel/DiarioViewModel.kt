package com.example.myciclo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myciclo.data.room.RegistroDiarioDao
import com.example.myciclo.data.room.RegistroDiarioEntity
import com.example.myciclo.utils.esEstadoConHelechos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

const val ID_USUARIO_INVITADO = 0L

data class EstadoDiarioUI(
    val estadoFertilidad: String = "Fase folicular temprana",
    val mensajeDiagnostico: String = "Aún no se detecta patrón de helechos.",
    val colorAlertaHex: Long = 0xFF4CAF50,
    val diasRestantesVentana: Int = 0,
    val enVentanaFertil: Boolean = false,
    val registros: List<RegistroDiarioEntity> = emptyList()
)

class DiarioViewModel(
    private val registroDiarioDao: RegistroDiarioDao,
    private val usuarioIdActual: Long = 1L,
    // Sube y baja el diario con el servidor de AWS. null = modo invitado (solo en el teléfono).
    private val sincronizar: (suspend () -> Unit)? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(EstadoDiarioUI())
    val uiState: StateFlow<EstadoDiarioUI> = _uiState.asStateFlow()

    init {
        cargarYAnalizarRegistros()
        sincronizarConServidor()
    }

    /** Trae del servidor lo que falte (por ejemplo, al entrar desde otro celular) y sube lo pendiente. */
    fun sincronizarConServidor() {
        val accion = sincronizar ?: return
        viewModelScope.launch { accion() }
    }

    fun cargarYAnalizarRegistros() {
        viewModelScope.launch {
            registroDiarioDao.obtenerRegistrosPorUsuario(usuarioIdActual).collect { listaRegistros ->
                evaluarEstadoCiclo(listaRegistros)
            }
        }
    }

    fun guardarNuevoRegistro(
        diaDelCiclo: Int,
        estadoSaliva: String,
        notas: String,
        fotoPath: String? = null
    ) {
        viewModelScope.launch {
            val nuevoRegistro = RegistroDiarioEntity(
                usuarioId = usuarioIdActual,
                fecha = System.currentTimeMillis().toString(),
                diaDelCiclo = diaDelCiclo,
                estadoCristalizacion = estadoSaliva,
                fotoPath = fotoPath,
                notas = notas
            )
            registroDiarioDao.insertarRegistro(nuevoRegistro)
            sincronizar?.invoke() // Sube el registro y su foto a AWS (si hay conexión).
        }
    }

    private fun evaluarEstadoCiclo(registros: List<RegistroDiarioEntity>) {
        if (registros.isEmpty()) {
            _uiState.value = EstadoDiarioUI(
                estadoFertilidad = "Sin Datos",
                mensajeDiagnostico = "Registra tu primer análisis de saliva para comenzar el seguimiento dinámico.",
                colorAlertaHex = 0xFF757575,
                registros = emptyList()
            )
            return
        }

        val registrosOrdenados = registros.sortedByDescending { it.diaDelCiclo }
        val ultimoRegistro = registrosOrdenados.first()

        val registroPrimerHelecho = registrosOrdenados.lastOrNull {
            esEstadoConHelechos(it.estadoCristalizacion)
        }

        if (registroPrimerHelecho != null) {
            val diaInicioHelecho = registroPrimerHelecho.diaDelCiclo
            val diaActual = ultimoRegistro.diaDelCiclo
            val diasTranscurridos = diaActual - diaInicioHelecho

            if (diasTranscurridos in 0..7) {
                val diaVentana = diasTranscurridos + 1
                val diasRestantes = 8 - diaVentana

                _uiState.value = EstadoDiarioUI(
                    estadoFertilidad = "VENTANA FÉRTIL ACTIVA (Día $diaVentana de 8)",
                    mensajeDiagnostico = "Se detectó patrón de helechos: estás en tu ventana fértil. Te quedan $diasRestantes días de seguimiento.",
                    colorAlertaHex = 0xFFE91E63,
                    diasRestantesVentana = diasRestantes,
                    enVentanaFertil = true,
                    registros = registros
                )
                return
            }
        }

        when {
            ultimoRegistro.diaDelCiclo in 1..5 -> {
                _uiState.value = EstadoDiarioUI(
                    estadoFertilidad = "Fase Menstrual (Día ${ultimoRegistro.diaDelCiclo})",
                    mensajeDiagnostico = "Periodo de sangrado. Niveles bajos de estrógeno; habitualmente no se observan helechos.",
                    colorAlertaHex = 0xFF2196F3,
                    registros = registros
                )
            }
            ultimoRegistro.estadoCristalizacion.contains("Sin helechos", ignoreCase = true) -> {
                _uiState.value = EstadoDiarioUI(
                    estadoFertilidad = "Sin helechos observados",
                    mensajeDiagnostico = "Saliva con estructura amorfa o puntos. EVA no es un método anticonceptivo.",
                    colorAlertaHex = 0xFF4CAF50,
                    registros = registros
                )
            }
            else -> {
                _uiState.value = EstadoDiarioUI(
                    estadoFertilidad = "Fase Lútea / Post-Ovulatoria",
                    mensajeDiagnostico = "El seguimiento de la ventana fértil de este ciclo finalizó. EVA no es un método anticonceptivo.",
                    colorAlertaHex = 0xFF9C27B0,
                    registros = registros
                )
            }
        }
    }
}