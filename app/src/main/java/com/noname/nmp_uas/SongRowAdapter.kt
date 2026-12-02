package com.noname.nmp_uas

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class SongRowAdapter(
    private var songs: ArrayList<Song>,
    private val onLikeChanged: (() -> Unit)? = null,
    private val onSongLongClick: ((Song) -> Unit)? = null
) : RecyclerView.Adapter<SongRowAdapter.SongRowViewHolder>() {

    class SongRowViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCover: ImageView = view.findViewById(R.id.txtRowCover)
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

        holder.imgCover.setBackgroundColor(HomeData.coverColor(song.id))
        if (song.imageUrl.isNotEmpty()) {
            Picasso.get().load(song.imageUrl).into(holder.imgCover)
        }

        holder.txtTitle.text = song.title
        holder.txtSubtitle.text = "${song.artist} • ${HomeData.genreOf(song)} • ${song.duration}"
        showLike(holder, LibraryStore.isLiked(context, song.id))

        holder.txtLike.setOnClickListener {
            showLike(holder, LibraryStore.toggleLike(context, song.id))
            onLikeChanged?.invoke()
        }
        holder.txtAdd.setOnClickListener { showAddToPlaylistDialog(context, song) }
        holder.itemView.setOnClickListener {
            PlayerStore.play(song)
            val intent = Intent(context, NowPlayingActivity::class.java)
            context.startActivity(intent)
        }

        if (onSongLongClick != null) {
            holder.itemView.setOnLongClickListener {
                onSongLongClick.invoke(song)
                true
            }
        } else {
            holder.itemView.setOnLongClickListener(null)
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