package com.noname.nmp_uas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.squareup.picasso.Picasso
import org.json.JSONObject

class PlaylistDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TYPE = "extra_type"
        const val EXTRA_ITEM_ID = "extra_item_id"
        const val TYPE_PLAYLIST = "playlist"
        const val TYPE_ALBUM = "album"
    }

    private lateinit var imgCover: ImageView
    private lateinit var txtTitle: TextView
    private lateinit var txtSubtitle: TextView
    private lateinit var txtEmpty: TextView
    private lateinit var btnDelete: Button
    private lateinit var songAdapter: SongRowAdapter

    private var itemType = TYPE_PLAYLIST
    private var itemId = -1
    private var currentTitle = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist_detail)

        imgCover = findViewById(R.id.imgDetailCover)
        txtTitle = findViewById(R.id.txtDetailTitle)
        txtSubtitle = findViewById(R.id.txtDetailSubtitle)
        txtEmpty = findViewById(R.id.txtDetailEmpty)
        btnDelete = findViewById(R.id.btnDeletePlaylist)
        val btnBack = findViewById<ImageButton>(R.id.btnBackPlaylist)
        val btnShare = findViewById<ImageButton>(R.id.btnSharePlaylist)
        val recSongs = findViewById<RecyclerView>(R.id.recDetailSongs)

        itemType = intent.getStringExtra(EXTRA_TYPE) ?: TYPE_PLAYLIST
        itemId = intent.getIntExtra(EXTRA_ITEM_ID, -1)

        recSongs.layoutManager = LinearLayoutManager(this)
        recSongs.isNestedScrollingEnabled = false

        val longClickCallback: ((Song) -> Unit)? = if (itemType == TYPE_PLAYLIST) {
            { song -> confirmRemoveSong(song) }
        } else {
            null
        }

        songAdapter = SongRowAdapter(
            songs = ArrayList(),
            onLikeChanged = {
                if (itemType == TYPE_PLAYLIST) {
                    loadDetailData()
                }
            },
            onSongLongClick = longClickCallback
        )
        recSongs.adapter = songAdapter

        btnBack.setOnClickListener { finish() }

        btnShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                "Dengarkan $currentTitle di aplikasi SoundWave!"
            )
            startActivity(Intent.createChooser(shareIntent, "Bagikan"))
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Playlist")
                .setMessage("Hapus playlist \"$currentTitle\"?")
                .setPositiveButton("Ya") { _, _ ->
                    LibraryStore.removePlaylist(this, itemId)
                    Toast.makeText(this, "Playlist dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        applyDetailVisibility()
        loadDetailData()
        if (itemType == TYPE_ALBUM) {
            fetchAlbumOrPlaylistFromApi()
        }
    }

    private fun confirmRemoveSong(song: Song) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Lagu")
            .setMessage("Hapus \"${song.title}\" dari playlist \"$currentTitle\"?")
            .setPositiveButton("Ya") { _, _ ->
                if (LibraryStore.removeSongFromPlaylist(this, itemId, song.id)) {
                    Toast.makeText(this, "\"${song.title}\" dihapus dari playlist", Toast.LENGTH_SHORT).show()
                    loadDetailData()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun applyDetailVisibility() {
        val prefs = getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)
        val showPlaylistDetail = prefs.getBoolean("show_playlist_detail", true)
        txtSubtitle.visibility = if (showPlaylistDetail) View.VISIBLE else View.GONE
    }

    private fun loadCover(imageUrl: String, fallbackColor: Int) {
        imgCover.setBackgroundColor(fallbackColor)
        if (imageUrl.isNotEmpty()) {
            Picasso.get().load(imageUrl).into(imgCover)
        }
    }

    private fun loadDetailData() {
        if (itemType == TYPE_ALBUM) {
            btnDelete.visibility = View.GONE
            val album = HomeData.albums.firstOrNull { it.id == itemId }
            if (album != null) {
                currentTitle = album.title.orEmpty()
                txtTitle.text = currentTitle
                val info = if (album.subtitle.isNotEmpty()) album.subtitle else "${album.songs.size} lagu"
                txtSubtitle.text = "$info • ${album.songs.size} lagu"
                loadCover(album.imageUrl, HomeData.coverColor(album.id))
                val sorted = HomeData.sortedSongs(this, album.songs)
                songAdapter.submit(sorted)
                txtEmpty.visibility = if (sorted.isEmpty()) View.VISIBLE else View.GONE
            } else {
                txtTitle.text = "Album"
                txtSubtitle.text = "0 lagu"
                loadCover("", HomeData.coverColor(itemId))
                songAdapter.submit(ArrayList())
                txtEmpty.visibility = View.VISIBLE
            }
        } else {
            btnDelete.visibility = View.VISIBLE
            val playlist = LibraryStore.playlists(this).firstOrNull { it.id == itemId }
            if (playlist != null) {
                currentTitle = playlist.name
                val songs = HomeData.sortedSongs(this, LibraryStore.songsOf(playlist))
                txtTitle.text = playlist.name
                txtSubtitle.text = "Playlist • ${songs.size} lagu (tekan lama lagu untuk hapus)"
                val firstSongCover = songs.firstOrNull()?.imageUrl.orEmpty()
                loadCover(firstSongCover, HomeData.coverColor(playlist.id + 3))
                songAdapter.submit(songs)
                txtEmpty.visibility = if (songs.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun fetchAlbumOrPlaylistFromApi() {
        val queue = Volley.newRequestQueue(this)
        val url = "${HomeData.BASE_URL}get_playlist.php"

        val request = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (json.optString("result") == "SUCCESS") {
                        val dataArray = json.optJSONArray("data") ?: return@StringRequest
                        val gson = Gson()
                        val sType = object : TypeToken<ArrayList<Song>>() {}.type
                        for (i in 0 until dataArray.length()) {
                            val obj = dataArray.getJSONObject(i)
                            if (obj.optInt("id", -1) == itemId) {
                                currentTitle = obj.optString("title", "Album")
                                txtTitle.text = currentTitle
                                val subtitle = obj.optString("subtitle", "")
                                val coverUrl = obj.optString("image_url", "")
                                val songsJson = obj.optJSONArray("songs")?.toString() ?: "[]"
                                val songs: ArrayList<Song> = HomeData.sortedSongs(
                                    this,
                                    gson.fromJson(songsJson, sType) ?: arrayListOf()
                                )
                                txtSubtitle.text = if (subtitle.isNotEmpty()) "$subtitle • ${songs.size} lagu" else "${songs.size} lagu"
                                loadCover(coverUrl, HomeData.coverColor(itemId))
                                songAdapter.submit(songs)
                                txtEmpty.visibility = if (songs.isEmpty()) View.VISIBLE else View.GONE
                                break
                            }
                        }
                    }
                } catch (_: Exception) {
                }
            },
            { }
        )
        queue.add(request)
    }

    override fun onResume() {
        super.onResume()
        applyDetailVisibility()
        loadDetailData()
    }
}