package com.example.pokesample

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

// ==========================================
//【画面移動】手順３: ポケモン一覧画面
// ★意図: 第1章の検索画面(MainActivity)とは別の、2つ目の画面。
//   画面ごとに Activity を分けると、それぞれの役割がはっきりする。
//   (MainActivity = 1匹を検索する画面 / PokemonListActivity = たくさん並べて見る画面)
// ==========================================
class PokemonListActivity : AppCompatActivity() {

    // ★意図: activity_pokemon_list.xml から自動で作られる「部品の一覧表」
    //   (activity_pokemon_list → ActivityPokemonList + Binding)
    private lateinit var binding: ActivityPokemonListBinding

    private lateinit var pokeApiClient: PokeApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPokemonListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ★意図: 画面の上下にあるシステムバー(時計・ナビゲーションバー)と重ならないように余白をとる。
        //   MainActivity と同じ書き方。
        ViewCompat.setOnApplyWindowInsetsListener(binding.listRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //【画面移動】手順３--- 左上の「←」を押したら、この画面を閉じる -----
        // ★意図: finish() で今の画面を閉じると、1つ前の画面(MainActivity)に戻る。
        //   画面は「トランプの山」のように上に積まれていて、一番上を取り除くと下の画面が見える。
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        //【一覧表示】手順２--- RecyclerView に「並べ方」(LayoutManager)をセットする -----
        // ★意図: LayoutManager は「レーンの並べ方」を決める係。
        //   LinearLayoutManager = 縦に1列で並べる(あとの手順で GridLayoutManager = 格子状 に切り替える)。
        //   これを忘れると、Adapter をセットしても一覧が何も表示されない(よくある失敗)。
        binding.rvPokemon.layoutManager = LinearLayoutManager(this)

        pokeApiClient = PokeApiClient()

        //【一覧の状態表示】手順５--- 「再読み込み」ボタンを押したら、もう一度読み込む -----
        binding.btRetry.setOnClickListener {
            loadPokemonList()
        }

        //【一覧の状態表示】手順５--- 画面を開いたら、すぐに一覧を読み込む -----
        loadPokemonList()
    }

    // ==========================================
    //【一覧の状態表示】手順５: 一覧を読み込んで、結果に合わせて表示を切り替える
    // ★意図: 画面の状態は「読み込み中」「失敗」「成功」の3つ。
    //   どの状態でも、表示すべきものだけが見えるように切り替える。
    //   最初に開いたときも「再読み込み」のときも同じ処理なので、関数1つにまとめておく。
    // ==========================================
    private fun loadPokemonList() {
        lifecycleScope.launch {
            // 読み込み直すときは、前のエラー表示を消しておく
            binding.errorView.visibility = View.GONE

            val pokemonList = fetchListWithLoading()

            if (pokemonList == null) {
                // 失敗: エラー表示と「再読み込み」ボタンを出す
                binding.tvPlaceholder.visibility = View.GONE
                binding.errorView.visibility = View.VISIBLE
                return@launch
            }

            // 成功: 何匹取れたかを仮の文字で表示する
            Log.d("PokemonListActivity", "取得件数: ${pokemonList.size}  先頭: ${pokemonList.firstOrNull()}")
            binding.tvPlaceholder.text = getString(R.string.list_loaded_count, pokemonList.size)
            binding.tvPlaceholder.visibility = View.VISIBLE

            //【一覧表示】授業で書く--- ここで RecyclerView にデータ(pokemonList)を渡す -----
            // ★ヒント: まずは pokemonList の代わりに SampleData.pokemonList で表示できるか確かめるとよい

        }
    }

    // ★意図: 第1章の fetchPokemonWithLoading と同じ形。
    //   通信の前にローディングを出し、finally で「成功でも失敗でも必ず」消す。
    private suspend fun fetchListWithLoading(): List<PokemonSummary>? {
        binding.loadingOverlay.visibility = View.VISIBLE
        try {
            return pokeApiClient.fetchPokemonList()
        } finally {
            binding.loadingOverlay.visibility = View.GONE
        }
    }
}
