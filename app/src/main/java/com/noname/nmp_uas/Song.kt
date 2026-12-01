package com.noname.nmp_uas

import com.google.gson.annotations.SerializedName

data class Song(
    var id: Int,
    @SerializedName("song_name")
    var title: String,
    var artist: String,
    var duration: String,
    @SerializedName("album")
    var albumTitle: String,
    var genre: String = "Pop",
    @SerializedName("image_url")
    var imageUrl: String = ""
) {
    override fun toString() = "$title ($duration)"
}