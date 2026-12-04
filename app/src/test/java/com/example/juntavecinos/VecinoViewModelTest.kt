package com.example.juntavecinos

import com.example.juntavecinos.repository.VecinoRepository
import com.example.juntavecinos.viewmodel.VecinoViewModel
import io.mockk.coEvery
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VecinoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: VecinoRepository
    private lateinit var viewModel: VecinoViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        every { repository.todosLosVecinos } returns flowOf(emptyList())
        viewModel = VecinoViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `agregarVecino muestra error si el nombre esta vacio`() = runTest {
        var guardado = false

        viewModel.agregarVecino(rut = "12.345.678-5", nombre = "   ") {
            guardado = true
        }

        assertEquals("Ingresa el nombre completo del vecino.", viewModel.errorFormulario.value)
        assertFalse(guardado)
        coVerify(exactly = 0) { repository.insertarVecino(any()) }
    }

    @Test
    fun `agregarVecino muestra error si el nombre contiene numeros`() = runTest {
        viewModel.agregarVecino(rut = "12.345.678-5", nombre = "Juan123") {}

        assertEquals("El nombre no puede contener números.", viewModel.errorFormulario.value)
        coVerify(exactly = 0) { repository.insertarVecino(any()) }
    }

    @Test
    fun `agregarVecino muestra error si el RUT es invalido`() = runTest {
        viewModel.agregarVecino(rut = "12.345.678-9", nombre = "Juan Pérez") {}

        assertFalse(viewModel.errorFormulario.value.isNullOrBlank())
        coVerify(exactly = 0) { repository.insertarVecino(any()) }
    }

    @Test
    fun `agregarVecino muestra error si el RUT ya existe en el sistema`() = runTest {
        coEvery { repository.existeVecino("12.345.678-5") } returns true

        viewModel.agregarVecino(rut = "12.345.678-5", nombre = "Juan Pérez") {}
        advanceUntilIdle()

        assertEquals("Este RUT ya se encuentra registrado en el sistema.", viewModel.errorFormulario.value)
        coVerify(exactly = 0) { repository.insertarVecino(any()) }
    }

    @Test
    fun `agregarVecino guarda correctamente y limpia errores cuando los datos son validos`() = runTest {
        coEvery { repository.existeVecino("12.345.678-5") } returns false
        var callbackEjecutado = false

        viewModel.agregarVecino(rut = "12345678-5", nombre = "Juan Pérez") {
            callbackEjecutado = true
        }
        advanceUntilIdle()

        assertNull(viewModel.errorFormulario.value)
        assertTrue(callbackEjecutado)
        coVerify(exactly = 1) {
            repository.insertarVecino(
                match { it.rut == "12.345.678-5" && it.nombre == "Juan Pérez" }
            )
        }
    }
}