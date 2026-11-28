package com.noname.nmp_uas

import android.content.Context
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

// Dialog "Tambah ke playlist" (AlertDialog.Builder, Week 6 slide 41 & 45)
fun showAddToPlaylistDialog(context: Context, song: Song) {
    val playlists = LibraryStore.playlists(context)
    if (playlists.isEmpty()) {
        Toast.makeText(context, context.getString(R.string.library_need_playlist), Toast.LENGTH_SHORT).show()
        return
    }
    val names = playlists.map { it.name }.toTypedArray()
    val builder = AlertDialog.Builder(context)
    builder.setTitle(context.getString(R.string.library_add_to_playlist))
    builder.setItems(names) { _, which ->
        val target = playlists[which]
        val added = LibraryStore.addSongToPlaylist(context, target.id, song.id)
        val msg = if (added) context.getString(R.string.library_added, target.name)
                  else context.getString(R.string.library_already, target.name)
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }
    builder.setNegativeButton("Batal", null)
    builder.show()
}
