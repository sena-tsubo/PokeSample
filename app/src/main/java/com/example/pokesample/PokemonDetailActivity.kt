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
import com.example.pokesample.network.PokeApiClient
import kotlinx.coroutines.launch

class PokemonDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_POKEMON_ID = "extra_pokemon_id"
        //【パーティ追加】手順５--- パーティの上限 -----
        const val PARTY_MAX = 6
    }

    private lateinit var binding: ActivityPokemonDetailBinding
    private lateinit var soundPlayerManager: SoundPlayerManager
    private lateinit var pokeApiClient: PokeApiClient
    private var currentCryUrl: String? = null

    //【パーティ追加】手順５--- パーティへ入れるポケモン(読み込みが終わったところで入れる) -----
    // ★意図: ボタンを押すときにこのデータが必要なので、クラスの変数にしておく。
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

        //【パーティ追加】手順５--- 「パーティに入れる」を押したとき -----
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

    // ==========================================
    //【パーティ追加】手順５: ポケモンをパーティ(データベース)に入れる
    // ★意図: 流れは「何匹いるか数える → 6匹なら断る → 表に入れる → 結果を知らせる」。
    //   DAO の関数は suspend なので、launch(裏方の作業)の中で呼ぶ。
    // ==========================================
    private fun addToParty(pokemon: PokemonResponse) {
        lifecycleScope.launch {
            // ★意図: AppDatabase.getInstance(this) でデータベースを取り出し、.partyDao() で窓口(DAO)を受け取る。
            val dao = AppDatabase.getInstance(this@PokemonDetailActivity).partyDao()

            if (dao.count() >= PARTY_MAX) {
                Toast.makeText(
                    this@PokemonDetailActivity,
                    getString(R.string.party_full, PARTY_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            // ★意図: API の types(TypeSlot のリスト)から、タイプ名を type1・type2 に分ける。
            //   getOrNull(1) … 2つ目がないポケモンでは落ちずに null になる。
            val member = PartyMember(
                pokemonId = pokemon.id,
                name = pokemon.name,
                type1 = pokemon.types.firstOrNull()?.type?.name ?: "unknown",
                type2 = pokemon.types.getOrNull(1)?.type?.name
            )

            // ★意図: insert は、同じ図鑑番号がもうあるとき -1 を返す(入れない)。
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
