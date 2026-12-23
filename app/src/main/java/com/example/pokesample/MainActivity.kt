package com.example.pokesample

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pokesample.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val basePadding = binding.main.paddingLeft
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                basePadding + systemBars.left,
                basePadding + systemBars.top,
                basePadding + systemBars.right,
                basePadding + systemBars.bottom
            )
            insets
        }

        binding.tilPokemonId.setEndIconOnClickListener {
            searchPokemon()
        }
        binding.etPokemonId.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchPokemon()
                true
            } else {
                false
            }
        }

        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_open_list) {
                val intent = Intent(this, PokemonListActivity::class.java)
                startActivity(intent)
                true
            } else {
                false
            }
        }

        //【パーティ表示】6-1--- 「編成する」を押したら、パーティ画面を開く -----
        // ★意図: 「図鑑一覧」を開くときと同じ Intent の書き方。
        binding.btEditParty.setOnClickListener {
            startActivity(Intent(this, PartyActivity::class.java))
        }
    }

    private fun searchPokemon() {
        val pokemonId = binding.etPokemonId.text.toString().toIntOrNull()
        if (pokemonId == null || pokemonId <= 0) {
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(this, PokemonDetailActivity::class.java)
        intent.putExtra(PokemonDetailActivity.EXTRA_POKEMON_ID, pokemonId)
        startActivity(intent)
        binding.etPokemonId.text?.clear()
    }
}
