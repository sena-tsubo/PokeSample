package com.example.pokesample

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.example.pokesample.databinding.ItemPokemonBinding
import com.example.pokesample.model.PartyMember

class PartyViewHolder(
    private val binding: ItemPokemonBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(member: PartyMember) {
        val context = binding.root.context
        binding.tvNo.text = context.getString(R.string.format_pokemon_number, member.pokemonId)
        binding.tvName.text = member.name
        binding.ivArtwork.load(PokemonSummary(member.pokemonId, member.name).artworkUrl)
    }
}

class PartyAdapter(
    private val partyList: List<PartyMember>
) : RecyclerView.Adapter<PartyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PartyViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemPokemonBinding.inflate(inflater, parent, false)
        return PartyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PartyViewHolder, position: Int) {
        holder.bind(partyList[position])
    }

    override fun getItemCount(): Int {
        return partyList.size
    }
}
