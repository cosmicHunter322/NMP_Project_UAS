package com.noname.nmp_uas

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("SoundWavePrefs", MODE_PRIVATE)
        val isDark = prefs.getBoolean("dark_mode", true)
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val edtName = findViewById<EditText>(R.id.edtName)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val edtConfirmPassword = findViewById<EditText>(R.id.edtConfirmPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val txtBackLogin = findViewById<TextView>(R.id.txtBackLogin)

        btnRegister.setOnClickListener {
            val name = edtName.text.toString().trim()
            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString()
            val confirmPassword = edtConfirmPassword.text.toString()

            when {
                name.isEmpty() -> {
                    edtName.error = "Nama harus diisi"
                    edtName.requestFocus()
                }
                email.isEmpty() -> {
                    edtEmail.error = "Email harus diisi"
                    edtEmail.requestFocus()
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    edtEmail.error = "Format email tidak valid"
                    edtEmail.requestFocus()
                }
                password.length < 6 -> {
                    edtPassword.error = "Minimal 6 karakter"
                    edtPassword.requestFocus()
                }
                password != confirmPassword -> {
                    edtConfirmPassword.error = "Password tidak cocok"
                    edtConfirmPassword.requestFocus()
                }
                else -> {
                    val url = "${HomeData.BASE_URL}register.php"
                    val queue = Volley.newRequestQueue(this)

                    val stringRequest = object : StringRequest(
                        Request.Method.POST, url,
                        { response ->
                            val obj = JSONObject(response)
                            if (obj.getString("result") == "SUCCESS") {
                                Toast.makeText(this, "Registrasi berhasil", Toast.LENGTH_SHORT).show()
                                finish()
                            } else {
                                Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                            }
                        },
                        { error ->
                            Toast.makeText(this, "Koneksi gagal: ${error.message}", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        override fun getParams(): MutableMap<String, String> {
                            val params = HashMap<String, String>()
                            params["name"] = name
                            params["email"] = email
                            params["password"] = password
                            return params
                        }
                    }
                    queue.add(stringRequest)
                }
            }
        }

        txtBackLogin.setOnClickListener {
            finish()
        }
    }
}