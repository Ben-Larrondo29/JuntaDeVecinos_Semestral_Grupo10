package com.example.juntavecinos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.juntavecinos.model.Vecino
import com.example.juntavecinos.network.RetrofitClient
import com.example.juntavecinos.network.VecinoApi
import com.example.juntavecinos.repository.VecinoRepository
import com.example.juntavecinos.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VecinoViewModel(private val repository: VecinoRepository) : ViewModel() {

    private val _todosLosVecinos = MutableStateFlow<List<Vecino>>(emptyList())
    val todosLosVecinos: StateFlow<List<Vecino>> = _todosLosVecinos.asStateFlow()

    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda: StateFlow<String> = _textoBusqueda.asStateFlow()

    private val _errorFormulario = MutableStateFlow<String?>(null)
    val errorFormulario: StateFlow<String?> = _errorFormulario.asStateFlow()

    init {
        cargarVecinosDesdeApi()
    }

    fun cargarVecinosDesdeApi() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.listarVecinos()
                if (response.isSuccessful && response.body() != null) {
                    val listaApi = response.body()!!.map { apiVecino ->
                        Vecino(
                            rut = apiVecino.rut,
                            nombre = apiVecino.nombre
                        )
                    }
                    _todosLosVecinos.value = listaApi
                }
            } catch (e: Exception) {
                // Si el servidor está apagado, respaldamos con los datos locales de Room
                repository.todosLosVecinos.collect { listaLocal ->
                    _todosLosVecinos.value = listaLocal
                }
            }
        }
    }

    fun alCambiarBusqueda(valor: String) {
        _textoBusqueda.value = valor
    }

    fun limpiarErrorFormulario() {
        _errorFormulario.value = null
    }

    fun agregarVecino(
        rut: String,
        nombre: String,
        alGuardarExitoso: () -> Unit
    ) {
        val rutLimpio = rut.trim()
        val nombreLimpio = nombre.trim()

        when {
            nombreLimpio.isBlank() -> {
                _errorFormulario.value = "Ingresa el nombre completo del vecino."
                return
            }
            nombreLimpio.length < 3 -> {
                _errorFormulario.value = "El nombre debe tener al menos 3 caracteres."
                return
            }
            nombreLimpio.any { it.isDigit() } -> {
                _errorFormulario.value = "El nombre no puede contener números."
                return
            }
            rutLimpio.isBlank() -> {
                _errorFormulario.value = "Ingresa el RUT del vecino."
                return
            }
            !Validaciones.esRutValido(rutLimpio) -> {
                _errorFormulario.value = "El RUT no es válido. Revisa los números y el dígito verificador."
                return
            }
        }

        val rutFormateado = Validaciones.formatearRut(rutLimpio)

        viewModelScope.launch {
            try {
                // 1. Verificar si ya existe en el backend
                val existeResponse = RetrofitClient.api.buscarVecino(rutFormateado)
                if (existeResponse.isSuccessful) {
                    _errorFormulario.value = "Este RUT ya se encuentra registrado en el sistema."
                    return@launch
                }

                // 2. Guardar en el backend Spring Boot (POST /api/vecinos)
                val nuevoVecinoApi = VecinoApi(
                    rut = rutFormateado,
                    nombre = nombreLimpio,
                    direccion = "Población Zaror",
                    telefono = ""
                )
                val crearResponse = RetrofitClient.api.crearVecino(nuevoVecinoApi)

                if (crearResponse.isSuccessful) {
                    // También lo guardamos en Room local para que el login offline funcione
                    if (!repository.existeVecino(rutFormateado)) {
                        repository.insertarVecino(Vecino(rut = rutFormateado, nombre = nombreLimpio))
                    }
                    _errorFormulario.value = null
                    cargarVecinosDesdeApi()
                    alGuardarExitoso()
                } else {
                    _errorFormulario.value = "Error al guardar en el servidor (${crearResponse.code()})."
                }
            } catch (e: Exception) {
                _errorFormulario.value = "No hay conexión con el servidor Spring Boot."
            }
        }
    }

    fun eliminarVecino(vecino: Vecino) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.eliminarVecino(vecino.rut)
                if (response.isSuccessful) {
                    repository.eliminarVecino(vecino)
                    cargarVecinosDesdeApi()
                }
            } catch (e: Exception) {
                _errorFormulario.value = "No se pudo eliminar: sin conexión con el servidor."
            }
        }
    }
}