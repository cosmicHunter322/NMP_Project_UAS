package com.noname.nmp_uas

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recSongs = view.findViewById<RecyclerView>(R.id.recRecommendedSongs)
        val recAlbums = view.findViewById<RecyclerView>(R.id.recRecommendedAlbums)

        val lmSongs = LinearLayoutManager(requireContext())
        lmSongs.orientation = LinearLayoutManager.HORIZONTAL
        recSongs.layoutManager = lmSongs

        val lmAlbums = LinearLayoutManager(requireContext())
        lmAlbums.orientation = LinearLayoutManager.HORIZONTAL
        recAlbums.layoutManager = lmAlbums

        fun bindLists() {
            if (!isAdded) return
            recSongs.adapter = SongAdapter(HomeData.recommendedSongs()) { song ->
                PlayerStore.play(song)
                val intent = Intent(requireContext(), NowPlayingActivity::class.java)
                startActivity(intent)
            }

            recAlbums.adapter = AlbumAdapter(HomeData.recommendedAlbums()) { album ->
                val options = if (album.artist.isNotEmpty()) {
                    arrayOf("Buka Daftar Lagu", "Lihat Profil Artis (${album.artist})")
                } else {
                    arrayOf("Buka Daftar Lagu")
                }
                AlertDialog.Builder(requireContext())
                    .setTitle(album.title)
                    .setItems(options) { _, which ->
                        if (which == 0) {
                            val intent = Intent(requireContext(), PlaylistDetailActivity::class.java)
                            intent.putExtra(PlaylistDetailActivity.EXTRA_TYPE, PlaylistDetailActivity.TYPE_ALBUM)
                            intent.putExtra(PlaylistDetailActivity.EXTRA_ITEM_ID, album.id)
                            startActivity(intent)
                        } else {
                            val intent = Intent(requireContext(), ArtistDetailActivity::class.java)
                            intent.putExtra(ArtistDetailActivity.EXTRA_ARTIST_NAME, album.artist)
                            startActivity(intent)
                        }
                    }
                    .show()
            }
        }

        if (HomeData.allSongs().isEmpty()) {
            HomeData.loadFromServer(requireContext()) { bindLists() }
        } else {
            bindLists()
        }
    }
}