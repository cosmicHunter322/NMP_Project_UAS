package com.noname.nmp_uas

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class UserPlaylist(var id: Int, var name: String, var songIds: ArrayList<Int>)

object LibraryStore {

    private const val PREFS_LIBRARY = "SoundWaveLibrary"
    private const val PREFS_SESSION = "SoundWavePrefs"

    private fun sessionPrefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_SESSION, Context.MODE_PRIVATE)

    private fun libraryPrefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_LIBRARY, Context.MODE_PRIVATE)

    private fun activeUserId(context: Context): Int {
        val id = sessionPrefs(context).getInt("user_id", -1)
        return if (id > 0) id else 0
    }

    private fun keyLiked(context: Context): String = "liked_song_ids_user_${activeUserId(context)}"

    private fun keyPlaylists(context: Context): String = "playlists_user_${activeUserId(context)}"

    private fun likedIds(context: Context): Set<Int> {
        val prefs = libraryPrefs(context)
        val key = keyLiked(context)
        val rawSet = prefs.getStringSet(key, null) ?: emptySet()
        return rawSet.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun isLiked(context: Context, songId: Int): Boolean = likedIds(context).contains(songId)

    fun toggleLike(context: Context, songId: Int): Boolean {
        val prefs = libraryPrefs(context)
        val key = keyLiked(context)
        val set = HashSet(prefs.getStringSet(key, emptySet()) ?: emptySet())
        val songKey = songId.toString()
        val nowLiked = if (set.contains(songKey)) {
            set.remove(songKey)
            false
        } else {
            set.add(songKey)
            true
        }
        prefs.edit().putStringSet(key, set).apply()
        return nowLiked
    }

    fun likedSongs(context: Context): ArrayList<Song> {
        val ids = likedIds(context)
        return ArrayList(HomeData.allSongs().filter { ids.contains(it.id) })
    }

    fun playlists(context: Context): ArrayList<UserPlaylist> {
        val result = ArrayList<UserPlaylist>()
        try {
            val raw = libraryPrefs(context).getString(keyPlaylists(context), "[]") ?: "[]"
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val songs = obj.getJSONArray("songs")
                val ids = ArrayList<Int>()
                for (j in 0 until songs.length()) ids.add(songs.getInt(j))
                result.add(UserPlaylist(obj.getInt("id"), obj.getString("name"), ids))
            }
        } catch (_: Exception) {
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
        libraryPrefs(context).edit().putString(keyPlaylists(context), arr.toString()).apply()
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

    fun removeSongFromPlaylist(context: Context, playlistId: Int, songId: Int): Boolean {
        val list = playlists(context)
        val playlist = list.firstOrNull { it.id == playlistId } ?: return false
        val removed = playlist.songIds.remove(songId)
        if (removed) {
            save(context, list)
        }
        return removed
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