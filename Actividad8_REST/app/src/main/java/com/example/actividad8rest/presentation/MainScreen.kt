package com.example.actividad8rest.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.actividad8rest.core.aJsonLegible
import com.example.actividad8rest.core.comoJsonLegible
import com.example.actividad8rest.data.remote.HttpEvento
import com.example.actividad8rest.domain.mapper.aDto
import com.example.actividad8rest.domain.model.Publicacion
import com.example.actividad8rest.domain.model.Usuario
import com.example.actividad8rest.presentation.components.JsonDialog
import com.example.actividad8rest.presentation.diagnostics.DiagnosticoScreen
import com.example.actividad8rest.presentation.diagnostics.DiagnosticoViewModel
import com.example.actividad8rest.presentation.posts.PostDetailScreen
import com.example.actividad8rest.presentation.posts.PostFormDialog
import com.example.actividad8rest.presentation.posts.PostsScreen
import com.example.actividad8rest.presentation.posts.PostsViewModel
import com.example.actividad8rest.presentation.users.UsersScreen
import com.example.actividad8rest.presentation.users.UsersViewModel
import kotlinx.coroutines.flow.collect

private enum class Destino(val etiqueta: String, val icono: ImageVector) {
    PUBLICACIONES("Publicaciones", Icons.Default.Home),
    USUARIOS("Usuarios", Icons.Default.Person),
    HTTP("HTTP", Icons.Default.Build)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    postsViewModel: PostsViewModel = viewModel(),
    usersViewModel: UsersViewModel = viewModel(),
    diagnosticoViewModel: DiagnosticoViewModel = viewModel()
) {
    val estadoPosts by postsViewModel.estado.collectAsState()
    val estadoUsuarios by usersViewModel.estado.collectAsState()
    val eventos by diagnosticoViewModel.eventos.collectAsState()

    var destinoNombre by rememberSaveable { mutableStateOf(Destino.PUBLICACIONES.name) }
    val destino = Destino.valueOf(destinoNombre)

    var detalle by remember { mutableStateOf<Publicacion?>(null) }
    var formularioAbierto by remember { mutableStateOf(false) }
    var postEnEdicion by remember { mutableStateOf<Publicacion?>(null) }
    var postAEliminar by remember { mutableStateOf<Publicacion?>(null) }
    var mostrarAcercaDe by remember { mutableStateOf(false) }
    var jsonDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        postsViewModel.mensajes.collect { mensaje ->
            snackbar.showSnackbar(mensaje)
        }
    }

    val publicacionDetalle = detalle
    if (publicacionDetalle != null) {
        PostDetailScreen(
            publicacion = publicacionDetalle,
            onVolver = { detalle = null },
            onVerJson = {
                jsonDialog = "GET /posts/${publicacionDetalle.id}" to
                    publicacionDetalle.aDto().aJsonLegible()
            }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("REST Explorer")
                            Text(
                                text = "jsonplaceholder.typicode.com · ${destino.etiqueta}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                when (destino) {
                                    Destino.PUBLICACIONES -> postsViewModel.cargar()
                                    Destino.USUARIOS -> usersViewModel.cargar()
                                    Destino.HTTP -> Unit
                                }
                            }
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                        }
                        IconButton(onClick = { mostrarAcercaDe = true }) {
                            Icon(Icons.Default.Info, contentDescription = "Acerca de")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Destino.entries.forEach { opcion ->
                        NavigationBarItem(
                            selected = destino == opcion,
                            onClick = { destinoNombre = opcion.name },
                            icon = { Icon(opcion.icono, contentDescription = opcion.etiqueta) },
                            label = { Text(opcion.etiqueta) }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (destino == Destino.PUBLICACIONES) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            postEnEdicion = null
                            formularioAbierto = true
                        },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Nueva") }
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (destino) {
                    Destino.PUBLICACIONES -> PostsScreen(
                        estado = estadoPosts,
                        onBusqueda = postsViewModel::setBusqueda,
                        onRecargar = postsViewModel::cargar,
                        onAbrir = { detalle = it },
                        onVerJson = { publicacion ->
                            jsonDialog = "GET /posts/${publicacion.id}" to
                                publicacion.aDto().aJsonLegible()
                        },
                        onEditar = { publicacion ->
                            postEnEdicion = publicacion
                            formularioAbierto = true
                        },
                        onEliminar = { postAEliminar = it }
                    )

                    Destino.USUARIOS -> UsersScreen(
                        estado = estadoUsuarios,
                        onBusqueda = usersViewModel::setBusqueda,
                        onRecargar = usersViewModel::cargar,
                        onVerJson = { usuario -> jsonDialog = usuario.jsonParaMostrar() }
                    )

                    Destino.HTTP -> DiagnosticoScreen(
                        eventos = eventos,
                        onLimpiar = diagnosticoViewModel::limpiar,
                        onVerCuerpo = { evento -> jsonDialog = evento.jsonParaMostrar() }
                    )
                }
            }
        }
    }

    if (formularioAbierto) {
        PostFormDialog(
            publicacion = postEnEdicion,
            operando = estadoPosts.operando,
            onDismiss = {
                formularioAbierto = false
                postEnEdicion = null
            },
            onGuardar = { titulo, cuerpo ->
                val editando = postEnEdicion
                if (editando == null) {
                    postsViewModel.crear(titulo, cuerpo)
                } else {
                    postsViewModel.actualizar(editando, titulo, cuerpo)
                }
                formularioAbierto = false
                postEnEdicion = null
            }
        )
    }

    postAEliminar?.let { publicacion ->
        AlertDialog(
            onDismissRequest = { postAEliminar = null },
            title = { Text("Eliminar publicación") },
            text = {
                Text(
                    "Se enviará DELETE /posts/${publicacion.id}. " +
                        "En JSONPlaceholder la eliminación es simulada: el recurso se quita de la lista local."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        postsViewModel.eliminar(publicacion)
                        postAEliminar = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { postAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarAcercaDe) {
        AlertDialog(
            onDismissRequest = { mostrarAcercaDe = false },
            title = { Text("Arquitectura de la app") },
            text = {
                Text(
                    "REST Explorer consume la API pública JSONPlaceholder " +
                        "con arquitectura en capas:\n\n" +
                        "Compose → ViewModel → Repository → Retrofit/OkHttp → API REST\n\n" +
                        "Endpoints usados:\n" +
                        "• GET /posts\n" +
                        "• GET /posts/{id}/comments\n" +
                        "• POST /posts\n" +
                        "• PUT /posts/{id}\n" +
                        "• DELETE /posts/{id}\n" +
                        "• GET /users\n\n" +
                        "La pestaña HTTP muestra el método, el código de estado, el " +
                        "Content-Type, la duración y el cuerpo JSON de cada respuesta."
                )
            },
            confirmButton = {
                TextButton(onClick = { mostrarAcercaDe = false }) {
                    Text("Cerrar")
                }
            }
        )
    }

    jsonDialog?.let { (titulo, contenido) ->
        JsonDialog(
            titulo = titulo,
            json = contenido,
            onDismiss = { jsonDialog = null }
        )
    }
}

private fun Usuario.jsonParaMostrar(): Pair<String, String> =
    "GET /users/${id}" to aDto().aJsonLegible()

private fun HttpEvento.jsonParaMostrar(): Pair<String, String> {
    val contenido = buildString {
        if (cuerpoEnviado.isNotBlank()) {
            appendLine("// Cuerpo enviado")
            appendLine(cuerpoEnviado.comoJsonLegible())
            appendLine()
        }
        appendLine("// Respuesta ${codigo} ${mensaje}")
        append(cuerpoRespuesta.ifBlank { "(sin cuerpo)" })
    }
    return "$metodo $ruta" to contenido
}
