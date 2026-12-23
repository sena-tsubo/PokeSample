package com.example.pokesample

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pokesample.databinding.ActivityPartyBinding

// ==========================================
//【パーティ表示】6-1: パーティ画面を作って開く
// ★意図: 第2章の一覧画面(PokemonListActivity)と同じ作り方で、画面を1つ増やす。
//   画面を増やすときの流れは「XML → Activity → Manifest に登録 → どこかから Intent で開く」。
// ==========================================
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

        // ★意図: 左上の「←」で、この画面を閉じてホームに戻る。
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
}
