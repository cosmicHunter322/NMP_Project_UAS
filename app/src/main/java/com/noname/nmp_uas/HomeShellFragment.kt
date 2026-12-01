package com.noname.nmp_uas

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView

class HomeShellFragment : Fragment() {

    private lateinit var cardMiniPlayer: MaterialCardView
    private lateinit var txtMiniCover: TextView
    private lateinit var txtMiniTitle: TextView
    private lateinit var txtMiniArtist: TextView
    private lateinit var btnMiniPlayPause: ImageButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home_shell, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cardMiniPlayer = view.findViewById(R.id.cardMiniPlayer)
        txtMiniCover = view.findViewById(R.id.txtMiniCover)
        txtMiniTitle = view.findViewById(R.id.txtMiniTitle)
        txtMiniArtist = view.findViewById(R.id.txtMiniArtist)
        btnMiniPlayPause = view.findViewById(R.id.btnMiniPlayPause)

        val bottomNav = view.findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { showTab(HomeFragment()); true }
                R.id.nav_search -> { showTab(SearchFragment()); true }
                R.id.nav_library -> { showTab(LibraryFragment()); true }
                R.id.nav_profile -> { showTab(ProfileFragment()); true }
                else -> false
            }
        }

        cardMiniPlayer.setOnClickListener {
            val intent = Intent(requireContext(), NowPlayingActivity::class.java)
            startActivity(intent)
        }

        btnMiniPlayPause.setOnClickListener {
            val playing = PlayerStore.togglePlayPause()
            btnMiniPlayPause.setImageResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play)
        }

        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_home
        }
    }

    override fun onResume() {
        super.onResume()
        refreshMiniPlayer()
    }

    private fun refreshMiniPlayer() {
        val song = PlayerStore.currentSong
        if (song == null) {
            cardMiniPlayer.visibility = View.GONE
        } else {
            cardMiniPlayer.visibility = View.VISIBLE
            txtMiniCover.setBackgroundColor(HomeData.coverColor(song.id))
            txtMiniTitle.text = song.title
            txtMiniArtist.text = song.artist
            btnMiniPlayPause.setImageResource(
                if (PlayerStore.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
        }
    }

    private fun showTab(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.shellContainer, fragment)
            .commit()
    }
}