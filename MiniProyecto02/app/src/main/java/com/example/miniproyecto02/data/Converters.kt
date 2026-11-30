package com.example.miniproyecto02.data

import androidx.room.TypeConverter

/** Convierte el enum [Prioridad] a texto para poder persistirlo en SQLite. */
class Converters {

    @TypeConverter
    fun dePrioridad(prioridad: Prioridad): String = prioridad.name

    @TypeConverter
    fun aPrioridad(valor: String): Prioridad =
        runCatching { Prioridad.valueOf(valor) }.getOrDefault(Prioridad.MEDIA)
}
