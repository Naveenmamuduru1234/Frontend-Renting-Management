package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.card.MaterialCardView

class OperatorBookingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_operator_booking)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        // Get booking data from intent
        val equipmentId = intent.getIntExtra("equipment_id", -1)
        val equipmentName = intent.getStringExtra("equipment_name") ?: ""
        val pricePerHour = intent.getDoubleExtra("price_per_hour", 0.0)
        val selectedDate = intent.getStringExtra("selected_date") ?: ""
        val selectedTime = intent.getStringExtra("selected_time") ?: ""
        val selectedDuration = intent.getIntExtra("selected_duration", 0)
        val totalEquipmentPrice = intent.getDoubleExtra("total_equipment_price", 0.0)

        val cardYesOperator = findViewById<MaterialCardView>(R.id.cardYesOperator)
        val cardNoOperator = findViewById<MaterialCardView>(R.id.cardNoOperator)

        // Yes, Book Operator - Go to Available Operators list
        cardYesOperator.setOnClickListener {
            val intent = Intent(this, AvailableOperatorsActivity::class.java).apply {
                putExtra("equipment_id", equipmentId)
                putExtra("equipment_name", equipmentName)
                putExtra("price_per_hour", pricePerHour)
                putExtra("selected_date", selectedDate)
                putExtra("selected_time", selectedTime)
                putExtra("selected_duration", selectedDuration)
                putExtra("total_equipment_price", totalEquipmentPrice)
            }
            startActivity(intent)
        }

        // No, I'll Operate - Go directly to Booking Summary
        cardNoOperator.setOnClickListener {
            val intent = Intent(this, BookingSummaryActivity::class.java).apply {
                putExtra("equipment_id", equipmentId)
                putExtra("equipment_name", equipmentName)
                putExtra("price_per_hour", pricePerHour)
                putExtra("selected_date", selectedDate)
                putExtra("selected_time", selectedTime)
                putExtra("selected_duration", selectedDuration)
                putExtra("total_equipment_price", totalEquipmentPrice)
                putExtra("operator_id", -1) // No operator
                putExtra("operator_name", "")
                putExtra("operator_price", 0.0)
            }
            startActivity(intent)
        }
    }
}
