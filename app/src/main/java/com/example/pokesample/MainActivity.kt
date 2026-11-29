package com.example.pokesample

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pokesample.databinding.ActivityMainBinding

// ==========================================
//【ホーム画面】手順１: ホーム画面
// ★意図: パーティ(お気に入り)・出会った場所の「ちょっと見せ」を並べる入口の画面。
//   番号の検索はツールバーで行い、結果は詳細画面(PokemonDetailActivity)で見る。
//   BGM は設定画面が担当するので、この画面には置かない。
// ==========================================
class MainActivity : AppCompatActivity() {

    //【ViewBinding】手順２--- 画面の「部品の一覧表」を入れておく変数 -----
    // ★意図: ActivityMainBinding は、activity_main.xml から自動で作られるクラス。
    //   (名前の付き方: activity_main.xml → ActivityMain + Binding)
    //   XML に id を付けた部品が、全部この中に入っている。
    //   画面ができるのは onCreate の中なので、lateinit で「あとで入れる」と宣言しておく。
    private lateinit var binding: ActivityMainBinding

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

        //【ホーム画面】手順１--- ツールバーの検索欄で、番号を入れて検索する -----
        // ★意図: 「右端の虫めがねを押す」「キーボードの検索ボタンを押す」のどちらでも検索できるようにする。
        //   どちらも同じ searchPokemon() を呼ぶので、検索の処理は1か所に書くだけで済む。
        binding.tilPokemonId.setEndIconOnClickListener {
            searchPokemon()
        }
        binding.etPokemonId.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchPokemon()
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

        //【ホーム画面】手順１--- 「編成する」 -----
        // ★意図: 押した先の画面は授業で作る(単元3)。今は「準備中」と知らせるだけにしておく。
        binding.btEditParty.setOnClickListener {
            Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show()
        }
    }

    // ==========================================
    //【ホーム画面】手順１: 入力された番号の詳細画面を開く
    // ★意図: Intent(依頼書)に putExtra で「番号」を書き込んで渡す。
    //   受け取る側(PokemonDetailActivity)も、同じキー(EXTRA_POKEMON_ID)で取り出す。
    // ==========================================
    private fun searchPokemon() {
        // ★意図: toIntOrNull() … 数字にできなければ(空欄など) null になる
        val pokemonId = binding.etPokemonId.text.toString().toIntOrNull()
        if (pokemonId == null || pokemonId <= 0) {
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(this, PokemonDetailActivity::class.java)
        intent.putExtra(PokemonDetailActivity.EXTRA_POKEMON_ID, pokemonId)
        startActivity(intent)
        binding.etPokemonId.text?.clear()
    }
}
