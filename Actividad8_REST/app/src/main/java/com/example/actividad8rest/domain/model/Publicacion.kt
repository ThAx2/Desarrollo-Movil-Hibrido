package com.example.actividad8rest.domain.model

/**
 * Modelo de dominio de una publicación.
 * La miniatura es un campo derivado: se construye con el id del JSON
 * para demostrar el mapeo de un dato numérico hacia un recurso multimedia.
 */
data class Publicacion(
    val id: Int,
    val usuarioId: Int,
    val titulo: String,
    val cuerpo: String
) {
    val miniaturaUrl: String
        get() = "https://picsum.photos/seed/post-$id/400/240"
}
