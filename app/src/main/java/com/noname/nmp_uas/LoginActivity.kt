package com.noname.nmp_uas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Menghubungkan komponen XML
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val txtRegister = findViewById<TextView>(R.id.txtRegister)

        // Mengambil data akun yang sudah didaftarkan
        val sharedPreferences = getSharedPreferences(
            "SoundWavePrefs",
            MODE_PRIVATE
        )

        // Tombol Login
        btnLogin.setOnClickListener {

            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString()

            when {

                email.isEmpty() -> {
                    edtEmail.error = "Email harus diisi"
                    edtEmail.requestFocus()
                }

                password.isEmpty() -> {
                    edtPassword.error = "Password harus diisi"
                    edtPassword.requestFocus()
                }

                else -> {

                    // Mengambil email dan password tersimpan
                    val savedEmail = sharedPreferences.getString(
                        "email", ""
                    )

                    val savedPassword = sharedPreferences.getString(
                        "password", ""
                    )

                    // Memeriksa kecocokan akun
                    if (
                        !savedEmail.isNullOrEmpty() &&
                        email.equals(savedEmail, ignoreCase = true) &&
                        password == savedPassword
                    ) {

                        Toast.makeText(
                            this,
                            "Login berhasil!",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Masuk ke halaman Home
                        val intent = Intent(
                            this,
                            HomeActivity::class.java
                        )

                        startActivity(intent)
                        finish()

                    } else {

                        Toast.makeText(
                            this,
                            "Email atau password salah!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        // Tombol menuju Register
        txtRegister.setOnClickListener {

            val intent = Intent(
                this,
                RegisterActivity::class.java
            )

            startActivity(intent)
        }
    }
}
