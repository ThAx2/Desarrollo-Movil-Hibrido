package com.example.actividad8rest.presentation.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.actividad8rest.core.HttpMonitor
import com.example.actividad8rest.core.mensajeAmigable
import com.example.actividad8rest.data.repository.JsonPlaceholderRepository
import com.example.actividad8rest.domain.model.Publicacion
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostsUiState(
    val cargando: Boolean = true,
    val publicaciones: List<Publicacion> = emptyList(),
    val error: String? = null,
    val busqueda: String = "",
    val operando: Boolean = false
) {
    val filtradas: List<Publicacion>
        get() = if (busqueda.isBlank()) {
            publicaciones
        } else {
            publicaciones.filter {
                it.titulo.contains(busqueda, ignoreCase = true) ||
                    it.cuerpo.contains(busqueda, ignoreCase = true)
            }
        }
}

class PostsViewModel(
    private val repositorio: JsonPlaceholderRepository = JsonPlaceholderRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(PostsUiState())
    val estado: StateFlow<PostsUiState> = _estado.asStateFlow()

    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes = _mensajes.receiveAsFlow()

    init {
        cargar()
    }

    /** GET /posts */
    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            runCatching { repositorio.publicaciones() }
                .onSuccess { lista ->
                    _estado.update { it.copy(cargando = false, publicaciones = lista) }
                }
                .onFailure { error ->
                    _estado.update { it.copy(cargando = false, error = error.mensajeAmigable()) }
                }
        }
    }

    fun setBusqueda(texto: String) {
        _estado.update { it.copy(busqueda = texto) }
    }

    /** POST /posts */
    fun crear(titulo: String, cuerpo: String) {
        viewModelScope.launch {
            _estado.update { it.copy(operando = true) }
            try {
                val nueva = repositorio.crearPublicacion(titulo, cuerpo)
                _estado.update {
                    it.copy(operando = false, publicaciones = listOf(nueva) + it.publicaciones)
                }
                avisar("Publicación creada")
            } catch (error: Exception) {
                _estado.update { it.copy(operando = false) }
                _mensajes.send(error.mensajeAmigable())
            }
        }
    }

    /** PUT /posts/{id} */
    fun actualizar(publicacion: Publicacion, titulo: String, cuerpo: String) {
        viewModelScope.launch {
            _estado.update { it.copy(operando = true) }
            try {
                val actualizada = repositorio.actualizarPublicacion(publicacion, titulo, cuerpo)
                _estado.update { estadoActual ->
                    estadoActual.copy(
                        operando = false,
                        publicaciones = estadoActual.publicaciones.map { actual ->
                            if (actual.id == actualizada.id) actualizada else actual
                        }
                    )
                }
                avisar("Publicación actualizada")
            } catch (error: Exception) {
                _estado.update { it.copy(operando = false) }
                _mensajes.send(error.mensajeAmigable())
            }
        }
    }

    /** DELETE /posts/{id} */
    fun eliminar(publicacion: Publicacion) {
        viewModelScope.launch {
            _estado.update { it.copy(operando = true) }
            try {
                repositorio.eliminarPublicacion(publicacion.id)
                _estado.update { estadoActual ->
                    estadoActual.copy(
                        operando = false,
                        publicaciones = estadoActual.publicaciones.filterNot {
                            it.id == publicacion.id
                        }
                    )
                }
                avisar("Publicación eliminada")
            } catch (error: Exception) {
                _estado.update { it.copy(operando = false) }
                _mensajes.send(error.mensajeAmigable())
            }
        }
    }

    /** Aviso con el código de estado real capturado por el interceptor. */
    private suspend fun avisar(accion: String) {
        val evento = HttpMonitor.ultimo()
        _mensajes.send(
            if (evento == null) {
                accion
            } else {
                "$accion · ${evento.metodo} ${evento.ruta} · ${evento.codigo} ${evento.mensaje} · ${evento.duracionMs} ms"
            }
        )
    }
}
