package com.simats.equipmentrental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SelectTimeSlotActivity : AppCompatActivity() {

    private var selectedDate: String? = null
    private var selectedDateDisplay: String? = null  // For display (e.g., "Tue, 29 Dec")
    private var selectedTime: String? = null
    private var selectedDuration: Int? = null // in hours
    private var selectedDurationText: String? = null // For display (e.g., "4 hours")

    private var equipmentId: Int = -1
    private var pricePerHour: Double = 0.0
    private var equipmentName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_time_slot)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        equipmentId = intent.getIntExtra("equipment_id", -1)
        pricePerHour = intent.getStringExtra("price_per_hour")?.toDoubleOrNull() ?: 0.0
        equipmentName = intent.getStringExtra("equipment_name") ?: "Equipment"

        if (equipmentId == -1 || pricePerHour == 0.0) {
            Toast.makeText(this, "Invalid Equipment Data", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupDateChips()
        setupTimeChips()
        setupDurationChips()

        findViewById<Button>(R.id.btnContinue).setOnClickListener {
            showConfirmationDialog()
        }
    }

    private fun setupDateChips() {
        val dateChipGroup: ChipGroup = findViewById(R.id.dateChipGroup)
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("EEE", Locale.US)
        val sdfDisplay = SimpleDateFormat("EEE, dd MMM", Locale.US)
        val sdfDb = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        for (i in 0..5) {
            val chip = createChip(sdf.format(calendar.time), calendar.get(Calendar.DAY_OF_MONTH).toString()) as Chip
            val dbDate = sdfDb.format(calendar.time)
            val displayDate = sdfDisplay.format(calendar.time)
            chip.setOnClickListener { 
                selectedDate = dbDate
                selectedDateDisplay = displayDate
            }
            dateChipGroup.addView(chip)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
    }

    private fun setupTimeChips() {
        val timeChipGroup: ChipGroup = findViewById(R.id.timeChipGroup)
        val times = listOf("6:00 AM", "8:00 AM", "10:00 AM", "12:00 PM", "2:00 PM", "4:00 PM")
        times.forEach { timeString ->
            val chip = createChip(timeString) as Chip
            chip.setOnClickListener { selectedTime = timeString } 
            timeChipGroup.addView(chip)
        }
    }

    private fun setupDurationChips() {
        val durationChipGroup: ChipGroup = findViewById(R.id.durationChipGroup)
        val durations = mapOf("2 hours" to 2, "4 hours" to 4, "8 hours" to 8, "1 day" to 24, "2 days" to 48, "1 week" to 168)
        durations.forEach { (text, hours) ->
            val chip = createChip(text) as Chip
            chip.setOnClickListener { 
                selectedDuration = hours
                selectedDurationText = text
            }
            durationChipGroup.addView(chip)
        }
    }

    private fun createChip(text1: String, text2: String? = null): View {
        val inflater = LayoutInflater.from(this)
        val chip = inflater.inflate(R.layout.item_chip, null, false) as Chip
        chip.text = if (text2 != null) "$text1\n$text2" else text1
        return chip
    }

    private fun showConfirmationDialog() {
        if (selectedDate == null || selectedTime == null || selectedDuration == null) {
            Toast.makeText(this, "Please select a date, time, and duration", Toast.LENGTH_SHORT).show()
            return
        }

        val totalPrice = pricePerHour * selectedDuration!!
        
        val message = """
            📅 Date: ${selectedDateDisplay ?: selectedDate}
            
            🕐 Time: $selectedTime
            
            ⏱️ Duration: $selectedDurationText
            
            💰 Total Price: ₹${String.format("%.0f", totalPrice)}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Confirm Booking")
            .setMessage(message)
            .setPositiveButton("Confirm Booking") { dialog, _ ->
                dialog.dismiss()
                navigateToOperatorBooking()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun navigateToOperatorBooking() {
        val totalPrice = pricePerHour * selectedDuration!!
        
        val intent = android.content.Intent(this, OperatorBookingActivity::class.java).apply {
            putExtra("equipment_id", equipmentId)
            putExtra("equipment_name", equipmentName)
            putExtra("price_per_hour", pricePerHour)
            putExtra("selected_date", selectedDate)
            putExtra("selected_time", selectedTime)
            putExtra("selected_duration", selectedDuration!!)
            putExtra("total_equipment_price", totalPrice)
        }
        startActivity(intent)
    }

    private fun bookEquipment() {
        val totalPrice = pricePerHour * selectedDuration!!
        
        // Get actual logged-in user ID from SharedPreferences
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)
        
        if (userId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        val startDateTime = "$selectedDate $selectedTime"
        // For simplicity, end_date is calculated based on duration in hours.
        val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd h:mm a", Locale.US)
        val date = simpleDateFormat.parse(startDateTime)
        val calendar = Calendar.getInstance()
        calendar.time = date!!
        calendar.add(Calendar.HOUR, selectedDuration!!)
        val endDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(calendar.time)

        ApiClient.apiService.bookEquipment(equipmentId, userId, startDateTime, endDate, totalPrice, null)
            .enqueue(object : Callback<GenericResponse> {
                override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        Toast.makeText(this@SelectTimeSlotActivity, "Booking successful!", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        val error = response.body()?.message ?: "Booking failed"
                        Toast.makeText(this@SelectTimeSlotActivity, error, Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                    Toast.makeText(this@SelectTimeSlotActivity, "An error occurred: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }
}
