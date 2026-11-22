package com.example.myciclo.ui

import com.example.myciclo.data.room.RegistroDiarioDao
import com.example.myciclo.data.room.RegistroDiarioEntity
import com.example.myciclo.ui.viewmodel.DiarioViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeRegistroDao : RegistroDiarioDao {
    val registros = MutableStateFlow<List<RegistroDiarioEntity>>(emptyList())
    val insertados = mutableListOf<RegistroDiarioEntity>()
    var usuarioConsultado: Long? = null

    override fun obtenerRegistrosPorUsuario(usuarioId: Long): Flow<List<RegistroDiarioEntity>> {
        usuarioConsultado = usuarioId
        return registros
    }

    override suspend fun insertarRegistro(registro: RegistroDiarioEntity) {
        insertados.add(registro)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DiarioViewModelTest {

    private lateinit var dao: FakeRegistroDao

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = FakeRegistroDao()
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun registro(dia: Int, estado: String) = RegistroDiarioEntity(
        usuarioId = 1L,
        fecha = "0",
        diaDelCiclo = dia,
        estadoCristalizacion = estado
    )

    @Test
    fun sinRegistros_muestraSinDatos() {
        val vm = DiarioViewModel(dao, usuarioIdActual = 1L)

        assertEquals("Sin Datos", vm.uiState.value.estadoFertilidad)
        assertFalse(vm.uiState.value.enVentanaFertil)
    }

    @Test
    fun primerHelecho_activaVentanaFertil() {
        val vm = DiarioViewModel(dao, usuarioIdActual = 1L)
        dao.registros.value = listOf(registro(12, "Patrón de helechos"))

        val estado = vm.uiState.value
        assertTrue(estado.enVentanaFertil)
        assertEquals("VENTANA FÉRTIL ACTIVA (Día 1 de 8)", estado.estadoFertilidad)
        assertEquals(7, estado.diasRestantesVentana)
    }

    @Test
    fun ventanaFertil_cuentaLosDiasDesdeElPrimerHelecho() {
        val vm = DiarioViewModel(dao, usuarioIdActual = 1L)
        dao.registros.value = listOf(
            registro(10, "Sin helechos"),
            registro(12, "Patrón de helechos"),
            registro(14, "Patrón marcado (Pico Ovulación)")
        )

        val estado = vm.uiState.value
        assertTrue(estado.enVentanaFertil)
        assertEquals("VENTANA FÉRTIL ACTIVA (Día 3 de 8)", estado.estadoFertilidad)
        assertEquals(5, estado.diasRestantesVentana)
    }

    @Test
    fun sinHelechos_noActivaVentanaFertil() {
        val vm = DiarioViewModel(dao, usuarioIdActual = 1L)
        dao.registros.value = listOf(registro(10, "Sin helechos"))

        assertFalse(vm.uiState.value.enVentanaFertil)
        assertEquals("Sin helechos observados", vm.uiState.value.estadoFertilidad)
    }

    @Test
    fun pasadosOchoDias_laVentanaTermina() {
        val vm = DiarioViewModel(dao, usuarioIdActual = 1L)
        dao.registros.value = listOf(
            registro(10, "Patrón de helechos"),
            registro(19, "Patrón de helechos")
        )

        assertFalse(vm.uiState.value.enVentanaFertil)
        assertEquals("Fase Lútea / Post-Ovulatoria", vm.uiState.value.estadoFertilidad)
    }

    @Test
    fun primerosDiasDelCiclo_sonFaseMenstrual() {
        val vm = DiarioViewModel(dao, usuarioIdActual = 1L)
        dao.registros.value = listOf(registro(3, "Sin helechos"))

        assertEquals("Fase Menstrual (Día 3)", vm.uiState.value.estadoFertilidad)
    }

    @Test
    fun guardarRegistro_loGuardaConElUsuarioActual() {
        val vm = DiarioViewModel(dao, usuarioIdActual = 42L)

        vm.guardarNuevoRegistro(
            diaDelCiclo = 9,
            estadoSaliva = "Patrón de helechos",
            notas = "dolor leve",
            fotoPath = null
        )

        assertEquals(1, dao.insertados.size)
        val guardado = dao.insertados.first()
        assertEquals(42L, guardado.usuarioId)
        assertEquals(9, guardado.diaDelCiclo)
        assertEquals("Patrón de helechos", guardado.estadoCristalizacion)
        assertEquals("dolor leve", guardado.notas)
    }

    @Test
    fun cadaUsuario_consultaSusPropiosRegistros() {
        DiarioViewModel(dao, usuarioIdActual = 7L)

        assertEquals(7L, dao.usuarioConsultado)
    }
}
