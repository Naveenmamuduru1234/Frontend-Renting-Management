package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class OperatorDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_operator_detail)

        // Get operator data from intent
        val operatorId = intent.getIntExtra("operator_id", -1)
        val operatorName = intent.getStringExtra("operator_name") ?: "Operator"
        val operatorRating = intent.getFloatExtra("operator_rating", 4.5f)
        val operatorExperience = intent.getStringExtra("operator_experience") ?: "N/A"
        val operatorJobs = intent.getIntExtra("operator_jobs", 0)
        val operatorPrice = intent.getIntExtra("operator_price", 300)
        val operatorDistance = intent.getFloatExtra("operator_distance", 0f)
        val operatorSpecification = intent.getStringExtra("operator_specification") ?: ""

        // Get booking data
        val equipmentId = intent.getIntExtra("equipment_id", -1)
        val equipmentName = intent.getStringExtra("equipment_name") ?: ""
        val pricePerHour = intent.getDoubleExtra("price_per_hour", 0.0)
        val selectedDate = intent.getStringExtra("selected_date") ?: ""
        val selectedTime = intent.getStringExtra("selected_time") ?: ""
        val selectedDuration = intent.getIntExtra("selected_duration", 0)
        val totalEquipmentPrice = intent.getDoubleExtra("total_equipment_price", 0.0)

        setupViews(operatorName, operatorRating, operatorExperience, operatorJobs, 
                   operatorDistance, operatorSpecification)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnSelectOperator).setOnClickListener {
            val intent = Intent(this, BookingSummaryActivity::class.java).apply {
                putExtra("equipment_id", equipmentId)
                putExtra("equipment_name", equipmentName)
                putExtra("price_per_hour", pricePerHour)
                putExtra("selected_date", selectedDate)
                putExtra("selected_time", selectedTime)
                putExtra("selected_duration", selectedDuration)
                putExtra("total_equipment_price", totalEquipmentPrice)
                putExtra("operator_id", operatorId)
                putExtra("operator_name", operatorName)
                putExtra("operator_rating", operatorRating)
                putExtra("operator_experience", operatorExperience)
                putExtra("operator_price", operatorPrice.toDouble())
                putExtra("operator_specification", operatorSpecification)
            }
            startActivity(intent)
        }

        // Help & Support - Call emergency number
        findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardHelpSupport).setOnClickListener {
            val callIntent = Intent(Intent.ACTION_DIAL).apply {
                setData(android.net.Uri.parse("tel:1800XXXXXXX"))
            }
            startActivity(callIntent)
        }
    }

    private fun setupViews(name: String, rating: Float, experience: String, 
                           jobs: Int, distance: Float, specification: String) {
        // Set initials
        val initials = name.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
        findViewById<TextView>(R.id.tvInitials).text = initials

        findViewById<TextView>(R.id.tvOperatorName).text = name
        findViewById<TextView>(R.id.tvRating).text = "$rating ($jobs reviews)"
        
        // Parse experience years
        val expYears = experience.filter { it.isDigit() }.ifEmpty { "0" }
        findViewById<TextView>(R.id.tvExperience).text = expYears
        findViewById<TextView>(R.id.tvJobsDone).text = jobs.toString()
        findViewById<TextView>(R.id.tvDistance).text = String.format("%.1f", distance)

        // Generate about text
        findViewById<TextView>(R.id.tvAbout).text = 
            "Experienced operator with $experience of expertise in various farming operations. " +
            "Certified and trained in modern farming equipment handling."

        // Add specialization chips
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupSpecialization)
        val specs = specification.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        
        if (specs.isEmpty()) {
            // Add default specs
            listOf("Tractors", "Tillers", "Harvesters").forEach { specName ->
                addChip(chipGroup, specName)
            }
        } else {
            specs.forEach { specName ->
                addChip(chipGroup, specName)
            }
        }
    }

    private fun addChip(chipGroup: ChipGroup, text: String) {
        val chip = Chip(this).apply {
            this.text = text
            isClickable = false
            chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#E0F2FE")
            )
            setTextColor(android.graphics.Color.parseColor("#0284C7"))
        }
        chipGroup.addView(chip)
    }
}
