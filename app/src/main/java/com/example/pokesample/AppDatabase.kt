package com.example.pokesample

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// ==========================================
//【Room】手順４: Database (データベース本体)
// ★意図: どの表(Entity)を持つデータベースかを決め、DAO(窓口)を取り出せるようにする。
//   entities = [PartyMember::class] … このデータベースには party_members の表がある。
//   version = 1 … データベースの版。あとで表の形を変えるときに数字を上げる。
//   exportSchema = false … 表の設計図をファイルに書き出さない(授業では使わないので省略)。
//   abstract class … 中身は KSP がビルドのときに自動で作る(DAO と同じ)。
// ==========================================
@Database(entities = [PartyMember::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    //【Room】手順４--- パーティの窓口(DAO)を取り出す -----
    // ★意図: 書くのは「PartyDao を返す」という約束だけ。中身は KSP が作る。
    abstract fun partyDao(): PartyDao

    //【Room】手順４--- データベースは「アプリで1つだけ」作る -----
    // ★意図: データベースを画面ごとに何個も作ると、重いうえにデータの食い違いが起きる。
    //   そこで、最初に作った1つを instance に覚えておき、2回目からはそれを返す(シングルトン)。
    //   companion object の中に書くと、AppDatabase.getInstance(this) のようにクラスの名前から呼べる。
    companion object {
        // ★意図: @Volatile … 複数のスレッドから見ても、いつも最新の値が見えるようにする印。
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            // ★意図: すでに作ってあれば、それを返す(?: は「左が null なら右を使う」)。
            return instance ?: synchronized(this) {
                // ★意図: synchronized … 2つのスレッドが同時にここに来ても、1つずつ順番に通す。
                //   順番待ちの間に、先に来たほうが作っているかもしれないので、もう一度確認する。
                instance ?: Room.databaseBuilder(
                    // ★意図: applicationContext … 画面ではなく「アプリ全体」の情報を渡す。
                    //   画面(Activity)を渡すと、画面を閉じたあとも覚えたままになり、メモリが無駄になる。
                    context.applicationContext,
                    AppDatabase::class.java,
                    // ★意図: スマホの中に作られるデータベースのファイル名
                    "pokesample.db"
                ).build().also { instance = it }
                // ★意図: also { instance = it } … 作ったデータベースを instance に覚えてから返す。
            }
        }
    }
}
