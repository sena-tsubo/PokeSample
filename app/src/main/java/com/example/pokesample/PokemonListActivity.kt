package com.example.pokesample

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pokesample.databinding.ActivityPokemonListBinding
import com.example.pokesample.network.PokeApiClient
import kotlinx.coroutines.launch

class PokemonListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPokemonListBinding

    private lateinit var pokeApiClient: PokeApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPokemonListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.listRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.rvPokemon.layoutManager = LinearLayoutManager(this)

        pokeApiClient = PokeApiClient()

        binding.btRetry.setOnClickListener {
            loadPokemonList()
        }

        loadPokemonList()
    }

    private fun loadPokemonList() {
        lifecycleScope.launch {
            binding.errorView.visibility = View.GONE

            val pokemonList = fetchListWithLoading()

            if (pokemonList == null) {
                binding.tvPlaceholder.visibility = View.GONE
                binding.errorView.visibility = View.VISIBLE
                return@launch
            }

            Log.d("PokemonListActivity", "取得件数: ${pokemonList.size}  先頭: ${pokemonList.firstOrNull()}")

            binding.tvPlaceholder.visibility = View.GONE
            binding.rvPokemon.adapter = PokemonAdapter(pokemonList) { pokemon ->
                openDetail(pokemon.id)
            }
        }
    }

    private fun openDetail(pokemonId: Int) {
        val intent = Intent(this, PokemonDetailActivity::class.java)
        intent.putExtra(PokemonDetailActivity.EXTRA_POKEMON_ID, pokemonId)
        startActivity(intent)
    }

    private suspend fun fetchListWithLoading(): List<PokemonSummary>? {
        binding.loadingOverlay.visibility = View.VISIBLE
        try {
            return pokeApiClient.fetchPokemonList()
        } finally {
            binding.loadingOverlay.visibility = View.GONE
        }
    }
}
