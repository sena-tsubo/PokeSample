package com.example.pokesample.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PartyDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(member: PartyMember): Long

    @Delete
    suspend fun delete(member: PartyMember)

    @Query("SELECT * FROM party_members")
    fun getAll(): Flow<List<PartyMember>>

    @Query("SELECT COUNT(*) FROM party_members")
    suspend fun count(): Int
}
