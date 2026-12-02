package com.noname.nmp_uas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.squareup.picasso.Picasso

class NowPlayingActivity : AppCompatActivity() {

    private lateinit var imgCover: ImageView
    private lateinit var txtTitle: TextView
    private lateinit var txtArtist: TextView
    private lateinit var txtLikeBottom: TextView
    private lateinit var btnAddToPlaylist: Button
    private lateinit var txtCurrentTime: TextView
    private lateinit var txtTotalTime: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var btnPlayPause: ImageButton

    private val handler = Handler(Looper.getMainLooper())
    private var totalSeconds = 210
    private var currentSeconds = 0

    private val progressRunnable = object : Runnable {
        override fun run() {
            if (PlayerStore.isPlaying) {
                if (currentSeconds < totalSeconds) {
                    currentSeconds++
                    seekBar.progress = currentSeconds
                    txtCurrentTime.text = formatTime(currentSeconds)
                } else {
                    val next = PlayerStore.nextSong()
                    if (next != null) bindSong(next)
                }
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_now_playing)

        imgCover = findViewById(R.id.imgPlayerCover)
        txtTitle = findViewById(R.id.txtPlayerTitle)
        txtArtist = findViewById(R.id.txtPlayerArtist)
        txtLikeBottom = findViewById(R.id.txtPlayerLikeBottom)
        btnAddToPlaylist = findViewById(R.id.btnAddToPlaylist)
        txtCurrentTime = findViewById(R.id.txtCurrentTime)
        txtTotalTime = findViewById(R.id.txtTotalTime)
        seekBar = findViewById(R.id.seekBarPlayer)
        btnPlayPause = findViewById(R.id.btnPlayPause)

        val btnClose = findViewById<ImageButton>(R.id.btnClosePlayer)
        val btnShare = findViewById<ImageButton>(R.id.btnShareSong)
        val btnPrev = findViewById<ImageButton>(R.id.btnPrevSong)
        val btnNext = findViewById<ImageButton>(R.id.btnNextSong)

        val initialSong = PlayerStore.currentSong ?: HomeData.allSongs().firstOrNull()
        if (initialSong != null) {
            if (PlayerStore.currentSong == null) PlayerStore.play(initialSong)
            bindSong(initialSong)
        }

        btnClose.setOnClickListener { finish() }

        btnShare.setOnClickListener {
            val song = PlayerStore.currentSong ?: return@setOnClickListener
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                "Sedang mendengarkan ${song.title} - ${song.artist} di SoundWave!"
            )
            startActivity(Intent.createChooser(shareIntent, "Bagikan Lagu"))
        }

        btnPlayPause.setOnClickListener {
            val playing = PlayerStore.togglePlayPause()
            updatePlayIcon(playing)
        }

        btnPrev.setOnClickListener {
            val prev = PlayerStore.prevSong()
            if (prev != null) bindSong(prev)
        }

        btnNext.setOnClickListener {
            val next = PlayerStore.nextSong()
            if (next != null) bindSong(next)
        }

        txtLikeBottom.setOnClickListener {
            val song = PlayerStore.currentSong ?: return@setOnClickListener
            val liked = LibraryStore.toggleLike(this, song.id)
            updateLikeIcon(liked)
        }

        btnAddToPlaylist.setOnClickListener {
            val song = PlayerStore.currentSong ?: return@setOnClickListener
            showAddToPlaylistDialog(this, song)
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentSeconds = progress
                    txtCurrentTime.text = formatTime(currentSeconds)
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        handler.post(progressRunnable)
    }

    private fun bindSong(song: Song) {
        val prefs = getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)
        val showSongDetail = prefs.getBoolean("show_song_detail", true)

        imgCover.setBackgroundColor(HomeData.coverColor(song.id))
        if (song.imageUrl.isNotEmpty()) {
            Picasso.get().load(song.imageUrl).into(imgCover)
        }

        txtTitle.text = song.title
        txtArtist.text = "${song.artist} • ${song.albumTitle}"
        txtArtist.visibility = if (showSongDetail) View.VISIBLE else View.GONE
        txtTotalTime.text = song.duration

        totalSeconds = parseDuration(song.duration)
        currentSeconds = 0
        seekBar.max = totalSeconds
        seekBar.progress = 0
        txtCurrentTime.text = "00:00"

        updatePlayIcon(PlayerStore.isPlaying)
        updateLikeIcon(LibraryStore.isLiked(this, song.id))
    }

    private fun updatePlayIcon(playing: Boolean) {
        btnPlayPause.setImageResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play)
    }

    private fun updateLikeIcon(liked: Boolean) {
        txtLikeBottom.text = if (liked) "♥ Like" else "♡ Like"
        txtLikeBottom.setTextColor(
            getColor(if (liked) R.color.green else R.color.sw_text)
        )
    }

    private fun parseDuration(duration: String): Int {
        val parts = duration.split(":")
        return if (parts.size == 2) {
            (parts[0].toIntOrNull() ?: 3) * 60 + (parts[1].toIntOrNull() ?: 30)
        } else 210
    }

    private fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format("%02d:%02d", m, s)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(progressRunnable)
    }
}