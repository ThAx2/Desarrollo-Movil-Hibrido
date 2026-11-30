package com.example.actividad8rest.presentation.posts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.actividad8rest.domain.model.Publicacion
import com.example.actividad8rest.presentation.components.CampoBusqueda
import com.example.actividad8rest.presentation.components.ChipMetodo
import com.example.actividad8rest.presentation.components.EstadoCargando
import com.example.actividad8rest.presentation.components.EstadoError

@Composable
fun PostsScreen(
    estado: PostsUiState,
    onBusqueda: (String) -> Unit,
    onRecargar: () -> Unit,
    onAbrir: (Publicacion) -> Unit,
    onVerJson: (Publicacion) -> Unit,
    onEditar: (Publicacion) -> Unit,
    onEliminar: (Publicacion) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CampoBusqueda(
            valor = estado.busqueda,
            onValorChange = onBusqueda,
            placeholder = "Buscar por título o contenido",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChipMetodo("GET")
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "/posts",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${estado.filtradas.size} resultados",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            estado.cargando -> EstadoCargando("GET /posts en curso...")
            estado.error != null -> EstadoError(estado.error, onRecargar)
            estado.filtradas.isEmpty() -> SinResultados(estado.busqueda)
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(estado.filtradas, key = { it.id }) { publicacion ->
                    PostCard(
                        publicacion = publicacion,
                        onAbrir = { onAbrir(publicacion) },
                        onVerJson = { onVerJson(publicacion) },
                        onEditar = { onEditar(publicacion) },
                        onEliminar = { onEliminar(publicacion) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SinResultados(busqueda: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (busqueda.isBlank()) "No hay publicaciones" else "Sin resultados",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (busqueda.isBlank()) {
                "La API no devolvió publicaciones."
            } else {
                "Ninguna publicación coincide con \"$busqueda\"."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
