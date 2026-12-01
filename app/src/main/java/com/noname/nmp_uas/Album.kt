package com.noname.nmp_uas

import com.google.gson.annotations.SerializedName

data class Album(
    var id: Int,
    var title: String,
    var artist: String = "",
    var year: Int = 2024,
    var genre: String = "Pop",
    var songs: ArrayList<Song> = arrayListOf(),
    var subtitle: String = "",
    var description: String = "",
    @SerializedName("image_url")
    var imageUrl: String = "",
    @SerializedName("num_likes")
    var numLikes: Int = 0
)