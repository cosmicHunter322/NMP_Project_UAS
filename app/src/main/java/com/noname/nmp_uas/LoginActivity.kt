
package com.noname.nmp_uas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import com.android.volley.Request
import com.android.volley.DefaultRetryPolicy
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val txtRegister = findViewById<TextView>(R.id.txtRegister)

        val sharedPreferences =
            getSharedPreferences("SoundWavePrefs", MODE_PRIVATE)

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

                    // URL API XAMPP untuk Android Emulator
                    val url =
                        "http://10.0.2.2/UAS_music/login.php"

                    val queue = Volley.newRequestQueue(this)

                    val stringRequest = object : StringRequest(
                        Request.Method.POST,
                        url,

                        { response ->

                            try {
                                val obj = JSONObject(response.trim())

                                if (obj.optString("result") == "SUCCESS") {

                                    val data = obj.getJSONObject("data")

                                    sharedPreferences.edit()
                                        .putInt("user_id", data.getInt("id"))
                                        .putString("name", data.getString("name"))
                                        .putString("email", data.getString("email"))
                                        .putString("bio", data.optString("bio", ""))
                                        .putBoolean("is_logged_in", true)
                                        .apply()

                                    Toast.makeText(
                                        this,
                                        "Login berhasil!",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    startActivity(
                                        Intent(this, HomeActivity::class.java)
                                    )

                                    finish()

                                } else {

                                    Toast.makeText(
                                        this,
                                        obj.optString(
                                            "message",
                                            "Login gagal"
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                            } catch (e: Exception) {

                                Toast.makeText(
                                    this,
                                    "Error JSON: ${e.message}\n$response",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },

                        { error ->

                            val statusCode =
                                error.networkResponse?.statusCode

                            val detail =
                                error.message ?: error.toString()

                            Toast.makeText(
                                this,
                                "Koneksi gagal ($statusCode): $detail",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                    ) {

                        override fun getParams(): MutableMap<String, String> {

                            val params = HashMap<String, String>()

                            params["email"] = email
                            params["password"] = password

                            return params
                        }
                    }

                    // Pengaturan timeout Volley
                    stringRequest.retryPolicy = DefaultRetryPolicy(
                        15000,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
                    )

                    queue.add(stringRequest)
                }
            }
        }

        txtRegister.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }
    }
}
