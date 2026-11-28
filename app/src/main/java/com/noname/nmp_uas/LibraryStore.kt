package com.noname.nmp_uas

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class UserPlaylist(var id: Int, var name: String, var songIds: ArrayList<Int>)

object LibraryStore {

    private const val PREFS = "SoundWaveLibrary"
    private const val KEY_LIKED = "liked_song_ids"
    private const val KEY_PLAYLISTS = "playlists"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun likedIds(context: Context): Set<Int> =
        (prefs(context).getStringSet(KEY_LIKED, emptySet()) ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .toSet()

    fun isLiked(context: Context, songId: Int): Boolean = likedIds(context).contains(songId)

    fun toggleLike(context: Context, songId: Int): Boolean {
        val set = HashSet(prefs(context).getStringSet(KEY_LIKED, emptySet()) ?: emptySet())
        val key = songId.toString()
        val nowLiked = if (set.contains(key)) {
            set.remove(key)
            false
        } else {
            set.add(key)
            true
        }
        prefs(context).edit().putStringSet(KEY_LIKED, set).apply()
        return nowLiked
    }

    fun likedSongs(context: Context): ArrayList<Song> {
        val ids = likedIds(context)
        return ArrayList(HomeData.allSongs().filter { ids.contains(it.id) })
    }

    fun playlists(context: Context): ArrayList<UserPlaylist> {
        val result = ArrayList<UserPlaylist>()
        try {
            val raw = prefs(context).getString(KEY_PLAYLISTS, "[]") ?: "[]"
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val songs = obj.getJSONArray("songs")
                val ids = ArrayList<Int>()
                for (j in 0 until songs.length()) ids.add(songs.getInt(j))
                result.add(UserPlaylist(obj.getInt("id"), obj.getString("name"), ids))
            }
        } catch (e: Exception) {
        }
        return result
    }

    private fun save(context: Context, list: List<UserPlaylist>) {
        val arr = JSONArray()
        list.forEach { p ->
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            val songs = JSONArray()
            p.songIds.forEach { songs.put(it) }
            obj.put("songs", songs)
            arr.put(obj)
        }
        prefs(context).edit().putString(KEY_PLAYLISTS, arr.toString()).apply()
    }

    fun createPlaylist(context: Context, name: String): UserPlaylist {
        val list = playlists(context)
        val nextId = (list.maxOfOrNull { it.id } ?: 0) + 1
        val playlist = UserPlaylist(nextId, name, ArrayList())
        list.add(playlist)
        save(context, list)
        return playlist
    }

    fun addSongToPlaylist(context: Context, playlistId: Int, songId: Int): Boolean {
        val list = playlists(context)
        val playlist = list.firstOrNull { it.id == playlistId } ?: return false
        if (playlist.songIds.contains(songId)) return false
        playlist.songIds.add(songId)
        save(context, list)
        return true
    }

    fun removePlaylist(context: Context, playlistId: Int) {
        val list = playlists(context)
        list.removeAll { it.id == playlistId }
        save(context, list)
    }

    fun songsOf(playlist: UserPlaylist): ArrayList<Song> {
        val result = ArrayList<Song>()
        playlist.songIds.forEach { id -> HomeData.songById(id)?.let { result.add(it) } }
        return result
    }
}
