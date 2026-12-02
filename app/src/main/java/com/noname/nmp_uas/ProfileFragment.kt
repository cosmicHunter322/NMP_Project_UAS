package com.noname.nmp_uas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class ProfileFragment : Fragment() {

    private lateinit var txtProfileName: TextView
    private lateinit var txtProfileHandle: TextView
    private lateinit var txtProfileBio: TextView
    private lateinit var txtPlaylistCount: TextView
    private lateinit var txtLikedSongsCount: TextView
    private lateinit var txtEmptyPlaylist: TextView
    private lateinit var playlistAdapter: PlaylistAdapter

    private var userId = 1
    private var currentName = ""
    private var currentBio = ""
    private var currentEmail = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        txtProfileName = view.findViewById(R.id.txtProfileName)
        txtProfileHandle = view.findViewById(R.id.txtProfileHandle)
        txtProfileBio = view.findViewById(R.id.txtProfileBio)
        txtPlaylistCount = view.findViewById(R.id.txtPlaylistCount)
        txtLikedSongsCount = view.findViewById(R.id.txtLikedSongsCount)
        txtEmptyPlaylist = view.findViewById(R.id.txtEmptyPlaylistProfile)

        val btnShareProfile = view.findViewById<ImageButton>(R.id.btnShareProfile)
        val btnSettings = view.findViewById<ImageButton>(R.id.btnSettings)
        val btnEditProfile = view.findViewById<Button>(R.id.btnEditProfile)
        val recPlaylists = view.findViewById<RecyclerView>(R.id.recProfilePlaylists)

        val prefs = requireContext().getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)
        userId = prefs.getInt("user_id", 1)
        currentName = prefs.getString("name", "SoundWave User") ?: "SoundWave User"
        currentBio = prefs.getString("bio", "Listening on SoundWave") ?: "Listening on SoundWave"
        currentEmail = prefs.getString("email", "agus@gmail.com") ?: "agus@gmail.com"

        bindProfileTexts()

        recPlaylists.layoutManager = LinearLayoutManager(requireContext())
        recPlaylists.isNestedScrollingEnabled = false
        playlistAdapter = PlaylistAdapter(ArrayList()) { playlist ->
            val intent = Intent(requireContext(), PlaylistDetailActivity::class.java)
            intent.putExtra(PlaylistDetailActivity.EXTRA_TYPE, PlaylistDetailActivity.TYPE_PLAYLIST)
            intent.putExtra(PlaylistDetailActivity.EXTRA_ITEM_ID, playlist.id)
            startActivity(intent)
        }
        recPlaylists.adapter = playlistAdapter

        refreshStatsAndPlaylists()
        fetchProfileFromApi()

        btnShareProfile.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                "Dengarkan playlist milik $currentName di aplikasi SoundWave!"
            )
            startActivity(Intent.createChooser(shareIntent, "Bagikan Profil"))
        }

        btnEditProfile.setOnClickListener { showEditProfileDialog() }

        btnSettings.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }
    }

    private fun bindProfileTexts() {
        txtProfileName.text = currentName
        txtProfileHandle.text = "@${currentEmail.substringBefore("@")}"
        txtProfileBio.text = currentBio
    }

    private fun refreshStatsAndPlaylists() {
        if (!isAdded) return
        val ctx = requireContext()
        val playlists = LibraryStore.playlists(ctx)
        playlistAdapter.submit(playlists)
        txtPlaylistCount.text = playlists.size.toString()
        txtLikedSongsCount.text = LibraryStore.likedSongs(ctx).size.toString()
        txtEmptyPlaylist.visibility = if (playlists.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchProfileFromApi() {
        if (!isAdded) return
        val queue = Volley.newRequestQueue(requireContext())
        val url = "${HomeData.BASE_URL}get_profile.php?id=$userId"

        val request = StringRequest(
            com.android.volley.Request.Method.GET,
            url,
            { response ->
                if (!isAdded) return@StringRequest
                try {
                    val json = JSONObject(response)
                    if (json.optString("result") == "SUCCESS") {
                        val data = json.getJSONObject("data")
                        currentName = data.optString("name", currentName)
                        currentBio = data.optString("bio", currentBio)
                        currentEmail = data.optString("email", currentEmail)

                        requireContext().getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)
                            .edit()
                            .putString("name", currentName)
                            .putString("bio", currentBio)
                            .putString("email", currentEmail)
                            .apply()

                        bindProfileTexts()
                    }
                } catch (_: Exception) {
                }
            },
            { }
        )
        queue.add(request)
    }

    private fun showEditProfileDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_profile, null)
        val edtName = dialogView.findViewById<EditText>(R.id.edtEditName)
        val edtBio = dialogView.findViewById<EditText>(R.id.edtEditBio)

        edtName.setText(currentName)
        edtBio.setText(currentBio)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val newName = edtName.text.toString().trim()
                val newBio = edtBio.text.toString().trim()
                if (newName.isNotEmpty()) {
                    updateProfileToApi(newName, newBio)
                } else {
                    Toast.makeText(requireContext(), "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateProfileToApi(newName: String, newBio: String) {
        val ctx = requireContext()
        val queue = Volley.newRequestQueue(ctx)
        val url = "${HomeData.BASE_URL}update_profile.php"

        val request = object : StringRequest(
            Method.POST,
            url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (json.optString("result") == "SUCCESS") {
                        currentName = newName
                        currentBio = newBio
                        bindProfileTexts()

                        ctx.getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)
                            .edit()
                            .putString("name", newName)
                            .putString("bio", newBio)
                            .apply()

                        Toast.makeText(ctx, "Profil berhasil disimpan ke database", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(ctx, json.optString("message", "Gagal menyimpan profil"), Toast.LENGTH_SHORT).show()
                    }
                } catch (_: Exception) {
                    Toast.makeText(ctx, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(ctx, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = userId.toString()
                params["name"] = newName
                params["bio"] = newBio
                return params
            }
        }
        queue.add(request)
    }

    override fun onResume() {
        super.onResume()
        refreshStatsAndPlaylists()
    }
}