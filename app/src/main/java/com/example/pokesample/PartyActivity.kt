package com.example.pokesample

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pokesample.databinding.ActivityPartyBinding
import com.example.pokesample.model.PartyMember

class PartyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPartyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPartyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.partyRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        //【パーティ表示】6-2--- 手書きの3匹を一覧に出す -----
        // ★意図: まずはデータベースを使わず、手で作った PartyMember のリストで「一覧の作り方」だけを確かめる。
        //   PartyMember(番号, 名前, タイプ1, タイプ2) … ニックネームなどは初期値(null)が入る。
        val sampleParty = listOf(
            PartyMember(25, "pikachu", "electric", null),
            PartyMember(1, "bulbasaur", "grass", "poison"),
            PartyMember(7, "squirtle", "water", null)
        )

        // ★意図: 第2章と同じ順番。LayoutManager(並べ方) → Adapter(板前さん) をレーンにセットする。
        binding.rvParty.layoutManager = LinearLayoutManager(this)
        binding.rvParty.adapter = PartyAdapter(sampleParty)
    }
}
