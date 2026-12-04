package com.example.juntavecinos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.juntavecinos.network.LoginRequestApi
import com.example.juntavecinos.network.RetrofitClient
import com.example.juntavecinos.repository.AdminRepository
import com.example.juntavecinos.repository.VecinoRepository
import com.example.juntavecinos.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RolUsuario {
    NINGUNO,
    VECINO,
    ADMINISTRADOR
}

data class LoginUiState(
    val rolActivo: RolUsuario = RolUsuario.NINGUNO,
    val nombreVecino: String = "",
    val rutVecino: String = "",
    val errorMensaje: String? = null
)

@Suppress("UNUSED_PARAMETER")
class LoginViewModel(
    private val vecinoRepository: VecinoRepository,
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _estadoLogin = MutableStateFlow(LoginUiState())
    val estadoLogin: StateFlow<LoginUiState> = _estadoLogin.asStateFlow()

    fun limpiarError() {
        _estadoLogin.update { it.copy(errorMensaje = null) }
    }

    fun iniciarSesionVecino(
        rut: String,
        clave: String,
        alExito: () -> Unit
    ) {
        if (rut.isBlank()) {
            _estadoLogin.update { it.copy(errorMensaje = "Ingresa tu RUT para continuar.") }
            return
        }

        if (!Validaciones.esRutValido(rut)) {
            _estadoLogin.update {
                it.copy(errorMensaje = "El RUT ingresado no es válido (revisa los números y el dígito verificador).")
            }
            return
        }

        if (clave.isBlank()) {
            _estadoLogin.update { it.copy(errorMensaje = "Ingresa tu contraseña para continuar.") }
            return
        }

        viewModelScope.launch {
            try {
                // 1. Intentamos buscar al vecino en el backend Spring Boot
                val response = RetrofitClient.api.buscarVecino(rut.trim())

                if (response.isSuccessful && response.body() != null) {
                    val vecinoApi = response.body()!!
                    // Por ahora validamos clave por defecto "1234" (o contra Room si existe local)
                    val vecinoLocal = vecinoRepository.buscarVecinoEnSistema(rut)
                    val claveEsperada = vecinoLocal?.contrasena ?: "1234"

                    if (clave.trim() == claveEsperada) {
                        _estadoLogin.update {
                            it.copy(
                                rolActivo = RolUsuario.VECINO,
                                nombreVecino = vecinoApi.nombre,
                                rutVecino = vecinoApi.rut,
                                errorMensaje = null
                            )
                        }
                        alExito()
                    } else {
                        _estadoLogin.update {
                            it.copy(
                                rolActivo = RolUsuario.NINGUNO,
                                errorMensaje = "Contraseña incorrecta. Inténtalo nuevamente."
                            )
                        }
                    }
                } else if (response.code() == 404) {
                    _estadoLogin.update {
                        it.copy(
                            rolActivo = RolUsuario.NINGUNO,
                            errorMensaje = "Acceso denegado: este RUT no se encuentra registrado en la Población Zaror."
                        )
                    }
                } else {
                    _estadoLogin.update {
                        it.copy(errorMensaje = "Error del servidor (${response.code()}).")
                    }
                }
            } catch (e: Exception) {
                // Si el backend está apagado, intentamos con Room local
                val vecinoRegistrado = vecinoRepository.buscarVecinoEnSistema(rut)
                if (vecinoRegistrado != null && vecinoRegistrado.contrasena == clave.trim()) {
                    _estadoLogin.update {
                        it.copy(
                            rolActivo = RolUsuario.VECINO,
                            nombreVecino = vecinoRegistrado.nombre,
                            rutVecino = vecinoRegistrado.rut,
                            errorMensaje = null
                        )
                    }
                    alExito()
                } else {
                    _estadoLogin.update {
                        it.copy(errorMensaje = "Sin conexión con el servidor. Verifica que Spring Boot esté encendido.")
                    }
                }
            }
        }
    }

    fun iniciarSesionAdmin(
        usuario: String,
        clave: String,
        alExito: () -> Unit
    ) {
        if (usuario.isBlank() || clave.isBlank()) {
            _estadoLogin.update {
                it.copy(errorMensaje = "Completa usuario y contraseña de administrador.")
            }
            return
        }

        viewModelScope.launch {
            try {
                // Conectamos directo al POST /api/administradores/login de Spring Boot
                val response = RetrofitClient.api.loginAdmin(
                    LoginRequestApi(usuario = usuario.trim(), clave = clave.trim())
                )

                if (response.isSuccessful && response.body() != null) {
                    val admin = response.body()!!
                    _estadoLogin.update {
                        it.copy(
                            rolActivo = RolUsuario.ADMINISTRADOR,
                            nombreVecino = admin.nombreCompleto,
                            rutVecino = "",
                            errorMensaje = null
                        )
                    }
                    alExito()
                } else {
                    _estadoLogin.update {
                        it.copy(errorMensaje = "Credenciales de administrador incorrectas.")
                    }
                }
            } catch (e: Exception) {
                _estadoLogin.update {
                    it.copy(errorMensaje = "No se pudo conectar con el servidor (${e.localizedMessage}).")
                }
            }
        }
    }

    fun cerrarSesion() {
        _estadoLogin.value = LoginUiState()
    }
}