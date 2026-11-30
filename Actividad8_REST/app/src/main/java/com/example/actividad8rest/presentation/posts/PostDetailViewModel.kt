package com.example.actividad8rest.presentation.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.actividad8rest.core.mensajeAmigable
import com.example.actividad8rest.data.repository.JsonPlaceholderRepository
import com.example.actividad8rest.domain.model.Comentario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetalleUiState(
    val cargando: Boolean = true,
    val comentarios: List<Comentario> = emptyList(),
    val error: String? = null
)

class PostDetailViewModel(
    private val repositorio: JsonPlaceholderRepository = JsonPlaceholderRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(DetalleUiState())
    val estado: StateFlow<DetalleUiState> = _estado.asStateFlow()

    private var idCargado: Int? = null

    /** GET /posts/{id}/comments */
    fun cargar(publicacionId: Int) {
        if (idCargado == publicacionId) return
        idCargado = publicacionId
        consultar(publicacionId)
    }

    fun reintentar(publicacionId: Int) {
        idCargado = null
        cargar(publicacionId)
    }

    private fun consultar(publicacionId: Int) {
        viewModelScope.launch {
            _estado.value = DetalleUiState(cargando = true)
            runCatching { repositorio.comentarios(publicacionId) }
                .onSuccess { comentarios ->
                    _estado.value = DetalleUiState(cargando = false, comentarios = comentarios)
                }
                .onFailure { error ->
                    _estado.value = DetalleUiState(
                        cargando = false,
                        error = error.mensajeAmigable()
                    )
                }
        }
    }
}
