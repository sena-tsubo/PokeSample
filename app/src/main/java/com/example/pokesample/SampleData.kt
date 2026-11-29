package com.example.pokesample

// ==========================================
//【一覧データ】手順４: 授業用のサンプルデータ (通信なしで一覧を作る練習用)
// ★意図: RecyclerView を初めて作るときは、まず「手書きのデータ」で表示できることを確かめる。
//   通信(API)と一覧表示を同時にやると、うまくいかないときに
//   「通信が悪いのか、一覧の作り方が悪いのか」がわからなくなるため。
//   ※ 画像(artworkUrl)はインターネットから読み込むので、画像の表示には通信が必要。
// ==========================================
object SampleData {

    val pokemonList: List<PokemonSummary> = listOf(
        PokemonSummary(1, "bulbasaur"),
        PokemonSummary(2, "ivysaur"),
        PokemonSummary(3, "venusaur"),
        PokemonSummary(4, "charmander"),
        PokemonSummary(5, "charmeleon"),
        PokemonSummary(6, "charizard"),
        PokemonSummary(7, "squirtle"),
        PokemonSummary(8, "wartortle"),
        PokemonSummary(9, "blastoise"),
        PokemonSummary(10, "caterpie"),
        PokemonSummary(11, "metapod"),
        PokemonSummary(12, "butterfree"),
        PokemonSummary(13, "weedle"),
        PokemonSummary(14, "kakuna"),
        PokemonSummary(15, "beedrill"),
        PokemonSummary(16, "pidgey"),
        PokemonSummary(17, "pidgeotto"),
        PokemonSummary(18, "pidgeot"),
        PokemonSummary(19, "rattata"),
        PokemonSummary(20, "raticate"),
        PokemonSummary(25, "pikachu")
    )
}
