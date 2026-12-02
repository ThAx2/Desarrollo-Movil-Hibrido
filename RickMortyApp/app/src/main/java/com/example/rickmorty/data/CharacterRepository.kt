package com.example.rickmorty.data

import retrofit2.HttpException

data class CharactersPage(
    val characters: List<Character>,
    val hasNext: Boolean
)

class CharacterRepository(private val api: RickAndMortyApi = ApiClient.api) {

    suspend fun getPage(page: Int, name: String): CharactersPage =
        try {
            val response = api.getCharacters(page = page, name = name.trim().ifEmpty { null })
            CharactersPage(response.results, hasNext = response.info.next != null)
        } catch (e: HttpException) {
            // La API responde 404 cuando la búsqueda no tiene resultados.
            if (e.code() == 404) CharactersPage(emptyList(), hasNext = false) else throw e
        }
}
