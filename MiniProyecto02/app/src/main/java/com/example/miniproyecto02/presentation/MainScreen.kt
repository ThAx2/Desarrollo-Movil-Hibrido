package com.example.miniproyecto02.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miniproyecto02.data.Tarea
import kotlinx.coroutines.flow.collect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: TareaViewModel = viewModel()) {

    val tareas by viewModel.tareas.collectAsState()
    val pendientes by viewModel.pendientes.collectAsState()
    val completadas by viewModel.completadas.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    val orden by viewModel.orden.collectAsState()
    val busqueda by viewModel.busqueda.collectAsState()

    var buscando by remember { mutableStateOf(false) }
    var menuAbierto by remember { mutableStateOf(false) }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var tareaEnEdicion by remember { mutableStateOf<Tarea?>(null) }
    var confirmarBorrarCompletadas by remember { mutableStateOf(false) }
    var mostrarAcercaDe by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (buscando) {
                        TextField(
                            value = busqueda,
                            onValueChange = viewModel::setBusqueda,
                            placeholder = { Text("Buscar tarea...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    } else {
                        Column {
                            Text(text = "Mis Tareas")
                            Text(
                                text = when (pendientes) {
                                    0 -> "Sin tareas pendientes"
                                    1 -> "1 tarea pendiente"
                                    else -> "$pendientes tareas pendientes"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (buscando) {
                        IconButton(
                            onClick = {
                                buscando = false
                                viewModel.setBusqueda("")
                            }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar búsqueda")
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            buscando = !buscando
                            if (!buscando) viewModel.setBusqueda("")
                        }
                    ) {
                        Icon(
                            imageVector = if (buscando) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Buscar"
                        )
                    }

                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Más opciones")
                        }
                        MenuOpciones(
                            expanded = menuAbierto,
                            onDismiss = { menuAbierto = false },
                            filtro = filtro,
                            orden = orden,
                            completadas = completadas,
                            onFiltro = viewModel::setFiltro,
                            onOrden = viewModel::setOrden,
                            onBorrarCompletadas = { confirmarBorrarCompletadas = true },
                            onAcercaDe = { mostrarAcercaDe = true }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    tareaEnEdicion = null
                    mostrarFormulario = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva tarea") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (tareas.isEmpty()) {
            EstadoVacio(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                filtro = filtro,
                busqueda = busqueda
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tareas, key = { it.id }) { tarea ->
                    TareaCard(
                        tarea = tarea,
                        onAlternarCompletada = { viewModel.alternarCompletada(tarea) },
                        onEditar = {
                            tareaEnEdicion = tarea
                            mostrarFormulario = true
                        },
                        onEliminar = { viewModel.eliminar(tarea) }
                    )
                }
            }
        }
    }

    if (mostrarFormulario) {
        TareaFormDialog(
            tarea = tareaEnEdicion,
            onDismiss = {
                mostrarFormulario = false
                tareaEnEdicion = null
            },
            onGuardar = { titulo, descripcion, prioridad, fechaLimite ->
                val editando = tareaEnEdicion
                if (editando == null) {
                    viewModel.insertar(titulo, descripcion, prioridad, fechaLimite)
                } else {
                    viewModel.actualizar(editando, titulo, descripcion, prioridad, fechaLimite)
                }
                mostrarFormulario = false
                tareaEnEdicion = null
            }
        )
    }

    if (confirmarBorrarCompletadas) {
        AlertDialog(
            onDismissRequest = { confirmarBorrarCompletadas = false },
            title = { Text("Borrar tareas completadas") },
            text = {
                Text(
                    if (completadas == 1) "¿Deseas eliminar la tarea completada?"
                    else "¿Deseas eliminar las $completadas tareas completadas? Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarBorrarCompletadas = false
                        viewModel.borrarCompletadas()
                    }
                ) {
                    Text("Borrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrarCompletadas = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarAcercaDe) {
        AlertDialog(
            onDismissRequest = { mostrarAcercaDe = false },
            title = { Text("Administrador de Tareas") },
            text = {
                Text(
                    "Miniproyecto 02\n\n" +
                        "Registra, edita, completa y elimina tareas almacenadas localmente.\n\n" +
                        "Tecnologías: Kotlin, Jetpack Compose (LazyColumn, TopAppBar y menús) " +
                        "y Room Database.\n\n" +
                        "Los datos se conservan en el dispositivo aunque cierres la aplicación."
                )
            },
            confirmButton = {
                TextButton(onClick = { mostrarAcercaDe = false }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

/** Menú desplegable de la ToolBar: filtros, orden y acciones de gestión. */
@Composable
private fun MenuOpciones(
    expanded: Boolean,
    onDismiss: () -> Unit,
    filtro: FiltroTareas,
    orden: OrdenTareas,
    completadas: Int,
    onFiltro: (FiltroTareas) -> Unit,
    onOrden: (OrdenTareas) -> Unit,
    onBorrarCompletadas: () -> Unit,
    onAcercaDe: () -> Unit
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        Text(
            text = "FILTRAR",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
        )
        FiltroTareas.entries.forEach { opcion ->
            DropdownMenuItem(
                text = { Text(opcion.etiqueta) },
                onClick = {
                    onFiltro(opcion)
                    onDismiss()
                },
                trailingIcon = {
                    if (filtro == opcion) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }

        HorizontalDivider()

        Text(
            text = "ORDENAR POR",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
        )
        OrdenTareas.entries.forEach { opcion ->
            DropdownMenuItem(
                text = { Text(opcion.etiqueta) },
                onClick = {
                    onOrden(opcion)
                    onDismiss()
                },
                trailingIcon = {
                    if (orden == opcion) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }

        HorizontalDivider()

        DropdownMenuItem(
            text = { Text("Borrar completadas") },
            onClick = {
                onBorrarCompletadas()
                onDismiss()
            },
            enabled = completadas > 0,
            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) }
        )
        DropdownMenuItem(
            text = { Text("Acerca de") },
            onClick = {
                onAcercaDe()
                onDismiss()
            },
            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) }
        )
    }
}

@Composable
private fun EstadoVacio(modifier: Modifier, filtro: FiltroTareas, busqueda: String) {
    val (titulo, mensaje) = when {
        busqueda.isNotBlank() -> "Sin resultados" to "No hay tareas que coincidan con \"$busqueda\"."
        filtro == FiltroTareas.COMPLETADAS -> "Aún no hay tareas completadas" to "Marca una tarea con la casilla para verla aquí."
        filtro == FiltroTareas.PENDIENTES -> "¡Todo al día!" to "No tienes tareas pendientes por ahora."
        else -> "Sin tareas" to "Pulsa \"Nueva tarea\" para registrar la primera."
    }

    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
