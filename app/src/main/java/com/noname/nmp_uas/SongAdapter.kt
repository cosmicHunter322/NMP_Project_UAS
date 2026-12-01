package com.noname.nmp_uas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class SongAdapter(
    private val songs: ArrayList<Song>,
    private val onClick: (Song) -> Unit
) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    class SongViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCover: ImageView = view.findViewById(R.id.txtSongCover)
        val txtLike: TextView = view.findViewById(R.id.txtSongLike)
        val txtTitle: TextView = view.findViewById(R.id.txtSongTitle)
        val txtArtist: TextView = view.findViewById(R.id.txtSongArtist)
        val txtDuration: TextView = view.findViewById(R.id.txtSongDuration)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song, parent, false)
        return SongViewHolder(view)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        val song = songs[position]
        val context = holder.itemView.context

        holder.imgCover.setBackgroundColor(HomeData.coverColor(song.id))
        if (song.imageUrl.isNotEmpty()) {
            Picasso.get().load(song.imageUrl).into(holder.imgCover)
        }

        holder.txtTitle.text = song.title
        holder.txtArtist.text = song.artist
        holder.txtDuration.text = song.duration
        showLike(holder, LibraryStore.isLiked(context, song.id))
        holder.txtLike.setOnClickListener {
            showLike(holder, LibraryStore.toggleLike(context, song.id))
        }
        holder.itemView.setOnClickListener { onClick(song) }
    }

    private fun showLike(holder: SongViewHolder, liked: Boolean) {
        val context = holder.itemView.context
        holder.txtLike.text = if (liked) "♥" else "♡"
        holder.txtLike.setTextColor(
            context.getColor(if (liked) R.color.sw_green else R.color.sw_text)
        )
    }

    override fun getItemCount(): Int = songs.size
}