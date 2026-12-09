package com.example.pokesample

data class PokemonListResponse(
    val count: Int,
    val results: List<NamedPokemon>
)

data class NamedPokemon(
    val name: String,
    val url: String
) {
    fun toSummary(): PokemonSummary? {
        val id = url.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: return null
        return PokemonSummary(id = id, name = name)
    }
}
