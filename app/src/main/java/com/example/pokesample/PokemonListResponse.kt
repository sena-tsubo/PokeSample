package com.example.pokesample

// ==========================================
//【一覧データ】手順４: 一覧API(/pokemon?limit=151)の返事の形
// ★意図: PokeAPI の一覧APIは、次のような JSON を返す。
//   {
//     "count": 1302,
//     "results": [
//       { "name": "bulbasaur", "url": "https://pokeapi.co/api/v2/pokemon/1/" },
//       { "name": "ivysaur",   "url": "https://pokeapi.co/api/v2/pokemon/2/" },
//       ...
//     ]
//   }
//   第1章の PokemonResponse と同じく、JSON の形どおりにクラスを作れば Gson が一発で変換してくれる。
//   (使わない項目 next / previous は、クラスに書かなければ無視される)
// ==========================================
data class PokemonListResponse(
    val count: Int,
    val results: List<NamedPokemon>
)

data class NamedPokemon(
    val name: String,
    val url: String
) {
    // ★意図: この JSON には「番号」がないが、url の最後に番号が入っている。
    //   "https://pokeapi.co/api/v2/pokemon/25/" → 最後の "/" を取る → 最後の "/" より後ろ → "25"
    //   数字にできなかったとき(形が変わったときなど)は null を返し、その1件だけ捨てる。
    fun toSummary(): PokemonSummary? {
        val id = url.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: return null
        return PokemonSummary(id = id, name = name)
    }
}
