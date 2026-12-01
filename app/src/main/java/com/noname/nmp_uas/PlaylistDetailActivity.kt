package com.noname.nmp_uas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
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
import org.json.JSONObject

class PlaylistDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TYPE = "extra_type"
        const val EXTRA_ITEM_ID = "extra_item_id"
        const val TYPE_PLAYLIST = "playlist"
        const val TYPE_ALBUM = "album"
    }

    private lateinit var txtCover: TextView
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

        txtCover = findViewById(R.id.txtDetailCover)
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
        songAdapter = SongRowAdapter(ArrayList())
        recSongs.adapter = songAdapter

        btnBack.setOnClickListener {
            finish()
        }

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

        loadDetailData()
        fetchPlaylistFromApi()
    }

    private fun loadDetailData() {
        if (itemType == TYPE_ALBUM) {
            btnDelete.visibility = View.GONE
            val album = HomeData.albums.firstOrNull { it.id == itemId }
            if (album != null) {
                currentTitle = album.title
                txtTitle.text = album.title
                val info = if (album.subtitle.isNotEmpty()) album.subtitle else "${album.songs.size} lagu"
                txtSubtitle.text = "$info • ${album.songs.size} lagu"
                txtCover.setBackgroundColor(HomeData.coverColor(album.id))
                songAdapter.submit(album.songs)
                txtEmpty.visibility = if (album.songs.isEmpty()) View.VISIBLE else View.GONE
            }
        } else {
            btnDelete.visibility = View.VISIBLE
            val playlist = LibraryStore.playlists(this).firstOrNull { it.id == itemId }
            if (playlist != null) {
                currentTitle = playlist.name
                val songs = LibraryStore.songsOf(playlist)
                txtTitle.text = playlist.name
                txtSubtitle.text = "Playlist • ${songs.size} lagu"
                txtCover.setBackgroundColor(HomeData.coverColor(playlist.id + 3))
                songAdapter.submit(songs)
                txtEmpty.visibility = if (songs.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun fetchPlaylistFromApi() {
        if (itemType != TYPE_PLAYLIST) return
        val queue = Volley.newRequestQueue(this)
        val url = "${HomeData.BASE_URL}get_playlist.php"

        val request = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                val json = JSONObject(response)
                if (json.getString("result") == "SUCCESS") {
                    val dataArray = json.getJSONArray("data")
                    val gson = Gson()
                    val sType = object : TypeToken<ArrayList<Song>>() {}.type
                    for (i in 0 until dataArray.length()) {
                        val obj = dataArray.getJSONObject(i)
                        if (obj.getInt("id") == itemId) {
                            currentTitle = obj.getString("title")
                            txtTitle.text = currentTitle
                            txtSubtitle.text = obj.getString("subtitle")
                            val songsJson = obj.getJSONArray("songs").toString()
                            val songs: ArrayList<Song> = gson.fromJson(songsJson, sType)
                            songAdapter.submit(songs)
                            txtEmpty.visibility = if (songs.isEmpty()) View.VISIBLE else View.GONE
                        }
                    }
                }
            },
            { }
        )
        queue.add(request)
    }
}