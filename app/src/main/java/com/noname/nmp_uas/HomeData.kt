package com.noname.nmp_uas

import android.content.Context
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject
import kotlin.random.Random

object HomeData {

    const val BASE_URL = "http://10.5.51.254/UAS_music/"
    const val ALL_GENRES = "Semua"

    val albums: ArrayList<Album> = arrayListOf()
    private val songsCache: ArrayList<Song> = arrayListOf()

    private val coverColors = intArrayOf(
        0xFF1DB954.toInt(), 0xFF1E88E5.toInt(), 0xFF8E24AA.toInt(),
        0xFFF4511E.toInt(), 0xFF00897B.toInt(), 0xFFC2185B.toInt()
    )

    fun coverColor(id: Int): Int = coverColors[Math.floorMod(id, coverColors.size)]

    fun loadFromServer(context: Context, onLoaded: () -> Unit) {
        val queue = Volley.newRequestQueue(context)
        val gson = Gson()

        val songRequest = StringRequest(
            Request.Method.GET,
            "${BASE_URL}get_song.php",
            { response ->
                val json = JSONObject(response)
                if (json.getString("result") == "SUCCESS") {
                    val dataJson = json.getJSONArray("data").toString()
                    val sType = object : TypeToken<ArrayList<Song>>() {}.type
                    val parsedSongs: ArrayList<Song> = gson.fromJson(dataJson, sType)

                    songsCache.clear()
                    songsCache.addAll(parsedSongs)
                }

                val playlistRequest = StringRequest(
                    Request.Method.GET,
                    "${BASE_URL}get_playlist.php",
                    { pResponse ->
                        val pJson = JSONObject(pResponse)
                        if (pJson.getString("result") == "SUCCESS") {
                            val pDataJson = pJson.getJSONArray("data").toString()
                            val pType = object : TypeToken<ArrayList<Album>>() {}.type
                            val parsedPlaylists: ArrayList<Album> = gson.fromJson(pDataJson, pType)

                            albums.clear()
                            albums.addAll(parsedPlaylists)
                        }
                        onLoaded()
                    },
                    { onLoaded() }
                )
                queue.add(playlistRequest)
            },
            { onLoaded() }
        )
        queue.add(songRequest)
    }

    fun allSongs(): ArrayList<Song> {
        if (songsCache.isNotEmpty()) return ArrayList(songsCache)
        val result = ArrayList<Song>()
        albums.forEach { result.addAll(it.songs) }
        return result
    }

    fun songById(id: Int): Song? = allSongs().firstOrNull { it.id == id }

    fun genreOf(song: Song): String =
        if (song.genre.isNotEmpty()) song.genre
        else albums.firstOrNull { it.title == song.albumTitle }?.genre ?: "-"

    fun genres(): ArrayList<String> {
        val result = arrayListOf(ALL_GENRES)
        allSongs().forEach {
            if (it.genre.isNotEmpty() && !result.contains(it.genre)) {
                result.add(it.genre)
            }
        }
        return result
    }

    fun search(query: String, genre: String): ArrayList<Song> {
        val q = query.trim().lowercase()
        return ArrayList(allSongs().filter { song ->
            val g = genreOf(song)
            val genreOk = genre == ALL_GENRES || g == genre
            val queryOk = q.isEmpty() ||
                    song.title.lowercase().contains(q) ||
                    song.artist.lowercase().contains(q) ||
                    song.albumTitle.lowercase().contains(q) ||
                    g.lowercase().contains(q)
            genreOk && queryOk
        })
    }

    private fun dailyRandom() = Random(System.currentTimeMillis() / 86_400_000L)

    fun recommendedSongs(limit: Int = 8): ArrayList<Song> =
        ArrayList(allSongs().shuffled(dailyRandom()).take(limit))

    fun recommendedAlbums(limit: Int = 6): ArrayList<Album> =
        ArrayList(albums.shuffled(dailyRandom()).take(limit))
}