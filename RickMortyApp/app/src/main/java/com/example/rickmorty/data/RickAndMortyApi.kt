package com.example.rickmorty.data

import retrofit2.http.GET
import retrofit2.http.Query

interface RickAndMortyApi {

    // GET /character?page=1&name=rick
    // suspend: Retrofit ejecuta la petición fuera del hilo principal.
    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("name") name: String? = null   // si es null, Retrofit omite el parámetro
    ): CharactersResponse
}
