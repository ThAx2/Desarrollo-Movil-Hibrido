package com.example.miniproyecto02.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.miniproyecto02.data.Prioridad
import com.example.miniproyecto02.data.Tarea
import com.example.miniproyecto02.data.TareaDao
import com.example.miniproyecto02.domain.AppDatabase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Opciones del menú "Filtrar". */
enum class FiltroTareas(val etiqueta: String) {
    TODAS("Todas"),
    PENDIENTES("Pendientes"),
    COMPLETADAS("Completadas")
}

/** Opciones del menú "Ordenar por". */
enum class OrdenTareas(val etiqueta: String) {
    RECIENTES("Más recientes"),
    FECHA_LIMITE("Fecha límite"),
    PRIORIDAD("Prioridad"),
    TITULO("Título A-Z")
}

class TareaViewModel(application: Application) : AndroidViewModel(application) {

    private val dao: TareaDao = AppDatabase.getDatabase(application).tareaDao()

    private val _filtro = MutableStateFlow(FiltroTareas.TODAS)
    val filtro: StateFlow<FiltroTareas> = _filtro.asStateFlow()

    private val _orden = MutableStateFlow(OrdenTareas.RECIENTES)
    val orden: StateFlow<OrdenTareas> = _orden.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    // Mensajes para el Snackbar (canal con buffer para no perder avisos)
    private val canalMensajes = Channel<String>(Channel.BUFFERED)
    val mensajes = canalMensajes.receiveAsFlow()

    /** Lista reactiva de tareas ya filtrada y ordenada según el menú. */
    val tareas: StateFlow<List<Tarea>> = combine(
        dao.observarTodas(),
        _filtro,
        _orden,
        _busqueda
    ) { tareas, filtro, orden, texto ->
        aplicarFiltroYOrden(tareas, filtro, orden, texto)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val pendientes: StateFlow<Int> = dao.observarPendientes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val completadas: StateFlow<Int> = dao.observarCompletadas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    // ---------- Acciones del menú ----------

    fun setFiltro(filtro: FiltroTareas) {
        _filtro.value = filtro
    }

    fun setOrden(orden: OrdenTareas) {
        _orden.value = orden
    }

    fun setBusqueda(texto: String) {
        _busqueda.value = texto
    }

    // ---------- CRUD ----------

    fun insertar(titulo: String, descripcion: String, prioridad: Prioridad, fechaLimite: Long?) {
        val limpio = titulo.trim()
        if (limpio.isEmpty()) return
        viewModelScope.launch {
            dao.insertar(
                Tarea(
                    titulo = limpio,
                    descripcion = descripcion.trim(),
                    prioridad = prioridad,
                    fechaLimite = fechaLimite
                )
            )
            canalMensajes.send("Tarea creada")
        }
    }

    fun actualizar(
        tarea: Tarea,
        titulo: String,
        descripcion: String,
        prioridad: Prioridad,
        fechaLimite: Long?
    ) {
        val limpio = titulo.trim()
        if (limpio.isEmpty()) return
        viewModelScope.launch {
            dao.actualizar(
                tarea.copy(
                    titulo = limpio,
                    descripcion = descripcion.trim(),
                    prioridad = prioridad,
                    fechaLimite = fechaLimite
                )
            )
            canalMensajes.send("Tarea actualizada")
        }
    }

    fun alternarCompletada(tarea: Tarea) {
        viewModelScope.launch {
            val nuevoEstado = !tarea.completada
            dao.marcarCompletada(tarea.id, nuevoEstado)
            canalMensajes.send(
                if (nuevoEstado) "Tarea completada" else "Tarea marcada como pendiente"
            )
        }
    }

    fun eliminar(tarea: Tarea) {
        viewModelScope.launch {
            dao.eliminar(tarea)
            canalMensajes.send("Tarea eliminada")
        }
    }

    fun borrarCompletadas() {
        viewModelScope.launch {
            val eliminadas = dao.borrarCompletadas()
            canalMensajes.send(
                if (eliminadas == 0) "No hay tareas completadas"
                else "Se eliminaron $eliminadas tarea(s) completada(s)"
            )
        }
    }

    // ---------- Filtro + búsqueda + orden ----------

    private fun aplicarFiltroYOrden(
        tareas: List<Tarea>,
        filtro: FiltroTareas,
        orden: OrdenTareas,
        busqueda: String
    ): List<Tarea> {
        val texto = busqueda.trim()
        val filtradas = tareas
            .filter { tarea ->
                when (filtro) {
                    FiltroTareas.TODAS -> true
                    FiltroTareas.PENDIENTES -> !tarea.completada
                    FiltroTareas.COMPLETADAS -> tarea.completada
                }
            }
            .filter { tarea ->
                texto.isEmpty() ||
                    tarea.titulo.contains(texto, ignoreCase = true) ||
                    tarea.descripcion.contains(texto, ignoreCase = true)
            }

        return when (orden) {
            OrdenTareas.RECIENTES -> filtradas.sortedWith(
                compareBy<Tarea> { it.completada }.thenByDescending { it.fechaCreacion }
            )

            OrdenTareas.FECHA_LIMITE -> filtradas.sortedWith(
                compareBy<Tarea> { it.fechaLimite == null }
                    .thenBy { it.fechaLimite ?: Long.MAX_VALUE }
            )

            OrdenTareas.PRIORIDAD -> filtradas.sortedWith(
                compareBy<Tarea> { it.prioridad.ordinal }.thenByDescending { it.fechaCreacion }
            )

            OrdenTareas.TITULO -> filtradas.sortedBy { it.titulo.lowercase() }
        }
    }
}
