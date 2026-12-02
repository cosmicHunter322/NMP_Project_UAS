package com.noname.nmp_uas

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPreferences = getSharedPreferences("SoundWavePrefs", MODE_PRIVATE)
        val isDark = sharedPreferences.getBoolean("dark_mode", true)
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val txtRegister = findViewById<TextView>(R.id.txtRegister)

        btnLogin.setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString()

            if (email.isEmpty()) {
                edtEmail.error = "Email harus diisi"
                edtEmail.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                edtPassword.error = "Password harus diisi"
                edtPassword.requestFocus()
                return@setOnClickListener
            }

            val q = Volley.newRequestQueue(this)
            val url = "${HomeData.BASE_URL}login.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST,
                url,
                Response.Listener<String> { response ->
                    Log.d("apiresult", response)
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val data = obj.getJSONObject("data")
                        sharedPreferences.edit()
                            .putInt("user_id", data.getInt("id"))
                            .putString("name", data.getString("name"))
                            .putString("email", data.getString("email"))
                            .putString("bio", data.optString("bio", ""))
                            .putBoolean("is_logged_in", true)
                            .apply()

                        Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, obj.optString("message", "Login gagal"), Toast.LENGTH_SHORT).show()
                    }
                },
                Response.ErrorListener { error ->
                    Log.e(
                        "apiresult",
                        "${error::class.java.simpleName}: ${error.toString()} | msg=${error.message}"
                    )
                    Toast.makeText(
                        this,
                        "Error: ${error::class.java.simpleName}",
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

            q.add(stringRequest)
        }

        txtRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}