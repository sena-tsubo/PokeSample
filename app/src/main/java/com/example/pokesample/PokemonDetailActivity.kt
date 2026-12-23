package com.example.pokesample

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import coil3.load
import com.example.pokecrysample.media.SoundPlayerManager
import com.example.pokesample.databinding.ActivityPokemonDetailBinding
import com.example.pokesample.model.AppDatabase
import com.example.pokesample.model.PartyMember
import com.example.pokesample.network.PokeApiClient
import kotlinx.coroutines.launch

class PokemonDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_POKEMON_ID = "extra_pokemon_id"
        const val PARTY_MAX = 6
    }

    private lateinit var binding: ActivityPokemonDetailBinding
    private lateinit var soundPlayerManager: SoundPlayerManager
    private lateinit var pokeApiClient: PokeApiClient
    private var currentCryUrl: String? = null

    private var currentPokemon: PokemonResponse? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPokemonDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.detailRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        soundPlayerManager = SoundPlayerManager(this) { }
        pokeApiClient = PokeApiClient()

        binding.btPlayApiCry.setOnClickListener {
            val cryUrl = currentCryUrl ?: return@setOnClickListener
            soundPlayerManager.playCry(cryUrl)
        }

        binding.btAddParty.setOnClickListener {
            val pokemon = currentPokemon ?: return@setOnClickListener
            addToParty(pokemon)
        }

        val pokemonId = intent.getIntExtra(EXTRA_POKEMON_ID, 0)
        if (pokemonId <= 0) {
            finish()
            return
        }

        lifecycleScope.launch {
            val pokemon = fetchPokemonWithLoading(pokemonId.toString())
            if (pokemon == null) {
                Toast.makeText(this@PokemonDetailActivity, R.string.error_pokemon_not_found, Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            Log.d("PokemonDetailActivity", "$pokemon")

            binding.ivPokemon.load(pokemon.sprites.frontDefault)
            binding.tvPokemonInfo.text = getString(R.string.format_pokemon_info, pokemon.id, pokemon.name)

            val cryUrl = pokemon.cries.latest
            currentCryUrl = if (cryUrl.isNullOrBlank()) null else cryUrl
            binding.btPlayApiCry.isEnabled = currentCryUrl != null

            currentPokemon = pokemon
            binding.btAddParty.isEnabled = true
        }
    }

    private fun addToParty(pokemon: PokemonResponse) {
        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(this@PokemonDetailActivity).partyDao()

            if (dao.count() >= PARTY_MAX) {
                Toast.makeText(
                    this@PokemonDetailActivity,
                    getString(R.string.party_full, PARTY_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            val member = PartyMember(
                pokemonId = pokemon.id,
                name = pokemon.name,
                type1 = pokemon.types.firstOrNull()?.type?.name ?: "unknown",
                type2 = pokemon.types.getOrNull(1)?.type?.name
            )

            val rowId = dao.insert(member)
            val messageResId = if (rowId == -1L) R.string.party_already else R.string.party_added
            Toast.makeText(
                this@PokemonDetailActivity,
                getString(messageResId, pokemon.name),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private suspend fun fetchPokemonWithLoading(query: String): PokemonResponse? {
        binding.loadingOverlay.visibility = View.VISIBLE
        try {
            return pokeApiClient.fetchPokemon(query)
        } finally {
            binding.loadingOverlay.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayerManager.releaseAll()
    }
}
