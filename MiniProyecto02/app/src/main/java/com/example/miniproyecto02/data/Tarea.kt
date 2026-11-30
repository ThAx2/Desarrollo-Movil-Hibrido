package com.example.miniproyecto02.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad principal del administrador de tareas.
 *
 * @param fechaLimite fecha límite en milisegundos (medianoche UTC) o `null` si no aplica.
 * @param fechaCreacion momento en que se registró la tarea, usado para ordenar.
 */
@Entity(tableName = "tareas")
data class Tarea(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val descripcion: String = "",
    val prioridad: Prioridad = Prioridad.MEDIA,
    val fechaLimite: Long? = null,
    val completada: Boolean = false,
    val fechaCreacion: Long = System.currentTimeMillis()
)
