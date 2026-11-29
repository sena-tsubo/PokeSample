package com.example.pokesample

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import coil3.load
import com.example.pokecrysample.media.SoundPlayerManager
import com.example.pokesample.databinding.ActivityMainBinding
import com.example.pokesample.network.PokeApiClient
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    //【ViewBinding】手順２--- 画面の「部品の一覧表」を入れておく変数 -----
    // ★意図: ActivityMainBinding は、activity_main.xml から自動で作られるクラス。
    //   (名前の付き方: activity_main.xml → ActivityMain + Binding)
    //   XML に id を付けた部品が、全部この中に入っている。
    //   画面ができるのは onCreate の中なので、lateinit で「あとで入れる」と宣言しておく。
    private lateinit var binding: ActivityMainBinding

    private lateinit var soundPlayerManager: SoundPlayerManager
    private lateinit var pokeApiClient: PokeApiClient
    private var currentCryUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        //【ViewBinding】手順２--- XML から画面を作り、その画面をセットする -----
        // ★意図: inflate(layoutInflater) で「XML → 画面の部品」を組み立て、
        //   binding.root(一番外側の部品)を setContentView に渡す。
        //   これまでの setContentView(R.layout.activity_main) の代わりになる。
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ★意図: findViewById(R.id.main) の代わりに binding.main と書くだけで取れる
        val basePadding = binding.main.paddingLeft
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                basePadding + systemBars.left,
                basePadding + systemBars.top,
                basePadding + systemBars.right,
                basePadding + systemBars.bottom
            )
            insets
        }

        //【ViewBinding】手順２--- findViewById の行は、もう必要ない -----
        // ★意図: 前は部品ごとに findViewById<Button>(R.id.btSearch) と1行ずつ書いていた。
        //   ViewBinding では binding.btSearch のように「binding.」+ XML の id で直接使える。
        //   ・型(Button なのか ImageView なのか)を書かなくてよい → 型の書き間違いが起きない
        //   ・存在しない id を書くと、実行前にエラーで教えてくれる → アプリが落ちる事故を防げる

        soundPlayerManager = SoundPlayerManager(this) { isPlaying ->
            binding.btSamplePlay.isEnabled = !isPlaying
            binding.btStop.isEnabled = isPlaying
        }
        pokeApiClient = PokeApiClient()

        val uri = "android.resource://${packageName}/${R.raw.opening}"

        binding.btSamplePlay.setOnClickListener {
            soundPlayerManager.playBgm(uri)
        }

        binding.btStop.setOnClickListener {
            soundPlayerManager.stopBgm()
        }

        binding.btSearch.setOnClickListener {
            val query = binding.etPokemonId.text.toString()
            if (query.isBlank()) return@setOnClickListener
            lifecycleScope.launch {
                val pokemon = fetchPokemonWithLoading(query)
                if (pokemon != null) {
                    Log.d("MainActivity", "$pokemon")
                    val cryUrl = pokemon.cries.latest
                    currentCryUrl = if (cryUrl.isNullOrBlank()) null else cryUrl
                    //【画像表示】手順１--- 画像のURLを Coil に渡して表示する -----
                    // ★意図: pokemon(PokemonResponse) → sprites(Sprites) → frontDefault(画像のURL) の順にたどる。
                    //   load() は Coil というライブラリの関数。
                    //   「URLから画像をダウンロード → ImageView に表示」までを全部やってくれる。
                    binding.ivPokemon.load(pokemon.sprites.frontDefault)
                    Toast.makeText(this@MainActivity, R.string.success_pokemon_found, Toast.LENGTH_SHORT).show()
                    binding.etPokemonId.text?.clear()
                } else {
                    currentCryUrl = null
                    Toast.makeText(this@MainActivity, R.string.error_pokemon_not_found, Toast.LENGTH_SHORT).show()
                }
                binding.btPlayApiCry.isEnabled = currentCryUrl != null
            }
        }

        binding.btPlayApiCry.setOnClickListener {
            val cryUrl = currentCryUrl ?: return@setOnClickListener
            soundPlayerManager.playCry(cryUrl)
        }

        //【検索画面の改善】手順６--- キーボードの「検索」ボタンでも検索できるようにする -----
        // ★意図: 番号を打ったあと、指を画面の検索ボタンまで動かさなくても、
        //   キーボード右下の「検索」でそのまま検索できる(現場のアプリでは当たり前の動き)。
        //   performClick() は「検索ボタンを押したことにする」。検索の処理を2か所に書かずに済む。
        binding.etPokemonId.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                binding.btSearch.performClick()
                true
            } else {
                false
            }
        }

        //【画面移動】手順３→手順６--- ツールバー右上の「図鑑一覧」で一覧画面を開く -----
        // ★意図: メニューの項目が押されると、押された項目(item)が届く。
        //   item.itemId で「どの項目か」を見分けて、処理したら true(処理しました)を返す。
        //   Intent は「この画面を開いてください」という依頼書。
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_open_list) {
                val intent = Intent(this, PokemonListActivity::class.java)
                startActivity(intent)
                true
            } else {
                false
            }
        }
    }

    // ★意図: binding はクラスの変数なので、onCreate の外の関数からも binding.loadingOverlay で使える。
    //   (前は loadingOverlay 専用の lateinit 変数を用意していたが、それも不要になった)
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
