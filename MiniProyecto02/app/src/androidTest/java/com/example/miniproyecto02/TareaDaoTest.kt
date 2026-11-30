package com.example.miniproyecto02

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.miniproyecto02.data.Prioridad
import com.example.miniproyecto02.data.Tarea
import com.example.miniproyecto02.data.TareaDao
import com.example.miniproyecto02.domain.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba de integración de la capa Room usando una base de datos en memoria.
 */
@RunWith(AndroidJUnit4::class)
class TareaDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: TareaDao

    @Before
    fun crearBaseDeDatos() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = db.tareaDao()
    }

    @After
    fun cerrarBaseDeDatos() {
        db.close()
    }

    @Test
    fun insertarYRecuperarTareas() = runBlocking {
        dao.insertar(Tarea(titulo = "Comprar leche", prioridad = Prioridad.ALTA))
        dao.insertar(Tarea(titulo = "Estudiar Room", prioridad = Prioridad.MEDIA))

        val tareas = dao.observarTodas().first()

        assertEquals(2, tareas.size)
        assertEquals(2, dao.observarPendientes().first())
        assertEquals(0, dao.observarCompletadas().first())
    }

    @Test
    fun marcarCompletadaYBorrarCompletadas() = runBlocking {
        val id = dao.insertar(Tarea(titulo = "Tarea de prueba"))

        dao.marcarCompletada(id.toInt(), true)

        assertEquals(1, dao.observarCompletadas().first())
        assertEquals(0, dao.observarPendientes().first())

        val eliminadas = dao.borrarCompletadas()

        assertEquals(1, eliminadas)
        assertTrue(dao.observarTodas().first().isEmpty())
    }

    @Test
    fun actualizarYeliminarTarea() = runBlocking {
        val id = dao.insertar(Tarea(titulo = "Título original", prioridad = Prioridad.BAJA))
        val tarea = dao.observarTodas().first().first()

        dao.actualizar(
            tarea.copy(titulo = "Título actualizado", prioridad = Prioridad.ALTA)
        )

        val actualizada = dao.observarTodas().first().first()
        assertEquals(id.toInt(), actualizada.id)
        assertEquals("Título actualizado", actualizada.titulo)
        assertEquals(Prioridad.ALTA, actualizada.prioridad)

        dao.eliminar(actualizada)

        assertTrue(dao.observarTodas().first().isEmpty())
    }
}
