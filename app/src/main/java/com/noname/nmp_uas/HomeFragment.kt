package com.noname.nmp_uas

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment() {

    private lateinit var recSongs: RecyclerView
    private lateinit var recAlbums: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recSongs = view.findViewById(R.id.recRecommendedSongs)
        recAlbums = view.findViewById(R.id.recRecommendedAlbums)

        recSongs.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recAlbums.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        if (HomeData.allSongs().isEmpty()) {
            HomeData.loadFromServer(requireContext()) { bindLists() }
        } else {
            bindLists()
        }
    }

    private fun bindLists() {
        if (!isAdded) return
        val ctx = requireContext()

        recSongs.adapter = SongAdapter(HomeData.recommendedSongs(ctx)) { song ->
            PlayerStore.play(song)
            startActivity(Intent(ctx, NowPlayingActivity::class.java))
        }

        recAlbums.adapter = AlbumAdapter(HomeData.recommendedAlbums()) { album ->
            val intent = Intent(ctx, PlaylistDetailActivity::class.java)
            intent.putExtra(PlaylistDetailActivity.EXTRA_TYPE, PlaylistDetailActivity.TYPE_ALBUM)
            intent.putExtra(PlaylistDetailActivity.EXTRA_ITEM_ID, album.id)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        if (HomeData.allSongs().isNotEmpty()) {
            bindLists()
        }
    }
}