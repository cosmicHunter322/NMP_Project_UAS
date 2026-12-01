package com.noname.nmp_uas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class LibraryFragment : Fragment() {

    private lateinit var likedAdapter: SongRowAdapter
    private lateinit var playlistAdapter: PlaylistAdapter
    private lateinit var txtLikedTitle: TextView
    private lateinit var txtLikedEmpty: TextView
    private lateinit var txtPlaylistEmpty: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_library, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        txtLikedTitle = view.findViewById(R.id.txtLikedTitle)
        txtLikedEmpty = view.findViewById(R.id.txtLikedEmpty)
        txtPlaylistEmpty = view.findViewById(R.id.txtPlaylistEmpty)
        val recLiked = view.findViewById<RecyclerView>(R.id.recLiked)
        val recPlaylists = view.findViewById<RecyclerView>(R.id.recPlaylists)
        val btnNewPlaylist = view.findViewById<Button>(R.id.btnNewPlaylist)

        recLiked.layoutManager = LinearLayoutManager(requireContext())
        recLiked.isNestedScrollingEnabled = false
        // Saat lagu di-unlike dari Library, daftar langsung diperbarui
        likedAdapter = SongRowAdapter(ArrayList()) { refresh() }
        recLiked.adapter = likedAdapter

        recPlaylists.layoutManager = LinearLayoutManager(requireContext())
        recPlaylists.isNestedScrollingEnabled = false
        playlistAdapter = PlaylistAdapter(ArrayList()) { playlist ->
            val intent = android.content.Intent(requireContext(), PlaylistDetailActivity::class.java)
            intent.putExtra(PlaylistDetailActivity.EXTRA_TYPE, PlaylistDetailActivity.TYPE_PLAYLIST)
            intent.putExtra(PlaylistDetailActivity.EXTRA_ITEM_ID, playlist.id)
            startActivity(intent)
        }
        recPlaylists.adapter = playlistAdapter

        btnNewPlaylist.setOnClickListener { showCreatePlaylistDialog() }

        refresh()
    }

    private fun refresh() {
        val context = requireContext()

        val liked = LibraryStore.likedSongs(context)
        likedAdapter.submit(liked)
        txtLikedTitle.text = getString(R.string.library_liked_title, liked.size)
        txtLikedEmpty.visibility = if (liked.isEmpty()) View.VISIBLE else View.GONE

        val playlists = LibraryStore.playlists(context)
        playlistAdapter.submit(playlists)
        txtPlaylistEmpty.visibility = if (playlists.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showCreatePlaylistDialog() {
        val input = EditText(requireContext())
        input.hint = getString(R.string.library_playlist_name_hint)
        input.setSingleLine()

        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(getString(R.string.library_new_playlist))
        builder.setView(input)
        builder.setPositiveButton("Simpan") { _, _ ->
            val name = input.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.library_name_required), Toast.LENGTH_SHORT).show()
            } else {
                LibraryStore.createPlaylist(requireContext(), name)
                refresh()
            }
        }
        builder.setNegativeButton("Batal", null)
        builder.show()
    }

    private fun showPlaylistDetail(playlist: UserPlaylist) {
        val songs = LibraryStore.songsOf(playlist)
        val message = if (songs.isEmpty()) getString(R.string.library_playlist_empty_songs)
                      else songs.joinToString("\n") { "${it.title} - ${it.artist} (${it.duration})" }

        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(playlist.name)
        builder.setMessage(message)
        builder.setPositiveButton("OK", null)
        builder.setNeutralButton("Hapus") { _, _ -> confirmDelete(playlist) }
        builder.show()
    }

    // Konfirmasi hapus (Week 6 slide 45)
    private fun confirmDelete(playlist: UserPlaylist) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Alert")
        builder.setMessage(getString(R.string.library_delete_confirm, playlist.name))
        builder.setPositiveButton("Ya") { _, _ ->
            LibraryStore.removePlaylist(requireContext(), playlist.id)
            refresh()
        }
        builder.setNegativeButton("Batal", null)
        builder.show()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

}
