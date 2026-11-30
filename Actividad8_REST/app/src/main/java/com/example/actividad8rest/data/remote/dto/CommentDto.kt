package com.example.actividad8rest.data.remote.dto

import kotlinx.serialization.Serializable

/** Recurso /posts/{id}/comments: lista de objetos con campos de texto. */
@Serializable
data class CommentDto(
    val postId: Int = 0,
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val body: String = ""
)
