package com.example.pokesample

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// ==========================================
//【Room】手順３: DAO (パーティの表への「操作の窓口」)
// ★意図: DAO = Data Access Object。表に「入れる・消す・探す」を頼む窓口。
//   interface なので、ここには「何をしたいか」だけを書く。
//   中身(SQL を実行するコード)は、ビルドのときに KSP が自動で作る。
// ==========================================
@Dao
interface PartyDao {

    //【Room】手順３--- 1匹をパーティに入れる -----
    // ★意図: @Insert … 渡した PartyMember を、表に1行として入れる。
    //   onConflict = IGNORE … 同じ図鑑番号(主キー)の行がもうあるときは、何もしない(エラーにしない)。
    //   戻り値 Long … 入れた行の番号。IGNORE で入れなかったときは -1 になる(「もう入っている」の判定に使える)。
    //   suspend … 表の読み書きは時間がかかることがあるので、コルーチンの中から呼ぶ(画面が固まらない)。
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(member: PartyMember): Long

    //【Room】手順３--- 1匹をパーティから外す -----
    // ★意図: @Delete … 渡した PartyMember と「主キーが同じ行」を表から消す。
    @Delete
    suspend fun delete(member: PartyMember)

    //【Room】手順３--- パーティを全部取り出す -----
    // ★意図: @Query … SQL を自分で書く。SELECT * FROM party_members = 「表の全部の行を取り出す」。
    //   Flow … 表の中身が変わるたびに(追加・削除のたびに)、新しいリストが自動で届く。
    //   Flow は「受け取り続ける」仕組みなので、suspend は付けない。
    @Query("SELECT * FROM party_members")
    fun getAll(): Flow<List<PartyMember>>

    //【Room】手順３--- パーティに何匹いるかを数える -----
    // ★意図: SELECT COUNT(*) … 行の数を数える。「6匹まで」の判定に使う。
    @Query("SELECT COUNT(*) FROM party_members")
    suspend fun count(): Int
}
