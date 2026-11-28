package com.noname.nmp_uas

import kotlin.random.Random

object HomeData {

    const val ALL_GENRES = "Semua"

    val albums: ArrayList<Album> = arrayListOf(
        Album(1, "Midnight Frequencies", "Neon Harbor", 2024, "EDM", arrayListOf(
            Song(1, "Midnight Echoes", "Neon Harbor", "03:42", "Midnight Frequencies"),
            Song(2, "Neon Skyline", "Neon Harbor", "04:05", "Midnight Frequencies"),
            Song(3, "Bassline Mirage", "Neon Harbor", "03:57", "Midnight Frequencies"),
            Song(4, "Starlit Avenue", "Neon Harbor", "03:21", "Midnight Frequencies")
        )),
        Album(2, "Aurora Fragments", "Aurora Vale", 2023, "Pop", arrayListOf(
            Song(5, "Laser Pulse", "Aurora Vale", "03:06", "Aurora Fragments"),
            Song(6, "Gravity of You", "Aurora Vale", "03:49", "Aurora Fragments"),
            Song(7, "City Lights in Slow Motion", "Aurora Vale", "04:11", "Aurora Fragments"),
            Song(8, "Dreamstate Frequency", "Aurora Vale", "03:28", "Aurora Fragments")
        )),
        Album(3, "Chrome Heartbeat", "Velvet Circuit", 2025, "EDM", arrayListOf(
            Song(9, "Digital Sunrise", "Velvet Circuit", "03:51", "Chrome Heartbeat"),
            Song(10, "Echoes in the Terminal", "Velvet Circuit", "03:39", "Chrome Heartbeat"),
            Song(11, "Parallel Nights", "Velvet Circuit", "04:14", "Chrome Heartbeat"),
            Song(12, "Velvet Static", "Velvet Circuit", "03:24", "Chrome Heartbeat")
        )),
        Album(4, "Senja di Kota", "Kota Senja", 2022, "Indie", arrayListOf(
            Song(13, "Lampu Jalan", "Kota Senja", "03:33", "Senja di Kota"),
            Song(14, "Pulang Sebelum Malam", "Kota Senja", "04:02", "Senja di Kota"),
            Song(15, "Hujan Pertama", "Kota Senja", "03:47", "Senja di Kota"),
            Song(16, "Jendela Kereta", "Kota Senja", "03:18", "Senja di Kota")
        )),
        Album(5, "Sunday Static", "Sunday Static", 2021, "Lo-fi", arrayListOf(
            Song(17, "Slow Coffee", "Sunday Static", "02:58", "Sunday Static"),
            Song(18, "Paper Planes at Noon", "Sunday Static", "03:36", "Sunday Static"),
            Song(19, "Lazy River Loop", "Sunday Static", "04:20", "Sunday Static")
        )),
        Album(6, "Biru Malam", "Biru Malam", 2025, "Indie", arrayListOf(
            Song(20, "Langit Tanpa Bintang", "Biru Malam", "03:55", "Biru Malam"),
            Song(21, "Menunggu Fajar", "Biru Malam", "04:09", "Biru Malam"),
            Song(22, "Ombak Tengah Malam", "Biru Malam", "03:40", "Biru Malam"),
            Song(23, "Sunyi yang Hangat", "Biru Malam", "03:12", "Biru Malam")
        ))
    )

    // Warna sampul (pengganti gambar) supaya tidak perlu menambah drawable
    private val coverColors = intArrayOf(
        0xFF1DB954.toInt(), 0xFF1E88E5.toInt(), 0xFF8E24AA.toInt(),
        0xFFF4511E.toInt(), 0xFF00897B.toInt(), 0xFFC2185B.toInt()
    )

    fun coverColor(id: Int): Int = coverColors[Math.floorMod(id, coverColors.size)]

    fun allSongs(): ArrayList<Song> {
        val result = ArrayList<Song>()
        albums.forEach { result.addAll(it.songs) }
        return result
    }

    fun songById(id: Int): Song? = allSongs().firstOrNull { it.id == id }

    // Genre sebuah lagu = genre album tempat lagu itu berada
    fun genreOf(song: Song): String =
        albums.firstOrNull { it.title == song.albumTitle }?.genre ?: "-"

    // Daftar kategori genre untuk halaman Search ("Semua" + genre unik)
    fun genres(): ArrayList<String> {
        val result = arrayListOf(ALL_GENRES)
        albums.forEach { if (!result.contains(it.genre)) result.add(it.genre) }
        return result
    }

    // Pencarian: cocokkan judul lagu, artis, album, atau genre; bisa dipersempit dengan kategori genre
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

    // Acak berdasarkan hari: rekomendasi berganti tiap hari, tapi stabil saat layar diputar
    private fun dailyRandom() = Random(System.currentTimeMillis() / 86_400_000L)

    fun recommendedSongs(limit: Int = 8): ArrayList<Song> =
        ArrayList(allSongs().shuffled(dailyRandom()).take(limit))

    fun recommendedAlbums(limit: Int = 6): ArrayList<Album> =
        ArrayList(albums.shuffled(dailyRandom()).take(limit))
}
