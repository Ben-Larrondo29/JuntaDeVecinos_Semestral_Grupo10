package com.example.juntavecinos.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.juntavecinos.viewmodel.AvisoViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CrearAvisoScreen(
    navController: NavController,
    avisoViewModel: AvisoViewModel
) {
    val estado by avisoViewModel.estadoFormulario.collectAsState()

    var errorTitulo by remember { mutableStateOf<String?>(null) }
    var errorFecha by remember { mutableStateOf<String?>(null) }
    var errorDescripcion by remember { mutableStateOf<String?>(null) }

    var mostrarCalendario by remember { mutableStateOf(false) }

    val categorias = listOf("Comunidad", "Reunión", "Operativo", "Seguridad")

    val datePickerState = rememberDatePickerState(
        selectableDates = Validaciones.soloDiasPresentesOFuturos
    )

    fun validarYPublicar() {
        errorTitulo = when {
            estado.titulo.isBlank() -> "Ingresa un título para el aviso."
            estado.titulo.trim().length < 5 -> "El título debe tener al menos 5 caracteres."
            else -> null
        }

        errorFecha = when {
            estado.fecha.isBlank() -> "Selecciona la fecha en el calendario."
            !Validaciones.esFechaHoyOFutura(estado.fecha) -> "La fecha no puede ser anterior a hoy."
            else -> null
        }

        errorDescripcion = when {
            estado.descripcion.isBlank() -> "Ingresa el detalle del comunicado."
            estado.descripcion.trim().length < 10 -> "La descripción debe tener al menos 10 caracteres."
            else -> null
        }

        if (errorTitulo == null && errorFecha == null && errorDescripcion == null) {
            avisoViewModel.guardarAviso {
                navController.popBackStack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopBarColor(
                titulo = "Publicar Nuevo Aviso",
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
                text = "Categoría del comunicado",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MoradoOscuro
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                categorias.forEach { item ->
                    FilterChip(
                        selected = estado.categoria == item,
                        onClick = { avisoViewModel.alCambiarCategoria(item) },
                        label = { Text(item) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MoradoPrincipal,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = estado.titulo,
                onValueChange = {
                    avisoViewModel.alCambiarTitulo(it)
                    errorTitulo = null
                },
                label = { Text("Título del aviso *") },
                isError = errorTitulo != null,
                supportingText = errorTitulo?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Campo de fecha con calendario (días anteriores a hoy bloqueados)
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = estado.fecha,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Fecha del evento o vigencia *") },
                    placeholder = { Text("Toca para seleccionar fecha") },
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
                    supportingText = errorFecha?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { mostrarCalendario = true }
                )
            }

            OutlinedTextField(
                value = estado.descripcion,
                onValueChange = {
                    avisoViewModel.alCambiarDescripcion(it)
                    errorDescripcion = null
                },
                label = { Text("Descripción del comunicado *") },
                isError = errorDescripcion != null,
                supportingText = errorDescripcion?.let { { Text(it) } },
                minLines = 4,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        avisoViewModel.alCambiarImportante(!estado.importante)
                    }
            ) {
                Checkbox(
                    checked = estado.importante,
                    onCheckedChange = avisoViewModel::alCambiarImportante,
                    colors = CheckboxDefaults.colors(checkedColor = MoradoPrincipal)
                )
                Text(
                    text = "Marcar como aviso importante / urgente",
                    style = MaterialTheme.typography.bodyMedium
                )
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
                onClick = { validarYPublicar() },
                colors = ButtonDefaults.buttonColors(containerColor = MoradoPrincipal),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Publicar Aviso",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        if (mostrarCalendario) {
            DatePickerDialog(
                onDismissRequest = { mostrarCalendario = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                avisoViewModel.alCambiarFecha(Validaciones.millisAFechaTexto(millis))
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