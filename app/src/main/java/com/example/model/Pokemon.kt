package com.example.pokeapi.model

data class PokemonListResponse(
    val results: List<Pokemon>
)

data class Pokemon(
    val name: String,
    val url: String,
    val imageUrl: String
)
