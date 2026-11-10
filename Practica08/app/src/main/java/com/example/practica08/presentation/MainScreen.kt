package com.example.practica08.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practica08.data.Usuario

@Composable
fun MainScreen(viewModel: UsuarioViewModel = viewModel()) {

    // Cada cambio en la base de datos redibuja la lista automáticamente
    val usuarios by viewModel.usuarios.collectAsState()

    var nuevoNombre by remember { mutableStateOf("") }
    var usuarioEnEdicion by remember { mutableStateOf<Usuario?>(null) }
    var nombreEditado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(top = 32.dp)
    ) {
        OutlinedTextField(
            value = nuevoNombre,
            onValueChange = { nuevoNombre = it },
            label = { Text("Nombre del usuario") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (nuevoNombre.isNotBlank()) {
                    viewModel.insertar(nuevoNombre)
                    nuevoNombre = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar Usuario")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Lista de Usuarios Registrados:",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(usuarios, key = { it.id }) { usuario ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ID: ${usuario.id} | Nombre: ${usuario.nombre}",
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            usuarioEnEdicion = usuario
                            nombreEditado = usuario.nombre
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar usuario")
                        }
                        IconButton(onClick = { viewModel.eliminar(usuario) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar usuario")
                        }
                    }
                }
            }
        }
    }

    // Diálogo de edición (UPDATE)
    usuarioEnEdicion?.let { usuario ->
        AlertDialog(
            onDismissRequest = { usuarioEnEdicion = null },
            title = { Text("Editar usuario") },
            text = {
                OutlinedTextField(
                    value = nombreEditado,
                    onValueChange = { nombreEditado = it },
                    label = { Text("Nombre") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.actualizar(usuario, nombreEditado)
                    usuarioEnEdicion = null
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { usuarioEnEdicion = null }) { Text("Cancelar") }
            }
        )
    }
}