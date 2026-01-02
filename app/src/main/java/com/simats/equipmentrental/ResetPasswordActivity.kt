package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnResetPassword: MaterialButton
    private lateinit var tvReq1: TextView
    private lateinit var tvReq2: TextView
    private lateinit var tvReq3: TextView
    private var email: String = ""
    private var isPassword1Visible = false
    private var isPassword2Visible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        email = intent.getStringExtra("email") ?: ""

        initViews()
        setupClickListeners()
        setupPasswordValidation()
    }

    private fun initViews() {
        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnResetPassword = findViewById(R.id.btnResetPassword)
        tvReq1 = findViewById(R.id.tvReq1)
        tvReq2 = findViewById(R.id.tvReq2)
        tvReq3 = findViewById(R.id.tvReq3)
    }

    private fun setupClickListeners() {
        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        findViewById<ImageView>(R.id.ivTogglePassword1).setOnClickListener {
            isPassword1Visible = !isPassword1Visible
            togglePasswordVisibility(etNewPassword, isPassword1Visible)
        }

        findViewById<ImageView>(R.id.ivTogglePassword2).setOnClickListener {
            isPassword2Visible = !isPassword2Visible
            togglePasswordVisibility(etConfirmPassword, isPassword2Visible)
        }

        btnResetPassword.setOnClickListener { resetPassword() }
    }

    private fun togglePasswordVisibility(editText: EditText, isVisible: Boolean) {
        if (isVisible) {
            editText.transformationMethod = null
        } else {
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
        }
        editText.setSelection(editText.text.length)
    }

    private fun setupPasswordValidation() {
        etNewPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val password = s.toString()
                validatePassword(password)
            }
        })
    }

    private fun validatePassword(password: String) {
        // At least 8 characters
        if (password.length >= 8) {
            tvReq1.setTextColor(getColor(android.R.color.holo_green_dark))
        } else {
            tvReq1.setTextColor(getColor(android.R.color.darker_gray))
        }

        // One uppercase letter
        if (password.any { it.isUpperCase() }) {
            tvReq2.setTextColor(getColor(android.R.color.holo_green_dark))
        } else {
            tvReq2.setTextColor(getColor(android.R.color.darker_gray))
        }

        // One number
        if (password.any { it.isDigit() }) {
            tvReq3.setTextColor(getColor(android.R.color.holo_green_dark))
        } else {
            tvReq3.setTextColor(getColor(android.R.color.darker_gray))
        }
    }

    private fun resetPassword() {
        val newPassword = etNewPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        if (newPassword.isEmpty()) {
            etNewPassword.error = "Password is required"
            return
        }

        if (newPassword.length < 8) {
            etNewPassword.error = "Password must be at least 8 characters"
            return
        }

        if (!newPassword.any { it.isUpperCase() }) {
            etNewPassword.error = "Password must contain an uppercase letter"
            return
        }

        if (!newPassword.any { it.isDigit() }) {
            etNewPassword.error = "Password must contain a number"
            return
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.error = "Please confirm password"
            return
        }

        if (newPassword != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            return
        }

        btnResetPassword.isEnabled = false
        btnResetPassword.text = "Resetting..."

        ApiClient.apiService.resetPassword(email, newPassword).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(
                call: Call<GenericResponse>,
                response: Response<GenericResponse>
            ) {
                btnResetPassword.isEnabled = true
                btnResetPassword.text = "Reset Password"

                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    Toast.makeText(
                        this@ResetPasswordActivity,
                        "Password reset successfully!",
                        Toast.LENGTH_LONG
                    ).show()

                    // Navigate to login
                    val intent = Intent(this@ResetPasswordActivity, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                } else {
                    Toast.makeText(
                        this@ResetPasswordActivity,
                        res?.message ?: "Failed to reset password",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                btnResetPassword.isEnabled = true
                btnResetPassword.text = "Reset Password"
                Toast.makeText(
                    this@ResetPasswordActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}
