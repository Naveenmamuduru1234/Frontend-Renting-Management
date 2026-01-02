package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EquipmentDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_equipment_detail)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val equipmentId = intent.getIntExtra("equipment_id", -1)
        if (equipmentId <= 0) {
            Toast.makeText(this, "Invalid Equipment ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        fetchEquipmentDetails(equipmentId)
    }

    private fun fetchEquipmentDetails(equipmentId: Int) {
        ApiClient.apiService.getEquipmentDetail(equipmentId)
            .enqueue(object : Callback<EquipmentDetailResponse> {

                override fun onResponse(
                    call: Call<EquipmentDetailResponse>,
                    response: Response<EquipmentDetailResponse>
                ) {
                    Log.d("DETAIL_API", "Raw Response: ${response.raw()}")
                    Log.d("DETAIL_API", "Response Body: ${response.body()}")

                    if (!response.isSuccessful || response.body() == null) {
                        Toast.makeText(this@EquipmentDetailActivity, "Server error or empty response", Toast.LENGTH_SHORT).show()
                        return
                    }

                    val body = response.body()!!

                    if (body.status != "success" || body.data == null) {
                        Toast.makeText(this@EquipmentDetailActivity, body.message ?: "Failed to load details", Toast.LENGTH_SHORT).show()
                        return
                    }
                    
                    bindData(body.data)
                }

                override fun onFailure(call: Call<EquipmentDetailResponse>, t: Throwable) {
                    Log.e("DETAIL_API", "Network request failed", t)
                    Toast.makeText(this@EquipmentDetailActivity, "Network error: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }

    private fun bindData(data: EquipmentDetail) {
        // Debug logging for specifications
        Log.d("DETAIL_BIND", "Power: ${data.power}, Fuel: ${data.fuel_type}, Year: ${data.year}, Insurance: ${data.insurance}")
        
        findViewById<TextView>(R.id.tvEquipmentName).text = data.equipment_name
        findViewById<TextView>(R.id.tvPrice).text = "₹${data.price_per_hour ?: "-"}"
        findViewById<TextView>(R.id.tvDescription).text = data.description ?: "Not available"

        // Bind rating and reviews
        val rating = data.avg_rating ?: 0f
        val reviews = data.total_reviews ?: 0
        findViewById<TextView>(R.id.tvRating).text = "$rating ($reviews reviews)"

        // Bind location (static for now - can be enhanced with GPS later)
        findViewById<TextView>(R.id.tvLocation).text = "2.5 km away"

        // Bind availability status
        val availabilityView = findViewById<TextView>(R.id.tvAvailability)
        val availability = data.availability ?: "Unknown"
        availabilityView.text = if (availability.equals("Available", ignoreCase = true)) "Available Now" else availability
        if (availability.equals("Available", ignoreCase = true)) {
            availabilityView.setBackgroundResource(R.drawable.bg_available_chip)
            availabilityView.setTextColor(resources.getColor(R.color.available_text_color, null))
        } else {
            availabilityView.setBackgroundResource(R.drawable.bg_availability_booked)
            availabilityView.setTextColor(resources.getColor(R.color.unavailable_text_color, null))
        }

        // Bind owner details
        val ownerName = data.owner_name ?: "Equipment Owner"
        findViewById<TextView>(R.id.tvOwnerName).text = ownerName
        
        // Generate owner initials from name
        val initials = ownerName.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .map { it.first().uppercaseChar() }
            .joinToString("")
        findViewById<TextView>(R.id.tvOwnerInitials).text = initials.ifEmpty { "EO" }
        
        // Bind owner rating
        findViewById<TextView>(R.id.tvOwnerRating).text = "${data.owner_rating ?: 4.5}"

        Glide.with(this)
            .load(data.image)
            .placeholder(R.drawable.bg_gradient)
            .error(R.drawable.ic_image_error)
            .into(findViewById(R.id.ivEquipmentImage))

        val headerIcon = findViewById<ImageView>(R.id.ivTractorIcon_header)
        if (data.type.equals("Tractor", ignoreCase = true)) {
            headerIcon.setImageResource(R.drawable.ic_tractor)
        } else {
            headerIcon.setImageResource(R.drawable.ic_settings)
        }

        val specsGrid = findViewById<GridLayout>(R.id.specs_grid)
        specsGrid.removeAllViews()
        addSpecItem(specsGrid, R.drawable.ic_power, "Power", data.power ?: "-")
        addSpecItem(specsGrid, R.drawable.ic_fuel, "Fuel Type", data.fuel_type ?: "-")
        addSpecItem(specsGrid, R.drawable.ic_calendar, "Year", data.year ?: "-")
        addSpecItem(specsGrid, R.drawable.ic_insurance, "Insurance", data.insurance ?: "-")
        
        val btnBookNow = findViewById<Button>(R.id.btnBookNow)
        btnBookNow.setOnClickListener {
            val intent = Intent(this, SelectTimeSlotActivity::class.java).apply {
                putExtra("equipment_id", data.id)
                putExtra("price_per_hour", data.price_per_hour)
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

    private fun addSpecItem(grid: GridLayout, iconRes: Int, label: String, value: String) {
        val inflater = LayoutInflater.from(this)
        val specView = inflater.inflate(R.layout.item_specification, grid, false)

        specView.findViewById<ImageView>(R.id.ivSpecIcon).setImageResource(iconRes)
        specView.findViewById<TextView>(R.id.tvSpecLabel).text = label
        specView.findViewById<TextView>(R.id.tvSpecValue).text = value

        // Set proper GridLayout params for equal column width
        val params = GridLayout.LayoutParams()
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        params.width = 0
        params.setMargins(4, 4, 4, 4)
        specView.layoutParams = params

        grid.addView(specView)
    }
}
