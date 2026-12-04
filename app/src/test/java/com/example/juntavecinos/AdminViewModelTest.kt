package com.example.juntavecinos

import com.example.juntavecinos.model.Administrador
import com.example.juntavecinos.repository.AdminRepository
import com.example.juntavecinos.viewmodel.AdminViewModel
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: AdminRepository
    private lateinit var viewModel: AdminViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        every { repository.todosLosAdministradores } returns flowOf(emptyList())
        viewModel = AdminViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `actualizar campos actualiza el estado del formulario y limpia el error`() {
        viewModel.guardarAdministrador()
        assertEquals("Todos los campos son obligatorios.", viewModel.estadoFormulario.value.errorMensaje)

        viewModel.alCambiarUsuario("presidente")
        assertEquals("presidente", viewModel.estadoFormulario.value.usuario)
        assertNull(viewModel.estadoFormulario.value.errorMensaje)

        viewModel.alCambiarClave("123456")
        viewModel.alCambiarNombreCompleto("María González")
        viewModel.alCambiarCargo("Presidenta")

        val estado = viewModel.estadoFormulario.value
        assertEquals("123456", estado.clave)
        assertEquals("María González", estado.nombreCompleto)
        assertEquals("Presidenta", estado.cargo)
    }

    @Test
    fun `guardarAdministrador muestra error si falta alguno de los campos obligatorios`() = runTest {
        viewModel.alCambiarUsuario("tesorero")
        viewModel.alCambiarClave("clave123")
        viewModel.alCambiarNombreCompleto("Carlos Soto")
        // Cargo queda vacío

        viewModel.guardarAdministrador()
        advanceUntilIdle()

        assertEquals("Todos los campos son obligatorios.", viewModel.estadoFormulario.value.errorMensaje)
        coVerify(exactly = 0) { repository.insertarAdministrador(any()) }
    }

    @Test
    fun `guardarAdministrador inserta el administrador con espacios recortados y reinicia el formulario`() = runTest {
        viewModel.alCambiarUsuario("  secretario  ")
        viewModel.alCambiarClave("  secreta123  ")
        viewModel.alCambiarNombreCompleto("  Ana Torres  ")
        viewModel.alCambiarCargo("  Secretaria  ")

        viewModel.guardarAdministrador()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.insertarAdministrador(
                match {
                    it.usuario == "secretario" &&
                            it.clave == "secreta123" &&
                            it.nombreCompleto == "Ana Torres" &&
                            it.cargo == "Secretaria"
                }
            )
        }

        val estadoFinal = viewModel.estadoFormulario.value
        assertEquals("", estadoFinal.usuario)
        assertEquals("", estadoFinal.clave)
        assertEquals("", estadoFinal.nombreCompleto)
        assertEquals("", estadoFinal.cargo)
        assertNull(estadoFinal.errorMensaje)
    }

    @Test
    fun `eliminarAdministrador invoca el metodo correspondiente en el repositorio`() = runTest {
        val admin = Administrador(
            usuario = "vocal1",
            clave = "123",
            nombreCompleto = "Pedro Rojas",
            cargo = "Primer Director"
        )

        viewModel.eliminarAdministrador(admin)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.eliminarAdministrador(admin) }
    }
}