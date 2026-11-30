package com.example.actividad8rest.core

import com.example.actividad8rest.data.remote.dto.CommentDto
import com.example.actividad8rest.data.remote.dto.PostDto
import com.example.actividad8rest.data.remote.dto.UserDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val jsonLegible = Json { prettyPrint = true }

/** Convierte cualquier texto JSON en una versión indentada para mostrarla en pantalla. */
fun String.comoJsonLegible(): String =
    runCatching { jsonLegible.parseToJsonElement(this).toString() }.getOrDefault(this)

fun PostDto.aJsonLegible(): String = jsonLegible.encodeToString(this)

fun UserDto.aJsonLegible(): String = jsonLegible.encodeToString(this)

fun CommentDto.aJsonLegible(): String = jsonLegible.encodeToString(this)
