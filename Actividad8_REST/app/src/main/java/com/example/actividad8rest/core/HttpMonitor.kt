package com.example.actividad8rest.core

import com.example.actividad8rest.data.remote.HttpEvento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Historial en memoria de las peticiones HTTP realizadas por la app.
 * Lo alimenta [com.example.actividad8rest.data.remote.MonitoringInterceptor].
 */
object HttpMonitor {

    private const val MAX_EVENTOS = 60

    private val _eventos = MutableStateFlow<List<HttpEvento>>(emptyList())
    val eventos: StateFlow<List<HttpEvento>> = _eventos.asStateFlow()

    fun registrar(evento: HttpEvento) {
        _eventos.update { actuales -> (listOf(evento) + actuales).take(MAX_EVENTOS) }
    }

    fun limpiar() {
        _eventos.value = emptyList()
    }

    fun ultimo(): HttpEvento? = _eventos.value.firstOrNull()
}
