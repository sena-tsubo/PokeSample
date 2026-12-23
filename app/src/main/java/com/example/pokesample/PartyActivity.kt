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

        val sampleParty = listOf(
            PartyMember(25, "pikachu", "electric", null),
            PartyMember(1, "bulbasaur", "grass", "poison"),
            PartyMember(7, "squirtle", "water", null)
        )

        binding.rvParty.layoutManager = LinearLayoutManager(this)
        binding.rvParty.adapter = PartyAdapter(sampleParty)
    }
}
