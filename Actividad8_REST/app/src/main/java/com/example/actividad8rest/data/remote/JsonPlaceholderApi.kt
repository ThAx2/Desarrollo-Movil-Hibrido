package com.example.actividad8rest.data.remote

import com.example.actividad8rest.data.remote.dto.CommentDto
import com.example.actividad8rest.data.remote.dto.PostDto
import com.example.actividad8rest.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Contrato REST con los endpoints públicos de JSONPlaceholder.
 * Cada función corresponde a un método HTTP y a una ruta concreta.
 */
interface JsonPlaceholderApi {

    // GET /posts -> 200 OK, arreglo JSON de publicaciones
    @GET("posts")
    suspend fun obtenerPosts(): List<PostDto>

    // GET /posts/{id} -> 200 OK u 404 Not Found
    @GET("posts/{id}")
    suspend fun obtenerPost(@Path("id") id: Int): PostDto

    // GET /posts/{id}/comments -> 200 OK, lista anidada de comentarios
    @GET("posts/{id}/comments")
    suspend fun obtenerComentarios(@Path("id") id: Int): List<CommentDto>

    // POST /posts -> 201 Created, devuelve el recurso creado con su id
    @POST("posts")
    suspend fun crearPost(@Body post: PostDto): PostDto

    // PUT /posts/{id} -> 200 OK, devuelve el recurso actualizado
    @PUT("posts/{id}")
    suspend fun actualizarPost(@Path("id") id: Int, @Body post: PostDto): PostDto

    // DELETE /posts/{id} -> 200 OK con cuerpo vacío
    @DELETE("posts/{id}")
    suspend fun eliminarPost(@Path("id") id: Int): Response<Unit>

    // GET /users -> 200 OK, arreglo con objetos anidados (address, company)
    @GET("users")
    suspend fun obtenerUsuarios(): List<UserDto>

    // GET /users/{id} -> 200 OK u 404 Not Found
    @GET("users/{id}")
    suspend fun obtenerUsuario(@Path("id") id: Int): UserDto
}
