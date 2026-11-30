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

            // 成功
            Log.d("PokemonListActivity", "取得件数: ${pokemonList.size}  先頭: ${pokemonList.firstOrNull()}")

            //【一覧表示】手順５--- 仮の文字を消して、板前さん(Adapter)をレーン(RecyclerView)に配属する -----
            // ★意図: 一覧が出るので、「ここに一覧が表示されます」の仮の文字は消す(消さないと一覧の上に重なる)。
            binding.tvPlaceholder.visibility = View.GONE
            // ★意図: PokemonAdapter(ネタ帳) で板前さんを雇い、.adapter = でレーンに配属する。
            //   配属された瞬間から、レーンが板前さんに「何種類？」「お皿を出して」「ネタを乗せて」と頼み始める。
            //   (手順５では、まず手書きのサンプル SampleData.pokemonList(21匹)を渡して、「一覧の作り方」が正しいかを確かめた)
            //【一覧表示】手順７--- ネタ帳を「手書きのサンプル(21匹)」から「通信で取れた151匹」に差し替える -----
            // ★意図: 手順５で「一覧の作り方」が正しいことは確かめたので、ここで本物のデータに替える。
            //   変えるのは渡すネタ帳(SampleData.pokemonList → pokemonList)だけで、Adapter の中身は1行も変えない。
            binding.rvPokemon.adapter = PokemonAdapter(pokemonList)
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
