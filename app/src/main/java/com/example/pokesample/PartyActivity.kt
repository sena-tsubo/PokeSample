package com.example.pokesample

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pokesample.databinding.ActivityPartyBinding
import com.example.pokesample.model.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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

        binding.rvParty.layoutManager = LinearLayoutManager(this)

        //【パーティ表示】6-3--- データベースから1回だけ読んで、一覧に出す -----
        // ★意図: 手書きの3匹をやめて、「パーティに入れる」で保存したポケモンを並べる。
        //   図書館でいうと、受付カウンター(dao)で、今ある貸出カードの束を1回だけ受け取る。
        val dao = AppDatabase.getInstance(this).partyDao()
        lifecycleScope.launch {
            // ★意図: getAll() が返すのは Flow。first() は、最初に届いた1回分のリストだけを受け取って終わる。
            //   読み終わるまで待つ処理(suspend)なので、launch の中で呼ぶ。
            val partyList = dao.getAll().first()
            binding.rvParty.adapter = PartyAdapter(partyList)
        }
    }
}
