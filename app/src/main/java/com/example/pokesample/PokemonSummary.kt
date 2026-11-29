package com.example.pokesample

// ==========================================
//【一覧データ】手順４: 一覧の1行に出す「ポケモンの概要」
// ★意図: 一覧には「番号・名前・画像」だけ出せればよい。
//   身長や体重まで入った PokemonResponse(詳細)を151匹分取ると通信が重いので、
//   一覧用には軽い「概要」のデータを別に用意する。
//   (図鑑でいえば、PokemonResponse = 1匹の詳しいページ / PokemonSummary = 目次の1行)
// ==========================================
data class PokemonSummary(
    val id: Int,      // 図鑑番号 (例: 25)
    val name: String  // 名前 (例: "pikachu")
) {
    // ★意図: 公式イラストと鳴き声のURLは「番号」さえわかれば決まった形で作れる。
    //   だから値として持たず、番号から組み立てる(get() = … は、使うたびに計算するプロパティ)。
    //   ・id と name だけが「データの中身」なので、2つの PokemonSummary を比べるときも id と name だけで比べられる。

    /** 公式イラストの画像URL (一覧の画像に使う) */
    val artworkUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

    /** 鳴き声のURL (第1章の cries.latest と同じ場所。項目タップで鳴らすときに使う) */
    val cryUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/cries/main/cries/pokemon/latest/$id.ogg"
}
