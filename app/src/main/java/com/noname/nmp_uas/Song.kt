package com.noname.nmp_uas

data class Song(
    var id: Int,
    var title: String,
    var artist: String,
    var duration: String,
    var albumTitle: String
) {
    override fun toString() = "$title ($duration)"
}
