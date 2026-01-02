package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        // Update current language display
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val currentLang = sharedPref.getString("app_language", "en") ?: "en"
        findViewById<TextView>(R.id.tvCurrentLanguage).text = 
            if (currentLang == "te") "తెలుగు" else "English"

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Notifications
        findViewById<LinearLayout>(R.id.llNotifications).setOnClickListener {
            startActivity(Intent(this, NotificationSettingsActivity::class.java))
        }

        // Display
        findViewById<LinearLayout>(R.id.llDisplay).setOnClickListener {
            Toast.makeText(this, "Display settings coming soon", Toast.LENGTH_SHORT).show()
        }

        // Language
        findViewById<LinearLayout>(R.id.llLanguage).setOnClickListener {
            startActivity(Intent(this, LanguageSelectionActivity::class.java))
        }

        // Change Password
        findViewById<LinearLayout>(R.id.llChangePassword).setOnClickListener {
            Toast.makeText(this, "Change password coming soon", Toast.LENGTH_SHORT).show()
        }

        // Privacy Policy
        findViewById<LinearLayout>(R.id.llPrivacyPolicy).setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }

        // Terms & Conditions
        findViewById<LinearLayout>(R.id.llTerms).setOnClickListener {
            startActivity(Intent(this, TermsConditionsActivity::class.java))
        }

        // About
        findViewById<LinearLayout>(R.id.llAbout).setOnClickListener {
            showAboutDialog()
        }

        // Delete Account
        findViewById<TextView>(R.id.tvDeleteAccount).setOnClickListener {
            showDeleteAccountDialog()
        }
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("About Agro Rent")
            .setMessage("Agro Rent is your one-stop solution for renting agricultural equipment.\n\nVersion: 1.0.0\nBuild: 2025.12.31\n\n© 2025 Agro Rent. All rights reserved.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showDeleteAccountDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete Account")
            .setMessage("Are you sure you want to delete your account? This action cannot be undone and all your data will be permanently deleted.")
            .setPositiveButton("Delete") { _, _ ->
                // Clear all data and go to login
                getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE).edit().clear().apply()
                Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Update language display when returning from language selection
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val currentLang = sharedPref.getString("app_language", "en") ?: "en"
        findViewById<TextView>(R.id.tvCurrentLanguage).text = 
            if (currentLang == "te") "తెలుగు" else "English"
    }
}
