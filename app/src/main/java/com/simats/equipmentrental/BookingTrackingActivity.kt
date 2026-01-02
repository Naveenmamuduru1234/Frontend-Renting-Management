package com.simats.equipmentrental

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class BookingTrackingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_tracking)

        // Get data from intent
        val operatorName = intent.getStringExtra("operator_name") ?: "Operator"
        val operatorRating = intent.getFloatExtra("operator_rating", 4.5f)
        val operatorPhone = intent.getStringExtra("operator_phone") ?: ""
        val bookingStatus = intent.getStringExtra("booking_status") ?: "On the Way"

        setupViews(operatorName, operatorRating, bookingStatus)
        setupClickListeners(operatorPhone)
    }

    private fun setupViews(operatorName: String, rating: Float, status: String) {
        // Operator initials
        val initials = operatorName.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
        findViewById<TextView>(R.id.tvOperatorInitials).text = initials

        // Operator details
        findViewById<TextView>(R.id.tvOperatorName).text = operatorName
        findViewById<TextView>(R.id.tvOperatorRating).text = rating.toString()

        // Status
        findViewById<TextView>(R.id.tvStatus).text = when (status) {
            "Confirmed" -> "Booking Confirmed"
            "Assigned" -> "Operator Assigned"
            "On the Way" -> "Equipment is on the way"
            "Arrived" -> "Equipment has arrived"
            "Completed" -> "Work Completed"
            else -> "Equipment is on the way"
        }

        // Set timeline times
        val dateFormat = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())
        val now = Date()
        val calendar = Calendar.getInstance()
        
        calendar.time = now
        calendar.add(Calendar.MINUTE, -5)
        findViewById<TextView>(R.id.tvStep1Time).text = dateFormat.format(calendar.time)
        
        calendar.add(Calendar.MINUTE, 1)
        findViewById<TextView>(R.id.tvStep2Time).text = dateFormat.format(calendar.time)
    }

    private fun setupClickListeners(operatorPhone: String) {
        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        // Call operator
        findViewById<ImageView>(R.id.ivCall).setOnClickListener {
            if (operatorPhone.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$operatorPhone")
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Operator phone not available", Toast.LENGTH_SHORT).show()
            }
        }

        // Chat with operator
        findViewById<ImageView>(R.id.ivChat).setOnClickListener {
            Toast.makeText(this, "Chat feature coming soon", Toast.LENGTH_SHORT).show()
        }
    }
}
