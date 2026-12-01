package com.noname.nmp_uas

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.squareup.picasso.Picasso
import org.json.JSONObject

class ArtistDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ARTIST_NAME = "extra_artist_name"
    }

    private lateinit var imgBanner: ImageView
    private lateinit var txtName: TextView
    private lateinit var txtListeners: TextView
    private lateinit var txtBio: TextView
    private lateinit var txtEmptySongs: TextView
    private lateinit var btnFollow: Button
    private lateinit var songAdapter: SongRowAdapter

    private val baseUrl = "http://10.5.51.254/UAS_music/"
    private var artistName = ""
    private var isFollowing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_artist_detail)

        imgBanner = findViewById(R.id.imgArtistBanner)
        txtName = findViewById(R.id.txtArtistName)
        txtListeners = findViewById(R.id.txtArtistListeners)
        txtBio = findViewById(R.id.txtArtistBio)
        txtEmptySongs = findViewById(R.id.txtArtistEmptySongs)
        btnFollow = findViewById(R.id.btnFollowArtist)
        val btnBack = findViewById<ImageButton>(R.id.btnBackArtist)
        val recSongs = findViewById<RecyclerView>(R.id.recArtistSongs)

        artistName = intent.getStringExtra(EXTRA_ARTIST_NAME) ?: "Neon Harbor"
        txtName.text = artistName

        recSongs.layoutManager = LinearLayoutManager(this)
        recSongs.isNestedScrollingEnabled = false
        songAdapter = SongRowAdapter(ArrayList())
        recSongs.adapter = songAdapter

        val prefs = getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)
        val followKey = "follow_$artistName"
        isFollowing = prefs.getBoolean(followKey, false)
        updateFollowButton()

        btnFollow.setOnClickListener {
            isFollowing = !isFollowing
            prefs.edit().putBoolean(followKey, isFollowing).apply()
            updateFollowButton()
            val msg = if (isFollowing) "Mengikuti $artistName" else "Berhenti mengikuti $artistName"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        btnBack.setOnClickListener {
            finish()
        }

        loadArtistSongs()
        fetchArtistFromApi()
    }

    private fun updateFollowButton() {
        btnFollow.text = getString(
            if (isFollowing) R.string.artist_following else R.string.artist_follow
        )
    }

    private fun loadArtistSongs() {
        val songs = HomeData.allSongs().filter {
            it.artist.equals(artistName, ignoreCase = true)
        }
        songAdapter.submit(songs)
        txtEmptySongs.visibility = if (songs.isEmpty()) View.VISIBLE else View.GONE

        val genre = songs.firstOrNull()?.let { HomeData.genreOf(it) } ?: "Music"
        txtListeners.text = "15.400 monthly listeners • $genre"
    }

    private fun fetchArtistFromApi() {
        val queue = Volley.newRequestQueue(this)
        val encodedName = artistName.replace(" ", "%20")
        val url = "${baseUrl}get_artist.php?name=$encodedName"

        val request = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                val json = JSONObject(response)
                if (json.getString("result") == "SUCCESS") {
                    val data = json.getJSONObject("data")
                    val genre = data.getString("genre")
                    val listeners = data.getInt("monthly_listeners")
                    val bio = data.getString("bio")
                    val imageUrl = data.getString("image_url")

                    txtListeners.text = "$listeners monthly listeners • $genre"
                    txtBio.text = bio

                    if (imageUrl.isNotEmpty()) {
                        Picasso.get()
                            .load(imageUrl)
                            .placeholder(R.drawable.ic_person)
                            .error(R.drawable.ic_person)
                            .into(imgBanner)
                    }
                }
            },
            {
            }
        )
        queue.add(request)
    }
}