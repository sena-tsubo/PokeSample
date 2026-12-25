package com.example.pokesample

import android.os.Bundle
import android.view.View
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

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.getAll().collect { partyList ->
                    binding.rvParty.adapter = PartyAdapter(partyList)

                    //【パーティ表示】6-5--- 0匹のときだけ「空です」を見せる -----
                    // ★意図: 真っ白な画面では、空なのか壊れたのか分からない。お店でいう「準備中」の札を出す。
                    //   リストが届くたびに決め直す。VISIBLE … 見せる / GONE … 隠す(場所も取らない)。
                    binding.tvPartyEmpty.visibility =
                        if (partyList.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
