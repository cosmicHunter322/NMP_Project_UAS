package com.noname.nmp_uas

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val edtName = findViewById<EditText>(R.id.edtName)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val edtConfirmPassword =
            findViewById<EditText>(R.id.edtConfirmPassword)

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val txtBackLogin = findViewById<TextView>(R.id.txtBackLogin)

        val sharedPreferences = getSharedPreferences(
            "SoundWavePrefs",
            MODE_PRIVATE
        )

        btnRegister.setOnClickListener {

            val name = edtName.text.toString().trim()
            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString()
            val confirmPassword =
                edtConfirmPassword.text.toString()

            when {

                name.isEmpty() -> {
                    edtName.error = "Nama harus diisi"
                    edtName.requestFocus()
                }

                email.isEmpty() -> {
                    edtEmail.error = "Email harus diisi"
                    edtEmail.requestFocus()
                }

                !android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches() -> {
                    edtEmail.error = "Format email tidak valid"
                    edtEmail.requestFocus()
                }

                password.length < 6 -> {
                    edtPassword.error = "Minimal 6 karakter"
                    edtPassword.requestFocus()
                }

                password != confirmPassword -> {
                    edtConfirmPassword.error =
                        "Password tidak cocok"
                    edtConfirmPassword.requestFocus()
                }

                else -> {

                    // Simpan data akun
                    val saved = sharedPreferences.edit()
                        .putString("name", name)
                        .putString("email", email)
                        .putString("password", password)
                        .commit()

                    if (saved) {

                        Toast.makeText(
                            this,
                            "Registrasi berhasil disimpan",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Kembali ke halaman Login
                        finish()

                    } else {

                        Toast.makeText(
                            this,
                            "Gagal menyimpan akun",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        txtBackLogin.setOnClickListener {
            finish()
        }
    }
}
