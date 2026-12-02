package com.noname.nmp_uas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)
        val initialDarkMode = prefs.getBoolean("dark_mode", true)
        AppCompatDelegate.setDefaultNightMode(
            if (initialDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnBack = findViewById<ImageButton>(R.id.btnBackSettings)
        val switchDarkMode = findViewById<SwitchMaterial>(R.id.switchDarkMode)
        val spinnerSongSort = findViewById<Spinner>(R.id.spinnerSongSort)
        val chkShowSongDetail = findViewById<CheckBox>(R.id.chkShowSongDetail)
        val chkShowPlaylistDetail = findViewById<CheckBox>(R.id.chkShowPlaylistDetail)
        val btnReset = findViewById<Button>(R.id.btnResetSettings)
        val btnSave = findViewById<Button>(R.id.btnSaveSettings)
        val btnLogout = findViewById<Button>(R.id.btnLogoutSettings)

        val sortOptions = arrayOf(
            "Default",
            "Judul A - Z",
            "Terpopuler / Likes"
        )
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, sortOptions)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSongSort.adapter = spinnerAdapter

        fun loadValuesToUi() {
            switchDarkMode.isChecked = prefs.getBoolean("dark_mode", true)
            spinnerSongSort.setSelection(prefs.getInt("song_sort_order", 0))
            chkShowSongDetail.isChecked = prefs.getBoolean("show_song_detail", true)
            chkShowPlaylistDetail.isChecked = prefs.getBoolean("show_playlist_detail", true)
        }

        loadValuesToUi()

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark_mode", isChecked).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        btnSave.setOnClickListener {
            prefs.edit()
                .putBoolean("dark_mode", switchDarkMode.isChecked)
                .putInt("song_sort_order", spinnerSongSort.selectedItemPosition)
                .putBoolean("show_song_detail", chkShowSongDetail.isChecked)
                .putBoolean("show_playlist_detail", chkShowPlaylistDetail.isChecked)
                .apply()

            Toast.makeText(this, "Pengaturan berhasil disimpan", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnReset.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Reset Pengaturan")
                .setMessage("Kembalikan semua pengaturan ke nilai awal?")
                .setPositiveButton("Ya") { _, _ ->
                    prefs.edit()
                        .putBoolean("dark_mode", true)
                        .putInt("song_sort_order", 0)
                        .putBoolean("show_song_detail", true)
                        .putBoolean("show_playlist_detail", true)
                        .apply()

                    loadValuesToUi()
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                    Toast.makeText(this, "Pengaturan dikembalikan ke awal", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Apakah Anda yakin ingin keluar dari akun?")
                .setPositiveButton("Ya") { _, _ ->
                    prefs.edit()
                        .putBoolean("is_logged_in", false)
                        .remove("user_id")
                        .apply()

                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}