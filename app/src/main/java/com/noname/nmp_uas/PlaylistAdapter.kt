package com.noname.nmp_uas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlaylistAdapter(
    private var playlists: ArrayList<UserPlaylist>,
    private val onClick: (UserPlaylist) -> Unit
) : RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder>() {

    class PlaylistViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtCover: TextView = view.findViewById(R.id.txtPlaylistCover)
        val txtName: TextView = view.findViewById(R.id.txtPlaylistName)
        val txtInfo: TextView = view.findViewById(R.id.txtPlaylistInfo)
    }

    fun submit(newPlaylists: List<UserPlaylist>) {
        playlists = ArrayList(newPlaylists)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaylistViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_playlist, parent, false)
        return PlaylistViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlaylistViewHolder, position: Int) {
        val playlist = playlists[position]
        val context = holder.itemView.context
        holder.txtCover.setBackgroundColor(HomeData.coverColor(playlist.id + 3))
        holder.txtName.text = playlist.name
        holder.txtInfo.text = context.getString(R.string.home_songs_count, playlist.songIds.size)
        holder.itemView.setOnClickListener { onClick(playlist) }
    }

    override fun getItemCount(): Int = playlists.size
}
