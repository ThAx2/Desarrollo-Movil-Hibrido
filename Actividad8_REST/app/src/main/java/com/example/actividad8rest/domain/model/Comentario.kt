package com.example.actividad8rest.domain.model

/** Comentario asociado a una publicación (recurso anidado /posts/{id}/comments). */
data class Comentario(
    val id: Int,
    val publicacionId: Int,
    val nombre: String,
    val correo: String,
    val cuerpo: String
)
