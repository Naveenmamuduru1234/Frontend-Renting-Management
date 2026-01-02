package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        loadUserData()
        setupMenuItems()
    }

    private fun loadUserData() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userName = sharedPref.getString("user_name", "User") ?: "User"
        val userEmail = sharedPref.getString("user_email", "user@email.com") ?: "user@email.com"
        val userMobile = sharedPref.getString("user_mobile", "") ?: ""

        // Set name and initials
        findViewById<TextView>(R.id.tvName).text = userName
        val initials = userName.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
        findViewById<TextView>(R.id.tvInitials).text = initials.ifEmpty { "U" }

        // Set contact info
        findViewById<TextView>(R.id.tvEmail).text = userEmail
        findViewById<TextView>(R.id.tvPhone).text = userMobile.ifEmpty { "+91 98765 43210" }
        findViewById<TextView>(R.id.tvPhoneDetail).text = userMobile.ifEmpty { "+91 98765 43210" }

        // Stats (static for now)
        findViewById<TextView>(R.id.tvBookingsCount).text = "12"
        findViewById<TextView>(R.id.tvRating).text = "4.8"
        findViewById<TextView>(R.id.tvWallet).text = "₹2.4K"
    }

    private fun setupMenuItems() {
        findViewById<MaterialCardView>(R.id.cardDashboard).setOnClickListener {
            startActivity(Intent(this, OwnerHomeActivity::class.java))
            finish()
        }

        findViewById<MaterialCardView>(R.id.cardOperator).setOnClickListener {
            startActivity(Intent(this, AddOperatorActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardWallet).setOnClickListener {
            startActivity(Intent(this, WalletActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<ImageView>(R.id.ivEdit).setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Reload user data when returning from EditProfile
        loadUserData()
    }
}
