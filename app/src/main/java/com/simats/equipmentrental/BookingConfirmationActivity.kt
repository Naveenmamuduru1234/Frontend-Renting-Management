package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Locale

class BookingConfirmationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_confirmation)

        val operatorName = intent.getStringExtra("operator_name") ?: ""
        val operatorId = intent.getIntExtra("operator_id", -1)
        val bookingDate = intent.getStringExtra("booking_date") ?: ""
        val bookingTime = intent.getStringExtra("booking_time") ?: ""
        val duration = intent.getIntExtra("duration", 0)
        val totalAmount = intent.getDoubleExtra("total_amount", 0.0)
        val equipmentId = intent.getIntExtra("equipment_id", -1)
        val equipmentName = intent.getStringExtra("equipment_name") ?: "Equipment"

        setupViews(operatorName, operatorId, bookingDate, bookingTime, duration)

        findViewById<Button>(R.id.btnGoToHome).setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }

        // Rate Experience button
        findViewById<Button>(R.id.btnRateExperience)?.setOnClickListener {
            val ratingIntent = Intent(this, RatingActivity::class.java)
            ratingIntent.putExtra("equipment_id", equipmentId)
            ratingIntent.putExtra("operator_id", operatorId)
            ratingIntent.putExtra("equipment_name", equipmentName)
            startActivity(ratingIntent)
        }
    }

    private fun setupViews(operatorName: String, operatorId: Int, date: String, 
                           time: String, duration: Int) {
        // Date
        findViewById<TextView>(R.id.tvDate).text = formatDate(date)
        
        // Time slot
        findViewById<TextView>(R.id.tvTimeSlot).text = "$time ($duration hours)"

        // Operator section
        if (operatorId > 0 && operatorName.isNotEmpty()) {
            findViewById<TextView>(R.id.tvSubtitle).text = 
                "Great news! $operatorName has accepted your booking request."

            val cardOperator = findViewById<MaterialCardView>(R.id.cardOperator)
            cardOperator.visibility = View.VISIBLE

            val initials = operatorName.split(" ")
                .filter { it.isNotEmpty() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
            findViewById<TextView>(R.id.tvOperatorInitials).text = initials
            findViewById<TextView>(R.id.tvOperatorName).text = operatorName

            // Show contact options
            findViewById<LinearLayout>(R.id.layoutContactOperator).visibility = View.VISIBLE
        } else {
            findViewById<TextView>(R.id.tvSubtitle).text = 
                "Your equipment booking has been confirmed successfully."
        }
    }

    private fun formatDate(dateStr: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale.US)
            val date = inputFormat.parse(dateStr)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateStr
        }
    }
}
