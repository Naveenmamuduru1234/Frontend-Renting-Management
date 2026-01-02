package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEt: EditText
    private lateinit var passEt: EditText
    private lateinit var loginBtn: Button
    private lateinit var forgotTv: TextView
    private lateinit var registerTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Bind views
        emailEt = findViewById(R.id.etEmail)
        passEt = findViewById(R.id.etPassword)
        loginBtn = findViewById(R.id.btnLogin)
        forgotTv = findViewById(R.id.tvForgot)
        registerTv = findViewById(R.id.tvRegister)

        loginBtn.setOnClickListener {
            loginUser()
        }

        forgotTv.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        registerTv.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

    }

    private fun loginUser() {
        val email = emailEt.text.toString().trim()
        val password = passEt.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show()
            return
        }

        ApiClient.apiService.loginUser(email, password)
            .enqueue(object : Callback<LoginResponse> {

                override fun onResponse(
                    call: Call<LoginResponse>,
                    response: Response<LoginResponse>
                ) {
                    val res = response.body()
                    if (response.isSuccessful && res?.status == "success") {
                        // Save user data to SharedPreferences
                        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putInt("user_id", res.data?.id?.toIntOrNull() ?: -1)
                            putString("user_name", res.data?.name ?: "")
                            putString("user_email", res.data?.email ?: "")
                            putBoolean("is_logged_in", true)
                            apply()
                        }

                        Toast.makeText(
                            this@LoginActivity,
                            "Welcome ${res.data?.name}",
                            Toast.LENGTH_LONG
                        ).show()

                        // Navigate to TermsConditionsActivity
                        val intent = Intent(this@LoginActivity, TermsConditionsActivity::class.java)
                        startActivity(intent)
                        finish() // Optional: close LoginActivity so user can't go back
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            res?.message ?: "Login failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Server Error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

}
