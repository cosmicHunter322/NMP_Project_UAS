package com.noname.nmp_uas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnBack = findViewById<ImageButton>(R.id.btnBackSettings)
        val switchDarkMode = findViewById<SwitchMaterial>(R.id.switchDarkMode)
        val spinnerQuality = findViewById<Spinner>(R.id.spinnerAudioQuality)
        val chkDataSaver = findViewById<CheckBox>(R.id.chkDataSaver)
        val chkNotification = findViewById<CheckBox>(R.id.chkNotification)
        val radioGroupLang = findViewById<RadioGroup>(R.id.radioGroupLanguage)
        val rbIndonesian = findViewById<RadioButton>(R.id.rbIndonesian)
        val rbEnglish = findViewById<RadioButton>(R.id.rbEnglish)
        val btnSave = findViewById<Button>(R.id.btnSaveSettings)
        val btnLogout = findViewById<Button>(R.id.btnLogoutSettings)

        val prefs = getSharedPreferences("SoundWavePrefs", Context.MODE_PRIVATE)

        val qualityList = arrayOf("Otomatis", "Rendah (96 kbps)", "Normal (160 kbps)", "Tinggi (320 kbps)")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, qualityList)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerQuality.adapter = spinnerAdapter

        val isDark = prefs.getBoolean("dark_mode", true)
        val savedQualityPos = prefs.getInt("audio_quality", 0)
        val isDataSaver = prefs.getBoolean("data_saver", false)
        val isNotif = prefs.getBoolean("notif_enabled", true)
        val savedLang = prefs.getString("language", "ID")

        switchDarkMode.isChecked = isDark
        spinnerQuality.setSelection(savedQualityPos)
        chkDataSaver.isChecked = isDataSaver
        chkNotification.isChecked = isNotif
        if (savedLang == "EN") {
            rbEnglish.isChecked = true
        } else {
            rbIndonesian.isChecked = true
        }

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark_mode", isChecked).apply()
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        btnSave.setOnClickListener {
            val selectedLang = if (radioGroupLang.checkedRadioButtonId == R.id.rbEnglish) "EN" else "ID"
            val editor = prefs.edit()
            editor.putInt("audio_quality", spinnerQuality.selectedItemPosition)
            editor.putBoolean("data_saver", chkDataSaver.isChecked)
            editor.putBoolean("notif_enabled", chkNotification.isChecked)
            editor.putString("language", selectedLang)
            editor.apply()

            Toast.makeText(this, "Pengaturan berhasil disimpan", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Apakah Anda yakin ingin keluar dari akun?")
                .setPositiveButton("Ya") { _, _ ->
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