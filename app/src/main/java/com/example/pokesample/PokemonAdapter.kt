package com.example.pokesample

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.example.pokesample.databinding.ItemPokemonBinding

// ==========================================
//【一覧表示】手順３: ViewHolder (1枚のお皿 + 「ネタの置き場所メモ」)
// ★意図: ViewHolder は「作った1行分」を入れておく入れ物。
//   回転寿司でいえば、実際に使う1枚のお皿。
//   お皿には「画像はここ・番号はここ・名前はここ」という置き場所のメモ(binding)が付いているので、
//   ネタを乗せるたびに置き場所を探し直さなくてよい。
//   ※ このファイルには、次の手順４で Adapter(板前さん)も書き足す。
// ==========================================
class PokemonViewHolder(
    // ★意図: ItemPokemonBinding … item_pokemon.xml から自動で作られた「部品の一覧表」(= 置き場所メモ)。
    //   private … このお皿の中だけで使う(外から勝手に置き場所をいじらせない)。
    private val binding: ItemPokemonBinding
) : RecyclerView.ViewHolder(binding.root) {
    // ★意図: 「: RecyclerView.ViewHolder(binding.root)」… RecyclerView が決めた「お皿の決まり」を受け継ぐ。
    //   binding.root(1行分の一番外側 = カード)を渡して、「このカードが、このお皿の本体です」と RecyclerView に伝える。
    //   (MainActivity が AppCompatActivity を受け継いでいるのと同じ書き方)

    //【一覧表示】手順３--- お皿に、渡されたネタ(1匹分のデータ)を並べる -----
    // ★意図: bind = 「結び付ける」。このお皿と、このポケモンのデータを結び付ける。
    //   置き場所はメモ(binding)に書いてあるので、そこに文字を入れるだけ。
    fun bind(pokemon: PokemonSummary) {
        // ★意図: context … 「このお皿が置かれているお店(画面)」の情報。strings.xml の文字を取り出すのに使う。
        val context = binding.root.context
        binding.tvNo.text = context.getString(R.string.format_pokemon_number, pokemon.id)
        binding.tvName.text = pokemon.name

        //【一覧表示】手順７--- 公式イラストを Coil で表示する -----
        // ★意図: artworkUrl は PokemonSummary が番号から組み立ててくれる画像のURL。
        //   load() は第1章の検索画面と同じ Coil の関数。ダウンロード→表示まで全部やってくれる。
        //   使い回しの行でも安心な理由:
        //   ・同じ ImageView に新しく load() すると、前の読み込みは自動でキャンセルされる
        //   ・読み込みを始めるときに、前のポケモンの画像はいったん消される
        //   → 別のポケモンの画像が残ったり、古い画像があとから上書きしたりしない。
        //   一度読み込んだ画像は Coil が覚えておく(キャッシュ)ので、上に戻ったときはすぐに表示される。
        binding.ivArtwork.load(pokemon.artworkUrl)
    }
}

// ==========================================
//【一覧表示】手順４: Adapter (板前さん)
// ★意図: Adapter は「ネタ帳(データのリスト)」を見ながら、お皿にネタを乗せる係。
//   RecyclerView(レーン)から頼まれる仕事は、次の3つだけ。
//   ① onCreateViewHolder … 新しいお皿を棚から出す(最初の10枚ちょっとだけ呼ばれる)
//   ② onBindViewHolder   … お皿に○番のネタを乗せる(スクロールのたびに何度も呼ばれる)
//   ③ getItemCount       … ネタ帳に何種類あるか答える
//   「151行を作る係」ではないことに注意。
// ==========================================
class PokemonAdapter(
    // ★意図: ネタ帳。板前さんを呼ぶときに「今日のネタはこれ」と渡してもらう。
    private val pokemonList: List<PokemonSummary>
) : RecyclerView.Adapter<PokemonViewHolder>() {
    // ★意図: 「: RecyclerView.Adapter<PokemonViewHolder>()」… RecyclerView が決めた「板前さんの決まり」を受け継ぐ。
    //   < > の中に「この板前さんが使うお皿の種類(PokemonViewHolder)」を書く。
    //   決まりを受け継ぐと、下の3つの仕事(override fun)を必ず書かなければならない。

    //【一覧表示】手順６--- 作ったお皿の枚数を数えるための数取り器 -----
    // ★意図: onCreateViewHolder が呼ばれるたびに 1 ずつ増やす。
    //   「データの数」と「作られたお皿の数」が違うことを、Logcat で確かめるために使う。
    private var createdCount = 0

    //【一覧表示】手順４--- ① 新しいお皿を棚から出す -----
    // ★意図: お皿のデザイン(item_pokemon.xml)から本物の1行分を組み立て(inflate)、シール(binding)ごとお皿(ViewHolder)にする。
    //   parent … このお皿を乗せるレーン(RecyclerView)。
    //   false  … 「組み立てるだけで、まだレーンには乗せない」。乗せるのは RecyclerView の仕事なので、必ず false。
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemPokemonBinding.inflate(inflater, parent, false)
        //【一覧表示】手順６--- お皿を新しく作ったら、何枚目かを記録する -----
        createdCount++
        Log.d("PokemonAdapter", "★お皿を新しく作った: ${createdCount}枚目")
        return PokemonViewHolder(binding)
    }

    //【一覧表示】手順４--- ② お皿に○番のネタを乗せる -----
    // ★意図: holder … ネタを乗せるお皿(新品のことも、洗って使い回すお皿のこともある)。
    //   position … ネタ帳の何番目のネタを乗せるか(0から数える)。
    //   並べ方はお皿が知っているので、板前さんは「このネタを乗せて」と bind に渡すだけ。
    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        val pokemon = pokemonList[position]
        //【一覧表示】手順６--- お皿にネタを乗せたら、何番のネタかを記録する -----
        Log.d("PokemonAdapter", "  ネタを乗せた: position=$position (${pokemon.name})")
        holder.bind(pokemon)
    }

    //【一覧表示】手順４--- ③ ネタ帳に何種類あるか答える -----
    // ★意図: レーン(RecyclerView)はこの数を見て、「どこまでスクロールできるか」を決める。
    override fun getItemCount(): Int {
        return pokemonList.size
    }
}
