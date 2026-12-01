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
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.squareup.picasso.Picasso
import org.json.JSONObject

class ProfileFragment : Fragment() {

    private lateinit var txtProfileName: TextView
    private lateinit var txtProfileHandle: TextView
    private lateinit var txtProfileBio: TextView
    private lateinit var txtPlaylistCount: TextView
    private lateinit var txtFollowersCount: TextView
    private lateinit var txtFollowingCount: TextView
    private lateinit var txtEmptyPlaylist: TextView
    private lateinit var imgAvatar: ImageView
    private lateinit var playlistAdapter: PlaylistAdapter

    private val baseUrl = "http://10.5.51.254/UAS_music/"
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
        txtFollowersCount = view.findViewById(R.id.txtFollowersCount)
        txtFollowingCount = view.findViewById(R.id.txtFollowingCount)
        txtEmptyPlaylist = view.findViewById(R.id.txtEmptyPlaylistProfile)
        imgAvatar = view.findViewById(R.id.imgAvatar)

        val btnShareProfile = view.findViewById<ImageButton>(R.id.btnShareProfile)
        val btnSettings = view.findViewById<ImageButton>(R.id.btnSettings)
        val btnEditProfile = view.findViewById<Button>(R.id.btnEditProfile)
        val recPlaylists = view.findViewById<RecyclerView>(R.id.recProfilePlaylists)

        val prefs = requireContext().getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)
        currentName = prefs.getString("name", "SoundWave User") ?: "SoundWave User"
        currentEmail = prefs.getString("email", "user@soundwave.com") ?: "user@soundwave.com"

        txtProfileName.text = currentName
        txtProfileHandle.text = "@${currentEmail.substringBefore("@")}"

        recPlaylists.layoutManager = LinearLayoutManager(requireContext())
        recPlaylists.isNestedScrollingEnabled = false
        playlistAdapter = PlaylistAdapter(ArrayList()) { playlist ->
            val intent = Intent(requireContext(), PlaylistDetailActivity::class.java)
            intent.putExtra(PlaylistDetailActivity.EXTRA_TYPE, PlaylistDetailActivity.TYPE_PLAYLIST)
            intent.putExtra(PlaylistDetailActivity.EXTRA_ITEM_ID, playlist.id)
            startActivity(intent)
        }
        recPlaylists.adapter = playlistAdapter

        loadLocalPlaylists()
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

        btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        btnSettings.setOnClickListener {
            val intent = Intent(requireContext(), SettingsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadLocalPlaylists() {
        val playlists = LibraryStore.playlists(requireContext())
        playlistAdapter.submit(playlists)
        txtPlaylistCount.text = playlists.size.toString()
        txtEmptyPlaylist.visibility = if (playlists.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchProfileFromApi() {
        val queue = Volley.newRequestQueue(requireContext())
        val url = "${baseUrl}get_profile.php?email=$currentEmail"

        val request = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                val json = JSONObject(response)
                if (json.getString("result") == "SUCCESS") {
                    val data = json.getJSONObject("data")
                    currentName = data.getString("name")
                    currentBio = data.getString("bio")
                    val username = data.getString("username")
                    val avatarUrl = data.getString("avatar_url")
                    val followers = data.getInt("followers")
                    val following = data.getInt("following")

                    txtProfileName.text = currentName
                    txtProfileHandle.text = "@$username"
                    txtProfileBio.text = currentBio
                    txtFollowersCount.text = followers.toString()
                    txtFollowingCount.text = following.toString()

                    if (avatarUrl.isNotEmpty()) {
                        Picasso.get()
                            .load(avatarUrl)
                            .placeholder(R.drawable.ic_person)
                            .error(R.drawable.ic_person)
                            .into(imgAvatar)
                    }
                }
            },
            {
                txtProfileBio.text = "Offline mode"
            }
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
        val queue = Volley.newRequestQueue(requireContext())
        val url = "${baseUrl}update_profile.php"

        val request = object : StringRequest(
            Method.POST,
            url,
            { response ->
                val json = JSONObject(response)
                if (json.getString("result") == "SUCCESS") {
                    currentName = newName
                    currentBio = newBio
                    txtProfileName.text = newName
                    txtProfileBio.text = newBio

                    val prefs = requireContext().getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)
                    prefs.edit().putString("name", newName).apply()

                    Toast.makeText(requireContext(), "Profil berhasil disimpan", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(requireContext(), "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["email"] = currentEmail
                params["name"] = newName
                params["bio"] = newBio
                return params
            }
        }
        queue.add(request)
    }

    override fun onResume() {
        super.onResume()
        loadLocalPlaylists()
    }
}