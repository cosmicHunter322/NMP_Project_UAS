package com.noname.nmp_uas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class AlbumAdapter(
    private val albums: ArrayList<Album>,
    private val onClick: (Album) -> Unit
) : RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder>() {

    class AlbumViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCover: ImageView = view.findViewById(R.id.txtAlbumCover)
        val txtTitle: TextView = view.findViewById(R.id.txtAlbumTitle)
        val txtArtist: TextView = view.findViewById(R.id.txtAlbumArtist)
        val txtInfo: TextView = view.findViewById(R.id.txtAlbumInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlbumViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_album, parent, false)
        return AlbumViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlbumViewHolder, position: Int) {
        val album = albums[position]
        val context = holder.itemView.context

        holder.imgCover.setBackgroundColor(HomeData.coverColor(album.id + 2))
        if (album.imageUrl.isNotEmpty()) {
            Picasso.get().load(album.imageUrl).into(holder.imgCover)
        }

        holder.txtTitle.text = album.title
        holder.txtArtist.text = if (album.artist.isNotEmpty()) album.artist else album.subtitle
        holder.txtInfo.text = context.getString(R.string.home_songs_count, album.songs.size)
        holder.itemView.setOnClickListener { onClick(album) }
    }

    override fun getItemCount(): Int = albums.size
}