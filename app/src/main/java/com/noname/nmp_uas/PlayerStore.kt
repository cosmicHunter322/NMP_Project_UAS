package com.noname.nmp_uas

object PlayerStore {
    var currentSong: Song? = null
    var isPlaying: Boolean = false

    fun play(song: Song) {
        currentSong = song
        isPlaying = true
    }

    fun togglePlayPause(): Boolean {
        isPlaying = !isPlaying
        return isPlaying
    }

    fun nextSong(): Song? {
        val list = HomeData.allSongs()
        if (list.isEmpty()) return null
        val idx = list.indexOfFirst { it.id == currentSong?.id }
        val next = if (idx == -1 || idx + 1 >= list.size) list[0] else list[idx + 1]
        currentSong = next
        isPlaying = true
        return next
    }

    fun prevSong(): Song? {
        val list = HomeData.allSongs()
        if (list.isEmpty()) return null
        val idx = list.indexOfFirst { it.id == currentSong?.id }
        val prev = if (idx <= 0) list[list.size - 1] else list[idx - 1]
        currentSong = prev
        isPlaying = true
        return prev
    }
}