package com.example.miniproyecto02.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.miniproyecto02.data.Prioridad
import com.example.miniproyecto02.data.Tarea

/**
 * Diálogo reutilizable para crear o editar una tarea.
 * Si [tarea] es `null` se trata de un alta; en caso contrario, de una edición.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TareaFormDialog(
    tarea: Tarea?,
    onDismiss: () -> Unit,
    onGuardar: (titulo: String, descripcion: String, prioridad: Prioridad, fechaLimite: Long?) -> Unit
) {
    var titulo by rememberSaveable(tarea?.id) { mutableStateOf(tarea?.titulo.orEmpty()) }
    var descripcion by rememberSaveable(tarea?.id) { mutableStateOf(tarea?.descripcion.orEmpty()) }
    var prioridad by remember(tarea?.id) { mutableStateOf(tarea?.prioridad ?: Prioridad.MEDIA) }
    var fechaLimite by remember(tarea?.id) { mutableStateOf(tarea?.fechaLimite) }
    var errorTitulo by remember { mutableStateOf(false) }
    var mostrarCalendario by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (tarea == null) "Nueva tarea" else "Editar tarea") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = {
                        titulo = it
                        errorTitulo = false
                    },
                    label = { Text("Título") },
                    singleLine = true,
                    isError = errorTitulo,
                    supportingText = if (errorTitulo) {
                        { Text("El título es obligatorio") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción (opcional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Prioridad",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Prioridad.entries.forEach { opcion ->
                        FilterChip(
                            selected = prioridad == opcion,
                            onClick = { prioridad = opcion },
                            label = { Text(opcion.etiqueta) }
                        )
                    }
                }

                Text(
                    text = "Fecha límite",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { mostrarCalendario = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(fechaLimite?.let { formatearFecha(it) } ?: "Seleccionar fecha")
                    }
                    if (fechaLimite != null) {
                        TextButton(onClick = { fechaLimite = null }) {
                            Text("Quitar")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (titulo.isBlank()) {
                        errorTitulo = true
                    } else {
                        onGuardar(titulo, descripcion, prioridad, fechaLimite)
                    }
                }
            ) {
                Text(if (tarea == null) "Crear" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )

    if (mostrarCalendario) {
        val estadoFecha = rememberDatePickerState(initialSelectedDateMillis = fechaLimite)
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        fechaLimite = estadoFecha.selectedDateMillis
                        mostrarCalendario = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = estadoFecha)
        }
    }
}
