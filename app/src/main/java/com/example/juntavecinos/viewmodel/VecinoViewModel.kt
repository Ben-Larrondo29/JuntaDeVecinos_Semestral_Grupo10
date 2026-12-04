package com.example.juntavecinos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.juntavecinos.model.Vecino
import com.example.juntavecinos.repository.VecinoRepository
import com.example.juntavecinos.util.Validaciones
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VecinoViewModel(private val repository: VecinoRepository) : ViewModel() {

    val todosLosVecinos: Flow<List<Vecino>> = repository.todosLosVecinos

    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda: StateFlow<String> = _textoBusqueda.asStateFlow()

    private val _errorFormulario = MutableStateFlow<String?>(null)
    val errorFormulario: StateFlow<String?> = _errorFormulario.asStateFlow()

    init {
        viewModelScope.launch {
            repository.asegurarPadronInicial()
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
            if (repository.existeVecino(rutFormateado)) {
                _errorFormulario.value = "Este RUT ya se encuentra registrado en el sistema."
            } else {
                repository.insertarVecino(
                    Vecino(rut = rutFormateado, nombre = nombreLimpio)
                )
                _errorFormulario.value = null
                alGuardarExitoso()
            }
        }
    }

    fun eliminarVecino(vecino: Vecino) {
        viewModelScope.launch {
            repository.eliminarVecino(vecino)
        }
    }
}