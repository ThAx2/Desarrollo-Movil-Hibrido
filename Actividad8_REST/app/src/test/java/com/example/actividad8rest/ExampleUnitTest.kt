package com.example.actividad8rest

import com.example.actividad8rest.data.remote.dto.PostDto
import com.example.actividad8rest.domain.mapper.aDominio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Prueba unitaria local del mapeo JSON (DTO) -> modelo de dominio.
 * No realiza peticiones de red.
 */
class ExampleUnitTest {

    @Test
    fun elDtoSeMapeaAlModeloDeDominio() {
        val dto = PostDto(id = 7, userId = 3, title = "Hola", body = "Mundo")

        val publicacion = dto.aDominio()

        assertEquals(7, publicacion.id)
        assertEquals(3, publicacion.usuarioId)
        assertEquals("Hola", publicacion.titulo)
        assertEquals("Mundo", publicacion.cuerpo)
    }

    @Test
    fun elIdGeneraLaUrlDeLaMiniatura() {
        val publicacion = PostDto(id = 12).aDominio()

        assertTrue(publicacion.miniaturaUrl.contains("post-12"))
        assertTrue(publicacion.miniaturaUrl.startsWith("https://"))
    }
}
