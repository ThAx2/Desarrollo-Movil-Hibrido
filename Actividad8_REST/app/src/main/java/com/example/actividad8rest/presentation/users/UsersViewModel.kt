package com.example.actividad8rest.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.actividad8rest.core.mensajeAmigable
import com.example.actividad8rest.data.repository.JsonPlaceholderRepository
import com.example.actividad8rest.domain.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsersUiState(
    val cargando: Boolean = true,
    val usuarios: List<Usuario> = emptyList(),
    val error: String? = null,
    val busqueda: String = ""
) {
    val filtrados: List<Usuario>
        get() = if (busqueda.isBlank()) {
            usuarios
        } else {
            usuarios.filter {
                it.nombre.contains(busqueda, ignoreCase = true) ||
                    it.correo.contains(busqueda, ignoreCase = true) ||
                    it.direccion.ciudad.contains(busqueda, ignoreCase = true) ||
                    it.empresa.nombre.contains(busqueda, ignoreCase = true)
            }
        }
}

class UsersViewModel(
    private val repositorio: JsonPlaceholderRepository = JsonPlaceholderRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(UsersUiState())
    val estado: StateFlow<UsersUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    /** GET /users */
    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            runCatching { repositorio.usuarios() }
                .onSuccess { lista ->
                    _estado.update { it.copy(cargando = false, usuarios = lista) }
                }
                .onFailure { error ->
                    _estado.update { it.copy(cargando = false, error = error.mensajeAmigable()) }
                }
        }
    }

    fun setBusqueda(texto: String) {
        _estado.update { it.copy(busqueda = texto) }
    }
}
