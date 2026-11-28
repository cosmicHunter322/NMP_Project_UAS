package com.noname.nmp_uas

// Album berisi daftar lagu (composition seperti Playlist -> songs, Week 11 slide 26)
data class Album(
    var id: Int,
    var title: String,
    var artist: String,
    var year: Int,
    var genre: String,
    var songs: ArrayList<Song>
)
