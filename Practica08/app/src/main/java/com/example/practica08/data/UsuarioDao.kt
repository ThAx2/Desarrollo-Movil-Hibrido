package com.example.practica08.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    // READ: devuelve un Flow, así Compose se actualiza solo cuando cambian los datos
    @Query("SELECT * FROM usuarios ORDER BY id ASC")
    fun obtenerTodos(): Flow<List<Usuario>>

    // CREATE
    @Insert
    suspend fun insertar(usuario: Usuario)

    // UPDATE
    @Update
    suspend fun actualizar(usuario: Usuario)

    // DELETE (reto de la práctica)
    @Delete
    suspend fun eliminar(usuario: Usuario)
}