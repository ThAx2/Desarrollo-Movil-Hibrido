package com.example.practica08.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica08.data.Usuario
import com.example.practica08.domain.AppDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UsuarioViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).usuarioDao()

    // El Flow de Room se convierte en StateFlow para que Compose lo observe
    val usuarios: StateFlow<List<Usuario>> = dao.obtenerTodos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun insertar(nombre: String) {
        if (nombre.isBlank()) return
        viewModelScope.launch {
            dao.insertar(Usuario(nombre = nombre.trim()))
        }
    }

    fun actualizar(usuario: Usuario, nuevoNombre: String) {
        if (nuevoNombre.isBlank()) return
        viewModelScope.launch {
            dao.actualizar(usuario.copy(nombre = nuevoNombre.trim()))
        }
    }

    fun eliminar(usuario: Usuario) {
        viewModelScope.launch {
            dao.eliminar(usuario)
        }
    }
}