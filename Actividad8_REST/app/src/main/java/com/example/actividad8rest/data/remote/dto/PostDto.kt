package com.example.actividad8rest.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Recurso /posts de JSONPlaceholder.
 * Tipos: id y userId son enteros, title y body son cadenas.
 */
@Serializable
data class PostDto(
    val id: Int = 0,
    val userId: Int = 0,
    val title: String = "",
    val body: String = ""
)
