package com.simats.equipmentrental

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.util.Locale

class LanguageSelectionActivity : AppCompatActivity() {

    private var selectedLanguage = "en"
    
    private lateinit var cardEnglish: MaterialCardView
    private lateinit var cardTelugu: MaterialCardView
    private lateinit var ivCheckEnglish: ImageView
    private lateinit var ivCheckTelugu: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language_selection)

        cardEnglish = findViewById(R.id.cardEnglish)
        cardTelugu = findViewById(R.id.cardTelugu)
        ivCheckEnglish = findViewById(R.id.ivCheckEnglish)
        ivCheckTelugu = findViewById(R.id.ivCheckTelugu)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        // Load current language
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        selectedLanguage = sharedPref.getString("app_language", "en") ?: "en"
        updateSelection()

        // Language selection
        cardEnglish.setOnClickListener {
            selectedLanguage = "en"
            updateSelection()
        }

        cardTelugu.setOnClickListener {
            selectedLanguage = "te"
            updateSelection()
        }

        // Save button
        findViewById<MaterialButton>(R.id.btnSaveLanguage).setOnClickListener {
            saveLanguage()
        }
    }

    private fun updateSelection() {
        val greenColor = android.graphics.Color.parseColor("#16A34A")
        val grayColor = android.graphics.Color.parseColor("#E5E7EB")
        
        if (selectedLanguage == "en") {
            cardEnglish.setStrokeColor(android.content.res.ColorStateList.valueOf(greenColor))
            cardEnglish.strokeWidth = 2.dpToPx()
            ivCheckEnglish.visibility = View.VISIBLE

            cardTelugu.setStrokeColor(android.content.res.ColorStateList.valueOf(grayColor))
            cardTelugu.strokeWidth = 1.dpToPx()
            ivCheckTelugu.visibility = View.GONE
        } else {
            cardTelugu.setStrokeColor(android.content.res.ColorStateList.valueOf(greenColor))
            cardTelugu.strokeWidth = 2.dpToPx()
            ivCheckTelugu.visibility = View.VISIBLE

            cardEnglish.setStrokeColor(android.content.res.ColorStateList.valueOf(grayColor))
            cardEnglish.strokeWidth = 1.dpToPx()
            ivCheckEnglish.visibility = View.GONE
        }
    }

    private fun saveLanguage() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        sharedPref.edit().putString("app_language", selectedLanguage).apply()

        // Apply locale change
        val locale = Locale(selectedLanguage)
        Locale.setDefault(locale)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)

        Toast.makeText(this, 
            if (selectedLanguage == "te") "భాష తెలుగుకు మార్చబడింది" else "Language changed to English", 
            Toast.LENGTH_SHORT
        ).show()

        // Restart app to apply changes
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun Int.dpToPx(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}
