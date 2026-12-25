package com.example.pokesample

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pokesample.databinding.ActivityPartyBinding
import com.example.pokesample.model.AppDatabase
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

        val dao = AppDatabase.getInstance(this).partyDao()

        //【パーティ表示】6-4--- データベースを見張って、変わるたびに一覧を出し直す -----
        // ★意図: 6-3 の first() は1回受け取って終わり。collect は、表が変わるたびに新しいリストを受け取り続ける。
        //   図書館でいうと、カードの束を1回もらって帰るのをやめて、「変わったら毎回届けてください」と頼む。
        lifecycleScope.launch {
            // ★意図: repeatOnLifecycle(STARTED) … 画面が見えている間だけ見張る。
            //   見えなくなったら見張るのをやめ、また見えたら最初からやり直す(見えない画面のために働かせない)。
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.getAll().collect { partyList ->
                    binding.rvParty.adapter = PartyAdapter(partyList)
                }
            }
        }
    }
}
