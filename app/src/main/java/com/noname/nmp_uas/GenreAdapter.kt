package com.noname.nmp_uas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GenreAdapter(
    private val genres: List<String>,
    private var selected: String,
    private val onSelect: (String) -> Unit
) : RecyclerView.Adapter<GenreAdapter.GenreViewHolder>() {

    class GenreViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtGenre: TextView = view.findViewById(R.id.txtGenre)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_genre, parent, false)
        return GenreViewHolder(view)
    }

    override fun onBindViewHolder(holder: GenreViewHolder, position: Int) {
        val genre = genres[position]
        val context = holder.itemView.context
        val isSelected = genre == selected
        holder.txtGenre.text = genre
        holder.txtGenre.setBackgroundResource(if (isSelected) R.drawable.bg_chip_on else R.drawable.bg_chip_off)
        holder.txtGenre.setTextColor(context.getColor(if (isSelected) R.color.sw_bg else R.color.sw_text))
        holder.txtGenre.setOnClickListener {
            selected = genre
            notifyDataSetChanged()
            onSelect(genre)
        }
    }

    override fun getItemCount(): Int = genres.size
}
