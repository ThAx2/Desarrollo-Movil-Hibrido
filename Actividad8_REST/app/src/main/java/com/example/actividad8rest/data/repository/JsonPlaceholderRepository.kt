package com.example.actividad8rest.data.repository

import com.example.actividad8rest.data.remote.JsonPlaceholderApi
import com.example.actividad8rest.data.remote.RetrofitClient
import com.example.actividad8rest.data.remote.dto.PostDto
import com.example.actividad8rest.domain.mapper.aDominio
import com.example.actividad8rest.domain.mapper.aDto
import com.example.actividad8rest.domain.model.Comentario
import com.example.actividad8rest.domain.model.Publicacion
import com.example.actividad8rest.domain.model.Usuario

/**
 * Repositorio único: encapsula las llamadas HTTP y traduce DTO <-> dominio.
 * Los ViewModels nunca conocen Retrofit ni los DTO.
 */
class JsonPlaceholderRepository(
    private val api: JsonPlaceholderApi = RetrofitClient.api
) {

    suspend fun publicaciones(): List<Publicacion> =
        api.obtenerPosts().map { it.aDominio() }

    suspend fun comentarios(publicacionId: Int): List<Comentario> =
        api.obtenerComentarios(publicacionId).map { it.aDominio() }

    suspend fun usuarios(): List<Usuario> =
        api.obtenerUsuarios().map { it.aDominio() }

    suspend fun crearPublicacion(
        titulo: String,
        cuerpo: String,
        usuarioId: Int = 1
    ): Publicacion = api.crearPost(
        PostDto(userId = usuarioId, title = titulo, body = cuerpo)
    ).aDominio()

    suspend fun actualizarPublicacion(
        publicacion: Publicacion,
        titulo: String,
        cuerpo: String
    ): Publicacion = api.actualizarPost(
        id = publicacion.id,
        post = publicacion.copy(titulo = titulo, cuerpo = cuerpo).aDto()
    ).aDominio()

    suspend fun eliminarPublicacion(id: Int) {
        api.eliminarPost(id)
    }
}
