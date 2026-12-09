package com.example.pokesample.network

import android.util.Log
import com.example.pokesample.PokemonListResponse
import com.example.pokesample.PokemonResponse
import com.example.pokesample.PokemonSummary
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class PokeApiClient{
    private val httpClient = OkHttpClient()
    private val gson = Gson()

    suspend fun fetchPokemon(query: String) : PokemonResponse? {
        return withContext(Dispatchers.IO) {
            try {
                val url = "https://pokeapi.co/api/v2/pokemon/$query"
                val request = Request.Builder().url(url).build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        Log.e("PokeApiClient", "APIエラー: HTTPステータス ${response.code}")
                        return@withContext null
                    }
                    
                    val result = response.body?.string() ?: return@withContext null
                    gson.fromJson(result, PokemonResponse::class.java)
                }
            } catch (e: Exception){
                Log.e("PokeApiClient" , "通信エラー");
                null
            } as PokemonResponse?
        }
    }

    suspend fun fetchPokemonList(limit: Int = 151, offset: Int = 0): List<PokemonSummary>? {
        return withContext(Dispatchers.IO) {
            try {
                val url = "https://pokeapi.co/api/v2/pokemon?limit=$limit&offset=$offset"
                val request = Request.Builder().url(url).build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        Log.e("PokeApiClient", "一覧APIエラー: HTTPステータス ${response.code}")
                        return@withContext null
                    }

                    val json = response.body.string()
                    val listResponse = gson.fromJson(json, PokemonListResponse::class.java)
                    listResponse.results.mapNotNull { it.toSummary() }
                }
            } catch (e: Exception) {
                Log.e("PokeApiClient", "一覧の通信エラー", e)
                null
            }
        }
    }
}
