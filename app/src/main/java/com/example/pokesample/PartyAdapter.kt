package com.example.pokesample

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.example.pokesample.databinding.ItemPokemonBinding
import com.example.pokesample.model.PartyMember

// ==========================================
//【パーティ表示】6-2: パーティ用の ViewHolder と Adapter
// ★意図: 第2章で作った PokemonAdapter と同じ作り方。違うのは、並べるデータが PartyMember であること。
//   1行の見た目も、第2章の item_pokemon.xml をそのまま使い回す(だから ItemPokemonBinding を使う)。
// ==========================================
class PartyViewHolder(
    private val binding: ItemPokemonBinding
) : RecyclerView.ViewHolder(binding.root) {

    //【パーティ表示】6-2--- PartyMember 1匹分を、1行に並べる -----
    // ★意図: PartyMember の pokemonId と name を、第2章と同じ置き場所(tvNo・tvName)に入れる。
    //   画像の URL は、PokemonSummary が番号から組み立ててくれる。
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
