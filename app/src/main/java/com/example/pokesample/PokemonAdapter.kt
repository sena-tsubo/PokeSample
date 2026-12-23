package com.example.pokesample

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.example.pokesample.databinding.ItemPokemonBinding

class PokemonViewHolder(
    private val binding: ItemPokemonBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(pokemon: PokemonSummary, onItemClick: (PokemonSummary) -> Unit) {
        val context = binding.root.context
        binding.tvNo.text = context.getString(R.string.format_pokemon_number, pokemon.id)
        binding.tvName.text = pokemon.name

        binding.ivArtwork.load(pokemon.artworkUrl)

        binding.root.setOnClickListener {
            onItemClick(pokemon)
        }
    }
}

class PokemonAdapter(
    private val pokemonList: List<PokemonSummary>,
    private val onItemClick: (PokemonSummary) -> Unit
) : RecyclerView.Adapter<PokemonViewHolder>() {

    private var createdCount = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemPokemonBinding.inflate(inflater, parent, false)
        createdCount++
        Log.d("PokemonAdapter", "★お皿を新しく作った: ${createdCount}枚目")
        return PokemonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        val pokemon = pokemonList[position]
        Log.d("PokemonAdapter", "  ネタを乗せた: position=$position (${pokemon.name})")
        holder.bind(pokemon, onItemClick)
    }

    override fun getItemCount(): Int {
        return pokemonList.size
    }
}
