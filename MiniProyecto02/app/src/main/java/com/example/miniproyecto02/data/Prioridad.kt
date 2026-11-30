package com.example.miniproyecto02.data

/**
 * Nivel de prioridad de una tarea.
 * Se guarda en Room como texto mediante [Converters].
 */
enum class Prioridad(val etiqueta: String) {
    ALTA("Alta"),
    MEDIA("Media"),
    BAJA("Baja")
}
