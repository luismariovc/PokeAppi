package com.example.pokeapi.network

import com.example.pokeapi.model.PokemonDetailResponse
import com.example.pokeapi.model.PokemonListResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface PokeApiService {

    // 📋 Lista de Pokémon
    @GET("pokemon?limit=151")
    suspend fun getPokemons(): PokemonListResponse

    // 🔍 Detalle de un Pokémon específico
    @GET("pokemon/{name}")
    suspend fun getPokemonDetail(@Path("name") name: String): PokemonDetailResponse
}
