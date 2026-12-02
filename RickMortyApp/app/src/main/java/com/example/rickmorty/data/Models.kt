package com.example.rickmorty.data

// Modelos que reflejan el JSON de GET https://rickandmortyapi.com/api/character
// Los nombres de las propiedades coinciden con las claves del JSON, por eso Gson
// los asigna sin anotaciones.

data class CharactersResponse(
    val info: Info,
    val results: List<Character>
)

data class Info(
    val count: Int,
    val pages: Int,
    val next: String?,   // null en la última página
    val prev: String?    // null en la primera página
)

data class Character(
    val id: Int,
    val name: String,
    val status: String,      // "Alive", "Dead" o "unknown"
    val species: String,
    val type: String,
    val gender: String,
    val origin: NamedResource,
    val location: NamedResource,
    val image: String,       // URL de la imagen
    val episode: List<String>,
    val url: String,
    val created: String
)

data class NamedResource(
    val name: String,
    val url: String
)
