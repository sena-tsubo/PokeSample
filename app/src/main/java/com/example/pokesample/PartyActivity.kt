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
import com.example.pokesample.model.PartyMember
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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
                    //【パーティ表示】7-1--- 行を押したときの処理を、Adapter に渡す -----
                    binding.rvParty.adapter = PartyAdapter(partyList) { member ->
                        showRemoveDialog(member)
                    }
                    binding.tvPartyEmpty.visibility =
                        if (partyList.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    // ==========================================
    //【パーティ表示】7-1: 確認してから、パーティ(データベース)から外す
    // ★意図: 外すと元に戻せないので、先に「外しますか？」と聞く。
    //   一覧を直すコードは書かない。データベースから消せば、collect に新しいリストが届いて一覧が変わる。
    // ==========================================
    private fun showRemoveDialog(member: PartyMember) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.party_remove_title)
            .setMessage(getString(R.string.party_remove_message, member.name))
            .setPositiveButton(R.string.action_remove) { _, _ ->
                // ★意図: delete は suspend なので launch の中で呼ぶ。主キー(pokemonId)が同じ行が消える。
                lifecycleScope.launch {
                    AppDatabase.getInstance(this@PartyActivity).partyDao().delete(member)
                }
            }
            // ★意図: null … 押しても何もしない(ダイアログが閉じるだけ)。
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }
}
