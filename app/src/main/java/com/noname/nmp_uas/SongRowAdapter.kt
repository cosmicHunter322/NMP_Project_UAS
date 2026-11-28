package com.noname.nmp_uas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class SongRowAdapter(
    private var songs: ArrayList<Song>,
    private val onLikeChanged: (() -> Unit)? = null
) : RecyclerView.Adapter<SongRowAdapter.SongRowViewHolder>() {

    class SongRowViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtCover: TextView = view.findViewById(R.id.txtRowCover)
        val txtTitle: TextView = view.findViewById(R.id.txtRowTitle)
        val txtSubtitle: TextView = view.findViewById(R.id.txtRowSubtitle)
        val txtLike: TextView = view.findViewById(R.id.txtRowLike)
        val txtAdd: TextView = view.findViewById(R.id.txtRowAdd)
    }

    fun submit(newSongs: List<Song>) {
        songs = ArrayList(newSongs)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongRowViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song_row, parent, false)
        return SongRowViewHolder(view)
    }

    override fun onBindViewHolder(holder: SongRowViewHolder, position: Int) {
        val song = songs[position]
        val context = holder.itemView.context
        holder.txtCover.setBackgroundColor(HomeData.coverColor(song.id))
        holder.txtTitle.text = song.title
        holder.txtSubtitle.text = "${song.artist} • ${HomeData.genreOf(song)} • ${song.duration}"
        showLike(holder, LibraryStore.isLiked(context, song.id))

        holder.txtLike.setOnClickListener {
            showLike(holder, LibraryStore.toggleLike(context, song.id))
            onLikeChanged?.invoke()
        }
        holder.txtAdd.setOnClickListener { showAddToPlaylistDialog(context, song) }
        holder.itemView.setOnClickListener {
            Toast.makeText(
                context,
                context.getString(R.string.home_playing, song.title, song.artist),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showLike(holder: SongRowViewHolder, liked: Boolean) {
        val context = holder.itemView.context
        holder.txtLike.text = if (liked) "♥" else "♡"
        holder.txtLike.setTextColor(
            context.getColor(if (liked) R.color.sw_green else R.color.sw_text)
        )
    }

    override fun getItemCount(): Int = songs.size
}
