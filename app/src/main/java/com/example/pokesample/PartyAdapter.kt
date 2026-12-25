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

    //【パーティ表示】7-1--- 行を押したら、どのポケモンが押されたかを知らせる -----
    // ★意図: 第2章の手順８と同じ形。お皿は「押されました」と知らせるだけで、何をするかは画面(PartyActivity)が決める。
    fun bind(member: PartyMember, onItemClick: (PartyMember) -> Unit) {
        val context = binding.root.context
        binding.tvNo.text = context.getString(R.string.format_pokemon_number, member.pokemonId)
        binding.tvName.text = member.name
        binding.ivArtwork.load(PokemonSummary(member.pokemonId, member.name).artworkUrl)

        binding.root.setOnClickListener {
            onItemClick(member)
        }
    }
}

class PartyAdapter(
    private val partyList: List<PartyMember>,
    private val onItemClick: (PartyMember) -> Unit
) : RecyclerView.Adapter<PartyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PartyViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemPokemonBinding.inflate(inflater, parent, false)
        return PartyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PartyViewHolder, position: Int) {
        holder.bind(partyList[position], onItemClick)
    }

    override fun getItemCount(): Int {
        return partyList.size
    }
}
