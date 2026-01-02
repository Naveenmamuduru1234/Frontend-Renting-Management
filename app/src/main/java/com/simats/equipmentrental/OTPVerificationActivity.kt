package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OTPVerificationActivity : AppCompatActivity() {

    private lateinit var otpFields: List<EditText>
    private lateinit var tvTimer: TextView
    private lateinit var tvResend: TextView
    private lateinit var btnVerify: MaterialButton
    private var email: String = ""
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_verification)

        email = intent.getStringExtra("email") ?: ""

        initViews()
        setupOTPInputs()
        setupClickListeners()
        startTimer()
    }

    private fun initViews() {
        otpFields = listOf(
            findViewById(R.id.etOtp1),
            findViewById(R.id.etOtp2),
            findViewById(R.id.etOtp3),
            findViewById(R.id.etOtp4),
            findViewById(R.id.etOtp5),
            findViewById(R.id.etOtp6)
        )
        tvTimer = findViewById(R.id.tvTimer)
        tvResend = findViewById(R.id.tvResend)
        btnVerify = findViewById(R.id.btnVerify)

        findViewById<TextView>(R.id.tvSubtitle).text = "Enter the 6-digit code sent to\n$email"
    }

    private fun setupOTPInputs() {
        for (i in otpFields.indices) {
            otpFields[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && i < otpFields.size - 1) {
                        otpFields[i + 1].requestFocus()
                    } else if (s?.isEmpty() == true && i > 0) {
                        otpFields[i - 1].requestFocus()
                    }
                }
            })
        }
    }

    private fun setupClickListeners() {
        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        tvResend.setOnClickListener { resendOtp() }

        btnVerify.setOnClickListener { verifyOtp() }
    }

    private fun startTimer() {
        tvResend.isEnabled = false
        tvResend.alpha = 0.5f

        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                tvTimer.text = "Resend code in 00:${String.format("%02d", seconds)}"
            }

            override fun onFinish() {
                tvTimer.text = "You can resend now"
                tvResend.isEnabled = true
                tvResend.alpha = 1f
            }
        }.start()
    }

    private fun resendOtp() {
        ApiClient.apiService.sendOtp(email).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(
                call: Call<GenericResponse>,
                response: Response<GenericResponse>
            ) {
                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    Toast.makeText(
                        this@OTPVerificationActivity,
                        "OTP resent!",
                        Toast.LENGTH_SHORT
                    ).show()
                    startTimer()
                    clearOtpFields()
                } else {
                    Toast.makeText(
                        this@OTPVerificationActivity,
                        res?.message ?: "Failed to resend OTP",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                Toast.makeText(
                    this@OTPVerificationActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun clearOtpFields() {
        otpFields.forEach { it.text.clear() }
        otpFields[0].requestFocus()
    }

    private fun verifyOtp() {
        val otp = otpFields.joinToString("") { it.text.toString() }

        if (otp.length != 6) {
            Toast.makeText(this, "Please enter complete OTP", Toast.LENGTH_SHORT).show()
            return
        }

        btnVerify.isEnabled = false
        btnVerify.text = "Verifying..."

        ApiClient.apiService.verifyOtp(email, otp).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(
                call: Call<GenericResponse>,
                response: Response<GenericResponse>
            ) {
                btnVerify.isEnabled = true
                btnVerify.text = "Verify OTP"

                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    val intent = Intent(this@OTPVerificationActivity, ResetPasswordActivity::class.java)
                    intent.putExtra("email", email)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(
                        this@OTPVerificationActivity,
                        res?.message ?: "Invalid OTP",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                btnVerify.isEnabled = true
                btnVerify.text = "Verify OTP"
                Toast.makeText(
                    this@OTPVerificationActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
