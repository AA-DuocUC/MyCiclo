package com.example.myciclo.ui

import com.example.myciclo.data.repository.SesionRepository
import com.example.myciclo.data.repository.UsuarioRepository
import com.example.myciclo.data.room.UsuarioDao
import com.example.myciclo.data.room.UsuarioEntity
import com.example.myciclo.ui.viewmodel.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** DAO falso: no hay ningún usuario guardado. */
private class FakeUsuarioDaoVacio : UsuarioDao {
    override suspend fun insertar(usuario: UsuarioEntity): Long = 1L
    override suspend fun obtenerPorEmail(email: String): UsuarioEntity? = null
    override suspend fun actualizarPassword(email: String, password: String) {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var sesion: SesionRepository
    private lateinit var vm: LoginViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        sesion = SesionRepository()
        vm = LoginViewModel(UsuarioRepository(FakeUsuarioDaoVacio()), sesion)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun camposVacios_muestranError() {
        vm.ingresar()

        assertEquals("Debe ingresar usuario y contraseña", vm.uiState.value.error)
    }

    @Test
    fun emailInvalido_muestraError() {
        vm.onUsuarioChange("no-es-un-email")
        vm.onPasswordChange("123456")
        vm.ingresar()

        assertEquals("El formato de email NO es válido", vm.uiState.value.error)
    }

    @Test
    fun passwordCorta_muestraError() {
        vm.onUsuarioChange("ana@correo.cl")
        vm.onPasswordChange("123")
        vm.ingresar()

        assertEquals("La contraseña debe tener al menos 6 caracteres.", vm.uiState.value.error)
    }

    @Test
    fun usuarioInexistente_muestraCredencialesIncorrectas() {
        vm.onUsuarioChange("ana@correo.cl")
        vm.onPasswordChange("123456")
        vm.ingresar()

        assertEquals("Usuario y/o Contraseña incorrectos", vm.uiState.value.error)
        assertNull(sesion.emailActual.value)
    }

    @Test
    fun cambiarCampos_actualizaElEstado() {
        vm.onUsuarioChange("ana@correo.cl")
        vm.onPasswordChange("abcdef")

        assertEquals("ana@correo.cl", vm.uiState.value.usuario)
        assertEquals("abcdef", vm.uiState.value.password)
    }
}
