package com.example.miniproyecto02.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TareaDao {

    // READ: Flow para que la UI se actualice automáticamente ante cualquier cambio
    @Query("SELECT * FROM tareas")
    fun observarTodas(): Flow<List<Tarea>>

    @Query("SELECT COUNT(*) FROM tareas WHERE completada = 0")
    fun observarPendientes(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tareas WHERE completada = 1")
    fun observarCompletadas(): Flow<Int>

    // CREATE
    @Insert
    suspend fun insertar(tarea: Tarea): Long

    // UPDATE
    @Update
    suspend fun actualizar(tarea: Tarea)

    @Query("UPDATE tareas SET completada = :completada WHERE id = :id")
    suspend fun marcarCompletada(id: Int, completada: Boolean)

    // DELETE
    @Delete
    suspend fun eliminar(tarea: Tarea)

    @Query("DELETE FROM tareas WHERE completada = 1")
    suspend fun borrarCompletadas(): Int
}
