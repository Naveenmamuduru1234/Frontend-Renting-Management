package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var btnSendOtp: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etEmail = findViewById(R.id.etEmail)
        btnSendOtp = findViewById(R.id.btnSendOtp)
    }

    private fun setupClickListeners() {
        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        findViewById<TextView>(R.id.tvBackToLogin).setOnClickListener { finish() }

        btnSendOtp.setOnClickListener { sendOtp() }
    }

    private fun sendOtp() {
        val email = etEmail.text.toString().trim()

        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter a valid email"
            return
        }

        btnSendOtp.isEnabled = false
        btnSendOtp.text = "Sending..."

        ApiClient.apiService.sendOtp(email).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(
                call: Call<GenericResponse>,
                response: Response<GenericResponse>
            ) {
                btnSendOtp.isEnabled = true
                btnSendOtp.text = "Send OTP"

                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    Toast.makeText(
                        this@ForgotPasswordActivity,
                        "OTP sent to your email!",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this@ForgotPasswordActivity, OTPVerificationActivity::class.java)
                    intent.putExtra("email", email)
                    startActivity(intent)
                } else {
                    Toast.makeText(
                        this@ForgotPasswordActivity,
                        res?.message ?: "Failed to send OTP",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                btnSendOtp.isEnabled = true
                btnSendOtp.text = "Send OTP"
                Toast.makeText(
                    this@ForgotPasswordActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}
