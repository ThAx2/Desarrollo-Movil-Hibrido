package com.example.actividad8rest.presentation.diagnostics

import androidx.lifecycle.ViewModel
import com.example.actividad8rest.core.HttpMonitor
import com.example.actividad8rest.data.remote.HttpEvento
import kotlinx.coroutines.flow.StateFlow

/**
 * Expone el historial HTTP que alimenta el interceptor de OkHttp.
 * No realiza peticiones propias: solo observa el tráfico de la app.
 */
class DiagnosticoViewModel : ViewModel() {

    val eventos: StateFlow<List<HttpEvento>> = HttpMonitor.eventos

    fun limpiar() {
        HttpMonitor.limpiar()
    }
}
