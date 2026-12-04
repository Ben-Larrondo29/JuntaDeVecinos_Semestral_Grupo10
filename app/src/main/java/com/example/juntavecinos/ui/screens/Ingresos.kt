package com.example.juntavecinos.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.juntavecinos.ui.theme.MoradoFondoSuave
import com.example.juntavecinos.ui.theme.MoradoOscuro
import com.example.juntavecinos.ui.theme.MoradoPrincipal
import com.example.juntavecinos.ui.theme.TopBarColor
import com.example.juntavecinos.util.Validaciones
import com.example.juntavecinos.viewmodel.MovimientoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Ingresos(
    navController: NavController,
    movimientoViewModel: MovimientoViewModel
) {
    val estado by movimientoViewModel.estadoFormulario.collectAsState()
    val movimientos by movimientoViewModel.todosLosMovimientos.collectAsState(initial = emptyList())
    val totalIngresos by movimientoViewModel.totalIngresos.collectAsState(initial = 0.0)
    val totalGastos by movimientoViewModel.totalGastos.collectAsState(initial = 0.0)
    val saldo = (totalIngresos ?: 0.0) - (totalGastos ?: 0.0)

    var errorConcepto by remember { mutableStateOf<String?>(null) }
    var errorMonto by remember { mutableStateOf<String?>(null) }
    var errorFecha by remember { mutableStateOf<String?>(null) }
    var mostrarCalendario by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        selectableDates = Validaciones.soloDiasPresentesOFuturos
    )

    fun validarYRegistrar() {
        val montoNumerico = estado.monto.trim().toDoubleOrNull()

        errorConcepto = when {
            estado.concepto.isBlank() -> "Ingresa el concepto del movimiento."
            estado.concepto.trim().length < 4 -> "El concepto debe tener al menos 4 caracteres."
            else -> null
        }

        errorMonto = when {
            estado.monto.isBlank() -> "Ingresa un monto."
            montoNumerico == null || montoNumerico <= 0.0 -> "Ingresa un monto válido mayor a $0."
            else -> null
        }

        errorFecha = when {
            estado.fecha.isBlank() -> "Selecciona una fecha."
            !Validaciones.esFechaHoyOFutura(estado.fecha) -> "La fecha no puede ser anterior a hoy."
            else -> null
        }

        if (errorConcepto == null && errorMonto == null && errorFecha == null) {
            movimientoViewModel.guardarMovimiento {
                errorConcepto = null
                errorMonto = null
                errorFecha = null
            }
        }
    }

    Scaffold(
        topBar = {
            TopBarColor(
                titulo = "Tesorería",
                mostrarVolver = true,
                alVolver = { navController.popBackStack() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MoradoFondoSuave),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Balance Actual: $${saldo.toInt()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MoradoOscuro
                    )
                    Text("Ingresos: $${(totalIngresos ?: 0.0).toInt()}  |  Gastos: $${(totalGastos ?: 0.0).toInt()}")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = estado.tipo == "INGRESO",
                    onClick = { movimientoViewModel.alCambiarTipo("INGRESO") },
                    label = { Text("Ingreso (+)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MoradoPrincipal,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = estado.tipo == "GASTO",
                    onClick = { movimientoViewModel.alCambiarTipo("GASTO") },
                    label = { Text("Gasto (-)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MoradoPrincipal,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = estado.concepto,
                onValueChange = {
                    movimientoViewModel.alCambiarConcepto(it)
                    errorConcepto = null
                },
                label = { Text("Concepto *") },
                isError = errorConcepto != null,
                supportingText = { errorConcepto?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = estado.monto,
                    onValueChange = { soloDigitos ->
                        if (soloDigitos.all { it.isDigit() }) {
                            movimientoViewModel.alCambiarMonto(soloDigitos)
                            errorMonto = null
                        }
                    },
                    label = { Text("Monto ($) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorMonto != null,
                    supportingText = { errorMonto?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                // Campo de fecha con calendario (días anteriores a hoy bloqueados)
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = estado.fecha,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha *") },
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
            }

            Button(
                onClick = { validarYRegistrar() },
                colors = ButtonDefaults.buttonColors(containerColor = MoradoPrincipal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Registrar Movimiento")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(movimientos) { mov ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(mov.concepto, fontWeight = FontWeight.SemiBold, color = MoradoOscuro)
                                Text("${mov.tipo} • ${mov.fecha}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = "$${mov.monto.toInt()}",
                                fontWeight = FontWeight.Bold,
                                color = if (mov.tipo == "INGRESO") MoradoPrincipal else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        if (mostrarCalendario) {
            DatePickerDialog(
                onDismissRequest = { mostrarCalendario = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                movimientoViewModel.alCambiarFecha(Validaciones.millisAFechaTexto(millis))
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