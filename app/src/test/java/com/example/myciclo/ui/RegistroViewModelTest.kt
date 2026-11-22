package com.example.myciclo.ui

import com.example.myciclo.data.repository.UsuarioRepository
import com.example.myciclo.data.room.UsuarioDao
import com.example.myciclo.data.room.UsuarioEntity
import com.example.myciclo.ui.viewmodel.RegistroViewModel
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private class FakeUsuarioDao : UsuarioDao {
    override suspend fun insertar(usuario: UsuarioEntity): Long = 1L
    override suspend fun obtenerPorEmail(email: String): UsuarioEntity? = null
    override suspend fun actualizarPassword(email: String, password: String) {}
}

class RegistroViewModelTest {

    private lateinit var vm: RegistroViewModel

    @Before
    fun preparar() {
        vm = RegistroViewModel(UsuarioRepository(FakeUsuarioDao()))
    }

    @Test
    fun camposVacios_muestranError() {
        vm.registrar()

        assertEquals("Todos los campos son obligatorios", vm.uiState.error)
    }

    @Test
    fun emailInvalido_muestraError() {
        vm.onEmailChange("correo-malo")
        vm.onPasswordChange("123456")
        vm.onConfirmPasswordChange("123456")
        vm.registrar()

        assertEquals("El formato de email NO es válido", vm.uiState.error)
    }

    @Test
    fun passwordCorta_muestraError() {
        vm.onEmailChange("ana@correo.cl")
        vm.onPasswordChange("123")
        vm.onConfirmPasswordChange("123")
        vm.registrar()

        assertEquals("La contraseña debe tener al menos 6 caracteres", vm.uiState.error)
    }

    @Test
    fun passwordsDistintas_muestranError() {
        vm.onEmailChange("ana@correo.cl")
        vm.onPasswordChange("123456")
        vm.onConfirmPasswordChange("654321")
        vm.registrar()

        assertEquals("Las contraseñas no coinciden", vm.uiState.error)
    }
}
