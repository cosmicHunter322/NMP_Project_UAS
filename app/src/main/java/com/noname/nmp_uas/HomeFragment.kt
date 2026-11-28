package com.noname.nmp_uas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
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

        // Layout manager horizontal (Week 4 slide 39)
        val lmSongs = LinearLayoutManager(requireContext())
        lmSongs.orientation = LinearLayoutManager.HORIZONTAL
        recSongs.layoutManager = lmSongs

        val lmAlbums = LinearLayoutManager(requireContext())
        lmAlbums.orientation = LinearLayoutManager.HORIZONTAL
        recAlbums.layoutManager = lmAlbums

        recSongs.adapter = SongAdapter(HomeData.recommendedSongs()) { song ->
            Toast.makeText(
                requireContext(),
                getString(R.string.home_playing, song.title, song.artist),
                Toast.LENGTH_SHORT
            ).show()
        }

        recAlbums.adapter = AlbumAdapter(HomeData.recommendedAlbums()) { album ->
            // AlertDialog.Builder (Week 6 slide 41, 45)
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle("${album.title} - ${album.artist}")
            builder.setMessage(album.songs.joinToString("\n") { "${it.title} (${it.duration})" })
            builder.setPositiveButton("OK", null)
            builder.show()
        }
    }
}
