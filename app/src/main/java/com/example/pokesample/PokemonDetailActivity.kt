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

// ==========================================
//【詳細画面】手順１: ポケモン詳細画面
// ★意図: ホーム画面から「番号」を受け取って、そのポケモンの画像・番号と名前・鳴き声を見せる。
//   番号は Intent に付けて渡してもらう(Intent = 依頼書。番号はそこに書き込むメモ)。
// ==========================================
class PokemonDetailActivity : AppCompatActivity() {

    // ★意図: companion object の中の値は「PokemonDetailActivity.EXTRA_POKEMON_ID」と、クラスの名前から呼べる。
    //   番号を渡す側(ホーム画面)と受け取る側(この画面)で、同じ名前(キー)を使うために1か所で決めておく。
    companion object {
        const val EXTRA_POKEMON_ID = "extra_pokemon_id"
    }

    private lateinit var binding: ActivityPokemonDetailBinding
    private lateinit var soundPlayerManager: SoundPlayerManager
    private lateinit var pokeApiClient: PokeApiClient
    private var currentCryUrl: String? = null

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

        // ★意図: 左上の「←」で、この画面を閉じてホーム画面に戻る(トランプの山の一番上を取る)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // ★意図: この画面では鳴き声だけを使う(BGM は設定画面が担当)。BGM の状態は使わないので {} (何もしない)を渡す
        soundPlayerManager = SoundPlayerManager(this) { }
        pokeApiClient = PokeApiClient()

        binding.btPlayApiCry.setOnClickListener {
            val cryUrl = currentCryUrl ?: return@setOnClickListener
            soundPlayerManager.playCry(cryUrl)
        }

        //【詳細画面】手順１--- Intent から番号を受け取る -----
        // ★意図: getIntExtra(キー, 見つからないときの値)。番号が渡されていなければ 0 になる。
        //   番号がないと何も表示できないので、その場合は画面を閉じる。
        val pokemonId = intent.getIntExtra(EXTRA_POKEMON_ID, 0)
        if (pokemonId <= 0) {
            finish()
            return
        }

        lifecycleScope.launch {
            val pokemon = fetchPokemonWithLoading(pokemonId.toString())
            if (pokemon == null) {
                // ★意図: 見つからなかったときは知らせてから閉じ、ホーム画面に戻す
                Toast.makeText(this@PokemonDetailActivity, R.string.error_pokemon_not_found, Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            Log.d("PokemonDetailActivity", "$pokemon")

            //【画像表示】手順１--- 画像のURLを Coil に渡して表示する -----
            // ★意図: pokemon(PokemonResponse) → sprites(Sprites) → frontDefault(画像のURL) の順にたどる。
            //   load() は Coil というライブラリの関数。
            //   「URLから画像をダウンロード → ImageView に表示」までを全部やってくれる。
            binding.ivPokemon.load(pokemon.sprites.frontDefault)
            binding.tvPokemonInfo.text = getString(R.string.format_pokemon_info, pokemon.id, pokemon.name)

            val cryUrl = pokemon.cries.latest
            currentCryUrl = if (cryUrl.isNullOrBlank()) null else cryUrl
            binding.btPlayApiCry.isEnabled = currentCryUrl != null
        }
    }

    // ★意図: 第1章の形そのまま。通信の前にローディングを出し、finally で「成功でも失敗でも必ず」消す。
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
