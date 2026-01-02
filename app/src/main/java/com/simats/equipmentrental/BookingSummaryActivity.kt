package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

class BookingSummaryActivity : AppCompatActivity() {

    private var equipmentId: Int = -1
    private var operatorId: Int = -1
    private var totalAmount: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_summary)

        // Get booking data
        equipmentId = intent.getIntExtra("equipment_id", -1)
        val equipmentName = intent.getStringExtra("equipment_name") ?: "Equipment"
        val pricePerHour = intent.getDoubleExtra("price_per_hour", 0.0)
        val selectedDate = intent.getStringExtra("selected_date") ?: ""
        val selectedTime = intent.getStringExtra("selected_time") ?: ""
        val selectedDuration = intent.getIntExtra("selected_duration", 0)
        val totalEquipmentPrice = intent.getDoubleExtra("total_equipment_price", 0.0)

        // Operator data
        operatorId = intent.getIntExtra("operator_id", -1)
        val operatorName = intent.getStringExtra("operator_name") ?: ""
        val operatorRating = intent.getFloatExtra("operator_rating", 0f)
        val operatorExperience = intent.getStringExtra("operator_experience") ?: ""
        val operatorPrice = intent.getDoubleExtra("operator_price", 0.0)
        val operatorSpecification = intent.getStringExtra("operator_specification") ?: ""

        setupViews()
        populateData(equipmentName, selectedDate, selectedTime, selectedDuration,
                     totalEquipmentPrice, operatorId, operatorName, operatorRating,
                     operatorExperience, operatorPrice, operatorSpecification)

        findViewById<Button>(R.id.btnConfirmBooking).setOnClickListener {
            confirmBooking(selectedDate, selectedTime, selectedDuration, operatorName)
        }

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }
    }

    private fun setupViews() {
        // Views are already set in layout
    }

    private fun populateData(equipmentName: String, date: String, time: String, duration: Int,
                             equipmentPrice: Double, operatorId: Int, operatorName: String,
                             operatorRating: Float, operatorExp: String, operatorPrice: Double,
                             operatorSpec: String) {
        // Equipment details
        findViewById<TextView>(R.id.tvEquipmentName).text = equipmentName
        findViewById<TextView>(R.id.tvDate).text = formatDate(date)
        findViewById<TextView>(R.id.tvTimeSlot).text = "$time ($duration hours)"
        findViewById<TextView>(R.id.tvLocation).text = "Your Location"

        // Price breakdown
        findViewById<TextView>(R.id.tvEquipmentLabel).text = "Equipment Rental ($duration hrs)"
        findViewById<TextView>(R.id.tvEquipmentPrice).text = "₹${equipmentPrice.toInt()}"

        val serviceFee = 100.0
        findViewById<TextView>(R.id.tvServiceFee).text = "₹${serviceFee.toInt()}"

        // Operator section
        if (operatorId > 0 && operatorName.isNotEmpty()) {
            val cardOperator = findViewById<MaterialCardView>(R.id.cardOperator)
            cardOperator.visibility = View.VISIBLE

            val initials = operatorName.split(" ")
                .filter { it.isNotEmpty() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
            findViewById<TextView>(R.id.tvOperatorInitials).text = initials
            findViewById<TextView>(R.id.tvOperatorName).text = operatorName
            findViewById<TextView>(R.id.tvOperatorRating).text = String.format("%.1f", operatorRating)
            findViewById<TextView>(R.id.tvOperatorExp).text = "• $operatorExp exp"

            // Add spec chips
            val chipGroup = findViewById<ChipGroup>(R.id.chipGroupSpecs)
            val specs = operatorSpec.split(",").take(3)
            specs.forEach { spec ->
                val chip = Chip(this).apply {
                    text = spec.trim()
                    textSize = 11f
                    chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#F3F4F6")
                    )
                    setTextColor(android.graphics.Color.parseColor("#374151"))
                }
                chipGroup.addView(chip)
            }

            // Operator fee
            val operatorTotal = operatorPrice * duration
            val layoutOperatorFee = findViewById<LinearLayout>(R.id.layoutOperatorFee)
            layoutOperatorFee.visibility = View.VISIBLE
            findViewById<TextView>(R.id.tvOperatorFeeLabel).text = "Operator Fee ($duration hrs)"
            findViewById<TextView>(R.id.tvOperatorFee).text = "₹${operatorTotal.toInt()}"

            totalAmount = equipmentPrice + operatorTotal + serviceFee
        } else {
            totalAmount = equipmentPrice + serviceFee
        }

        findViewById<TextView>(R.id.tvTotalAmount).text = "₹${totalAmount.toInt()}"
    }

    private fun formatDate(dateStr: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)
            val date = inputFormat.parse(dateStr)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateStr
        }
    }

    private fun confirmBooking(date: String, time: String, duration: Int, operatorName: String) {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        val startDateTime = "$date $time"
        val endDateTime = calculateEndTime(date, time, duration)

        val opId = if (operatorId > 0) operatorId else null

        ApiClient.apiService.bookEquipment(
            equipmentId, userId, startDateTime, endDateTime, totalAmount, opId
        ).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    // Navigate to confirmation screen
                    val equipmentName = intent.getStringExtra("equipment_name") ?: "Equipment"
                    val confirmIntent = Intent(this@BookingSummaryActivity, BookingConfirmationActivity::class.java).apply {
                        putExtra("operator_name", operatorName)
                        putExtra("operator_id", operatorId)
                        putExtra("booking_date", date)
                        putExtra("booking_time", time)
                        putExtra("duration", duration)
                        putExtra("total_amount", totalAmount)
                        putExtra("equipment_id", equipmentId)
                        putExtra("equipment_name", equipmentName)
                    }
                    startActivity(confirmIntent)
                    finish()
                } else {
                    Toast.makeText(this@BookingSummaryActivity, 
                        response.body()?.message ?: "Booking failed", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                Toast.makeText(this@BookingSummaryActivity, 
                    "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun calculateEndTime(date: String, time: String, duration: Int): String {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd h:mm a", Locale.US)
            val startDate = format.parse("$date $time")
            val calendar = java.util.Calendar.getInstance()
            calendar.time = startDate!!
            calendar.add(java.util.Calendar.HOUR, duration)
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(calendar.time)
        } catch (e: Exception) {
            date
        }
    }
}
