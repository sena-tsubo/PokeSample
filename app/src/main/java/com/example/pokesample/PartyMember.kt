package com.example.pokesample

import androidx.room.Entity
import androidx.room.PrimaryKey

// ==========================================
//【Room】手順２: Entity (パーティの表の「形」)
// ★意図: @Entity を付けた data class が、データベースの「表」になる。
//   ・クラスの1つのオブジェクト = 表の1行(パーティの1匹)
//   ・クラスの1つのプロパティ   = 表の1列
//   tableName … 表の名前。付けないとクラス名(PartyMember)がそのまま表の名前になる。
// ==========================================
@Entity(tableName = "party_members")
data class PartyMember(
    // ★意図: @PrimaryKey … 1行を見分けるための「主キー」。同じ値の行は2つ作れない。
    //   図鑑番号を主キーにしたので、同じポケモンをパーティに2回入れることはできない。
    @PrimaryKey
    val pokemonId: Int,

    val name: String,

    // ★意図: タイプは1つか2つ。2つ目がないポケモンもいるので type2 は「?」(null かもしれない)。
    //   3-2 で「タイプで絞り込み」をするときに使う。
    val type1: String,
    val type2: String?,

    // ★意図: ニックネームとメモは、パーティに入れた時点では空。3-2 の「更新(UPDATE)」で書き込む。
    //   = null … 何も渡さなければ null にする(初期値)。
    val nickname: String? = null,
    val memo: String? = null,

    // ★意図: 単元4(出会った場所)のための列。今は使わないので null のまま。
    //   あとから列を足すと Room がエラーにするので、最初から作っておく。
    //   caughtAt … 出会った日時。1970年1月1日からのミリ秒(System.currentTimeMillis() の値)で保存する。
    val latitude: Double? = null,
    val longitude: Double? = null,
    val caughtAt: Long? = null
) {
    //【Room】手順４--- タイプを「リスト」として読めるようにする -----
    // ★意図: 表には List をそのまま入れられないので、保存は type1・type2 の2列のままにしておき、
    //   使うときだけ ["grass", "poison"] のようなリストにする。
    //   listOfNotNull … null を除いてリストにする(type2 が null なら ["electric"] のように1つだけ)。
    //   get() = … で書いたプロパティは表の列にはならない(PokemonSummary の artworkUrl と同じ)。
    val types: List<String>
        get() = listOfNotNull(type1, type2)
}
