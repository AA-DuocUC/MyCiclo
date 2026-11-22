package com.example.myciclo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myciclo.data.repository.EducacionRepository
import com.example.myciclo.data.room.FaqEntity
import com.example.myciclo.data.room.GuiaEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EducacionUiState(
    val guias: List<GuiaEntity> = emptyList(),
    val faqs: List<FaqEntity> = emptyList(),
    val cargando: Boolean = false,
    val sinConexion: Boolean = false
)

class EducacionViewModel(
    private val repositorio: EducacionRepository
) : ViewModel() {

    private val cargando = MutableStateFlow(false)
    private val sinConexion = MutableStateFlow(false)

    val uiState: StateFlow<EducacionUiState> = combine(
        repositorio.guias,
        repositorio.faqs,
        cargando,
        sinConexion
    ) { guias, faqs, estaCargando, estaSinConexion ->
        EducacionUiState(guias, faqs, estaCargando, estaSinConexion)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EducacionUiState())

    init {
        sincronizar()
    }

    fun sincronizar() {
        viewModelScope.launch {
            cargando.value = true
            val exito = repositorio.sincronizar()
            sinConexion.value = !exito
            cargando.value = false
        }
    }
}
