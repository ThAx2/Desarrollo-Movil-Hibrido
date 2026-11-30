package com.example.actividad8rest.presentation.posts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.actividad8rest.domain.model.Publicacion
import com.example.actividad8rest.presentation.components.ChipMetodo

/**
 * Formulario de alta/edición. Muestra explícitamente el método HTTP
 * y la ruta que se van a ejecutar.
 */
@Composable
fun PostFormDialog(
    publicacion: Publicacion?,
    operando: Boolean,
    onDismiss: () -> Unit,
    onGuardar: (titulo: String, cuerpo: String) -> Unit
) {
    var titulo by rememberSaveable(publicacion?.id) {
        mutableStateOf(publicacion?.titulo.orEmpty())
    }
    var cuerpo by rememberSaveable(publicacion?.id) {
        mutableStateOf(publicacion?.cuerpo.orEmpty())
    }
    var errorTitulo by rememberSaveable { mutableStateOf(false) }

    val esEdicion = publicacion != null
    val metodo = if (esEdicion) "PUT" else "POST"
    val ruta = if (esEdicion) "/posts/${publicacion?.id}" else "/posts"

    AlertDialog(
        onDismissRequest = { if (!operando) onDismiss() },
        title = { Text(if (esEdicion) "Editar publicación" else "Nueva publicación") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChipMetodo(metodo)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "https://jsonplaceholder.typicode.com$ruta",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = titulo,
                    onValueChange = {
                        titulo = it
                        errorTitulo = false
                    },
                    label = { Text("title") },
                    singleLine = true,
                    isError = errorTitulo,
                    supportingText = if (errorTitulo) {
                        { Text("El título es obligatorio") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = cuerpo,
                    onValueChange = { cuerpo = it },
                    label = { Text("body") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (titulo.isBlank()) {
                        errorTitulo = true
                    } else {
                        onGuardar(titulo, cuerpo)
                    }
                },
                enabled = !operando
            ) {
                if (operando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                }
                Text(if (esEdicion) "Enviar PUT" else "Enviar POST")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !operando) {
                Text("Cancelar")
            }
        }
    )
}
