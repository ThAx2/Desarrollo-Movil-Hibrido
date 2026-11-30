package com.example.actividad8rest.presentation.users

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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.actividad8rest.domain.model.Usuario
import com.example.actividad8rest.presentation.components.CampoBusqueda
import com.example.actividad8rest.presentation.components.ChipMetodo
import com.example.actividad8rest.presentation.components.EstadoCargando
import com.example.actividad8rest.presentation.components.EstadoError

@Composable
fun UsersScreen(
    estado: UsersUiState,
    onBusqueda: (String) -> Unit,
    onRecargar: () -> Unit,
    onVerJson: (Usuario) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CampoBusqueda(
            valor = estado.busqueda,
            onValorChange = onBusqueda,
            placeholder = "Buscar por nombre, correo o ciudad",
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
                text = "/users",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${estado.filtrados.size} usuarios",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            estado.cargando -> EstadoCargando("GET /users en curso...")
            estado.error != null -> EstadoError(estado.error, onRecargar)
            estado.filtrados.isEmpty() -> SinUsuarios()
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(estado.filtrados, key = { it.id }) { usuario ->
                    UsuarioCard(usuario = usuario, onVerJson = { onVerJson(usuario) })
                }
            }
        }
    }
}

@Composable
private fun SinUsuarios() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Sin usuarios",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }
}
