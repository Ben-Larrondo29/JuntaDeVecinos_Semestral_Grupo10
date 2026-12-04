package com.example.juntavecinos.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.juntavecinos.ui.theme.MoradoOscuro
import com.example.juntavecinos.ui.theme.MoradoPrincipal
import com.example.juntavecinos.ui.theme.TopBarColor
import com.example.juntavecinos.util.Validaciones
import com.example.juntavecinos.viewmodel.ReservaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitudArriendo(
    navController: NavController,
    reservaViewModel: ReservaViewModel
) {
    val estado by reservaViewModel.estadoFormulario.collectAsState()
    val reservasExistentes by reservaViewModel.todasLasReservas.collectAsState(initial = emptyList())

    // Fechas que ya tienen una solicitud PENDIENTE o APROBADA (se bloquean en gris)
    val fechasOcupadas = remember(reservasExistentes) {
        reservasExistentes
            .filter {
                val est = it.estado.trim().uppercase()
                est != "RECHAZADA" && est != "CANCELADA"
            }
            .map { it.fecha.trim() }
            .toSet()
    }

    var errorNombre by remember { mutableStateOf<String?>(null) }
    var errorRut by remember { mutableStateOf<String?>(null) }
    var errorFecha by remember { mutableStateOf<String?>(null) }
    var errorHoras by remember { mutableStateOf<String?>(null) }
    var errorMotivo by remember { mutableStateOf<String?>(null) }
    var errorReglamento by remember { mutableStateOf<String?>(null) }

    var mostrarCalendario by remember { mutableStateOf(false) }

    val selectableDatesDisponibles = remember(fechasOcupadas) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val esHoyOFuturo = Validaciones.soloDiasPresentesOFuturos.isSelectableDate(utcTimeMillis)
                if (!esHoyOFuturo) return false

                val fechaTexto = Validaciones.millisAFechaTexto(utcTimeMillis).trim()
                return !fechasOcupadas.contains(fechaTexto)
            }

            override fun isSelectableYear(year: Int): Boolean {
                return Validaciones.soloDiasPresentesOFuturos.isSelectableYear(year)
            }
        }
    }

    val datePickerState = rememberDatePickerState(
        selectableDates = selectableDatesDisponibles
    )

    fun validarYGuardar() {
        errorNombre = when {
            estado.nombreVecino.isBlank() -> "Ingresa el nombre del vecino/a."
            estado.nombreVecino.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres."
            estado.nombreVecino.any { it.isDigit() } -> "El nombre no puede contener números."
            else -> null
        }

        errorRut = when {
            estado.rutVecino.isBlank() -> "Ingresa el RUT del solicitante."
            !Validaciones.esRutValido(estado.rutVecino) -> "El RUT ingresado no es válido (revisa el dígito verificador)."
            else -> null
        }

        errorFecha = when {
            estado.fecha.isBlank() -> "Selecciona una fecha en el calendario."
            !Validaciones.esFechaHoyOFutura(estado.fecha) -> "La fecha no puede ser anterior a hoy."
            fechasOcupadas.contains(estado.fecha.trim()) -> "Este día ya tiene una solicitud de arriendo activa."
            else -> null
        }

        errorHoras = when {
            estado.horaInicio.isBlank() || estado.horaFin.isBlank() -> "Completa la hora de inicio y término."
            else -> null
        }

        errorMotivo = when {
            estado.motivo.isBlank() -> "Indica el motivo del evento."
            estado.motivo.trim().length < 10 -> "Describe un poco más el motivo (mínimo 10 caracteres)."
            else -> null
        }

        errorReglamento = if (!estado.aceptaReglamento) {
            "Debes aceptar el reglamento de uso de la sede."
        } else {
            null
        }

        val formularioValido = listOf(
            errorNombre,
            errorRut,
            errorFecha,
            errorHoras,
            errorMotivo,
            errorReglamento
        ).all { it == null }

        if (formularioValido) {
            reservaViewModel.alCambiarRut(Validaciones.formatearRut(estado.rutVecino))
            reservaViewModel.guardarReserva {
                navController.popBackStack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopBarColor(
                titulo = "Solicitar Arriendo",
                mostrarVolver = true,
                alVolver = { navController.popBackStack() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Datos de la Solicitud",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MoradoOscuro
            )

            OutlinedTextField(
                value = estado.nombreVecino,
                onValueChange = {
                    reservaViewModel.alCambiarNombre(it)
                    errorNombre = null
                },
                label = { Text("Nombre del Vecino/a *") },
                isError = errorNombre != null,
                supportingText = { errorNombre?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.rutVecino,
                onValueChange = {
                    reservaViewModel.alCambiarRut(it)
                    errorRut = null
                },
                label = { Text("RUT *") },
                isError = errorRut != null,
                supportingText = { errorRut?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Campo de fecha con calendario (días anteriores a hoy y días ya reservados bloqueados en gris)
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = estado.fecha,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Fecha (DD/MM/AAAA) *") },
                    placeholder = { Text("Toca para seleccionar en el calendario") },
                    trailingIcon = {
                        IconButton(onClick = { mostrarCalendario = true }) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Seleccionar fecha",
                                tint = MoradoPrincipal
                            )
                        }
                    },
                    isError = errorFecha != null,
                    supportingText = { errorFecha?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { mostrarCalendario = true }
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = estado.horaInicio,
                        onValueChange = {
                            reservaViewModel.alCambiarHoraInicio(it)
                            errorHoras = null
                        },
                        label = { Text("Hora Inicio *") },
                        isError = errorHoras != null,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = estado.horaFin,
                        onValueChange = {
                            reservaViewModel.alCambiarHoraFin(it)
                            errorHoras = null
                        },
                        label = { Text("Hora Fin *") },
                        isError = errorHoras != null,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                errorHoras?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }
            }

            OutlinedTextField(
                value = estado.motivo,
                onValueChange = {
                    reservaViewModel.alCambiarMotivo(it)
                    errorMotivo = null
                },
                label = { Text("Motivo del evento *") },
                isError = errorMotivo != null,
                supportingText = { errorMotivo?.let { Text(it) } },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            reservaViewModel.alCambiarAceptaReglamento(!estado.aceptaReglamento)
                            errorReglamento = null
                        }
                ) {
                    Checkbox(
                        checked = estado.aceptaReglamento,
                        onCheckedChange = {
                            reservaViewModel.alCambiarAceptaReglamento(it)
                            errorReglamento = null
                        },
                        colors = CheckboxDefaults.colors(checkedColor = MoradoPrincipal)
                    )
                    Text(
                        text = "Acepto el reglamento de uso de la sede vecinal *",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                errorReglamento?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }

            estado.errorMensaje?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { validarYGuardar() },
                colors = ButtonDefaults.buttonColors(containerColor = MoradoPrincipal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Enviar Solicitud")
            }
        }

        if (mostrarCalendario) {
            DatePickerDialog(
                onDismissRequest = { mostrarCalendario = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                reservaViewModel.alCambiarFecha(Validaciones.millisAFechaTexto(millis))
                                errorFecha = null
                            }
                            mostrarCalendario = false
                        }
                    ) {
                        Text("Aceptar", color = MoradoPrincipal, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarCalendario = false }) {
                        Text("Cancelar", color = Color.DarkGray)
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}