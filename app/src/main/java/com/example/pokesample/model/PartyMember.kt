package com.example.pokesample.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "party_members")
data class PartyMember(
    @PrimaryKey
    val pokemonId: Int,

    val name: String,

    val type1: String,
    val type2: String?,

    val nickname: String? = null,
    val memo: String? = null,

    val latitude: Double? = null,
    val longitude: Double? = null,
    val caughtAt: Long? = null
) {
    val types: List<String>
        get() = listOfNotNull(type1, type2)
}
