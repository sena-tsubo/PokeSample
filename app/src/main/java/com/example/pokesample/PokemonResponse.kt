package com.example.pokesample

import com.google.gson.annotations.SerializedName

data class PokemonResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val cries: Cries,
    val sprites: Sprites,
    val types: List<TypeSlot>
)

data class Cries(
    val latest: String?
)

data class Sprites(
    @SerializedName("front_default")
    val frontDefault: String?
)

data class TypeSlot(
    val type: TypeInfo
)

data class TypeInfo(
    val name: String
)
