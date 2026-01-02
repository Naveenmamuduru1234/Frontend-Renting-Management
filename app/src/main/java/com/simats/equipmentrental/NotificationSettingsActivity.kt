package com.simats.equipmentrental

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial

class NotificationSettingsActivity : AppCompatActivity() {

    private lateinit var switchPush: SwitchMaterial
    private lateinit var switchBooking: SwitchMaterial
    private lateinit var switchPayment: SwitchMaterial
    private lateinit var switchPromo: SwitchMaterial
    private lateinit var switchEmail: SwitchMaterial

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_settings)

        initViews()
        loadPreferences()
        setupClickListeners()
    }

    private fun initViews() {
        switchPush = findViewById(R.id.switchPush)
        switchBooking = findViewById(R.id.switchBooking)
        switchPayment = findViewById(R.id.switchPayment)
        switchPromo = findViewById(R.id.switchPromo)
        switchEmail = findViewById(R.id.switchEmail)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }
    }

    private fun loadPreferences() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)

        switchPush.isChecked = sharedPref.getBoolean("notif_push", true)
        switchBooking.isChecked = sharedPref.getBoolean("notif_booking", true)
        switchPayment.isChecked = sharedPref.getBoolean("notif_payment", true)
        switchPromo.isChecked = sharedPref.getBoolean("notif_promo", false)
        switchEmail.isChecked = sharedPref.getBoolean("notif_email", true)
    }

    private fun setupClickListeners() {
        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
            savePreferences()
        }
    }

    private fun savePreferences() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        sharedPref.edit().apply {
            putBoolean("notif_push", switchPush.isChecked)
            putBoolean("notif_booking", switchBooking.isChecked)
            putBoolean("notif_payment", switchPayment.isChecked)
            putBoolean("notif_promo", switchPromo.isChecked)
            putBoolean("notif_email", switchEmail.isChecked)
            apply()
        }

        Toast.makeText(this, "Preferences saved successfully!", Toast.LENGTH_SHORT).show()
        finish()
    }
}
