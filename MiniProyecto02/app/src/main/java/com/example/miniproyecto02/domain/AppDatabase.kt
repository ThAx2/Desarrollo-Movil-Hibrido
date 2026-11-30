package com.example.miniproyecto02.domain

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.miniproyecto02.data.Converters
import com.example.miniproyecto02.data.Tarea
import com.example.miniproyecto02.data.TareaDao

@Database(entities = [Tarea::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun tareaDao(): TareaDao

    companion object {
        private const val NOMBRE_BD = "tareas.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE_BD
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
