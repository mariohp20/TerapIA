package com.pe.terapia.presentation.admin.horario

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pe.terapia.R
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsignarHorarioScreen(
    onVolver: () -> Unit,
    viewModel: AsignarHorarioViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val mensajeHorarioGenerado = stringResource(R.string.admin_horario_generado_exito)


    var expandedPsicologos by remember { mutableStateOf(false) }
    var expandedDias by remember { mutableStateOf(false) }
    var expandedHoraInicio by remember { mutableStateOf(false) }
    var expandedHoraFin by remember { mutableStateOf(false) }

    val diasSemana = stringArrayResource(R.array.dias_semana).toList()
    val horasDisponibles = (8..22).toList()

    LaunchedEffect(uiState.exito) {
        if (uiState.exito) {
            Toast.makeText(contexto, mensajeHorarioGenerado, Toast.LENGTH_LONG).show()
            onVolver()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.admin_horario_titulo)) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.accion_volver))
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.cargandoInicial) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(modifier = Modifier.height(16.dp))

            Text(stringResource(R.string.admin_horario_psicologo), style = MaterialTheme.typography.titleMedium)
            ExposedDropdownMenuBox(
                expanded = expandedPsicologos,
                onExpandedChange = { expandedPsicologos = !expandedPsicologos },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.psicologoSeleccionado?.let { "${it.nombres} ${it.apellidos}" }
                        ?: stringResource(R.string.admin_horario_elegir_psicologo),
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPsicologos) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedPsicologos,
                    onDismissRequest = { expandedPsicologos = false }
                ) {
                    uiState.psicologosActivos.forEach { psicologo ->
                        DropdownMenuItem(
                            text = { Text("${psicologo.nombres} ${psicologo.apellidos}") },
                            onClick = {
                                viewModel.seleccionarPsicologo(psicologo)
                                expandedPsicologos = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(stringResource(R.string.admin_horario_sedes_disponibles), style = MaterialTheme.typography.titleMedium)

            if (uiState.psicologoSeleccionado == null) {
                Text(
                    stringResource(R.string.admin_horario_seleccionar_psicologo_primero),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else {
                val sedesDelPsicologo = uiState.sedesDelPsicologo

                if (sedesDelPsicologo.isEmpty()) {
                    Text(
                        stringResource(R.string.admin_horario_psicologo_sin_sedes),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    sedesDelPsicologo.forEach { sede ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = uiState.sedesSeleccionadas.contains(sede.id),
                                onCheckedChange = { viewModel.toggleSede(sede.id) }
                            )
                            Text(text = sede.nombre)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(stringResource(R.string.admin_horario_dia_semana), style = MaterialTheme.typography.titleMedium)
            ExposedDropdownMenuBox(
                expanded = expandedDias,
                onExpandedChange = { expandedDias = !expandedDias },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                OutlinedTextField(
                    value = diasSemana[uiState.diaSeleccionado - 1],
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDias) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expandedDias, onDismissRequest = { expandedDias = false }) {
                    diasSemana.forEachIndexed { index, dia ->
                        DropdownMenuItem(
                            text = { Text(dia) },
                            onClick = {
                                viewModel.seleccionarDia(index + 1)
                                expandedDias = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(stringResource(R.string.admin_horario_rango_horas), style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {

                ExposedDropdownMenuBox(
                    expanded = expandedHoraInicio,
                    onExpandedChange = { expandedHoraInicio = !expandedHoraInicio },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = "${uiState.horaInicioSeleccionada}:00",
                        onValueChange = {},
                        label = { Text(stringResource(R.string.admin_horario_inicio)) },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedHoraInicio) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expandedHoraInicio, onDismissRequest = { expandedHoraInicio = false }) {
                        horasDisponibles.forEach { hora ->
                            DropdownMenuItem(
                                text = { Text("$hora:00") },
                                onClick = {
                                    viewModel.seleccionarHoraInicio(hora)
                                    expandedHoraInicio = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = expandedHoraFin,
                    onExpandedChange = { expandedHoraFin = !expandedHoraFin },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = "${uiState.horaFinSeleccionada}:00",
                        onValueChange = {},
                        label = { Text(stringResource(R.string.admin_horario_fin)) },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedHoraFin) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expandedHoraFin, onDismissRequest = { expandedHoraFin = false }) {
                        horasDisponibles.filter { it > uiState.horaInicioSeleccionada }.forEach { hora ->
                            DropdownMenuItem(
                                text = { Text("$hora:00") },
                                onClick = {
                                    viewModel.seleccionarHoraFin(hora)
                                    expandedHoraFin = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = viewModel::guardarHorario,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !uiState.guardando && uiState.psicologoSeleccionado != null && uiState.sedesSeleccionadas.isNotEmpty()
            ) {
                if (uiState.guardando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(stringResource(R.string.admin_horario_crear))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
