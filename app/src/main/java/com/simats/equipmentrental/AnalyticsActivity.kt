package com.simats.equipmentrental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AnalyticsActivity : AppCompatActivity() {

    private lateinit var tvTotalRevenue: TextView
    private lateinit var tvTotalBookings: TextView
    private lateinit var tvTotalEquipment: TextView
    private lateinit var tvAverageRating: TextView
    private lateinit var rvTopEquipment: RecyclerView
    private lateinit var tvNoEquipment: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analytics)

        initViews()
        loadAnalytics()
    }

    private fun initViews() {
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue)
        tvTotalBookings = findViewById(R.id.tvTotalBookings)
        tvTotalEquipment = findViewById(R.id.tvTotalEquipment)
        tvAverageRating = findViewById(R.id.tvAverageRating)
        rvTopEquipment = findViewById(R.id.rvTopEquipment)
        tvNoEquipment = findViewById(R.id.tvNoEquipment)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        rvTopEquipment.layoutManager = LinearLayoutManager(this)
    }

    private fun loadAnalytics() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        ApiClient.apiService.getAnalytics(userId).enqueue(object : Callback<AnalyticsResponse> {
            override fun onResponse(
                call: Call<AnalyticsResponse>,
                response: Response<AnalyticsResponse>
            ) {
                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    res.data?.let { data ->
                        tvTotalRevenue.text = "₹${formatCurrency(data.total_revenue)}"
                        tvTotalBookings.text = data.total_bookings.toString()
                        tvTotalEquipment.text = data.total_equipment.toString()
                        tvAverageRating.text = data.average_rating.toString()

                        data.top_equipment?.let { topEquipment ->
                            if (topEquipment.isNotEmpty()) {
                                rvTopEquipment.visibility = View.VISIBLE
                                tvNoEquipment.visibility = View.GONE
                                rvTopEquipment.adapter = TopEquipmentAdapter(topEquipment)
                            } else {
                                rvTopEquipment.visibility = View.GONE
                                tvNoEquipment.visibility = View.VISIBLE
                            }
                        }
                    }
                } else {
                    Toast.makeText(
                        this@AnalyticsActivity,
                        res?.message ?: "Failed to load analytics",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<AnalyticsResponse>, t: Throwable) {
                Toast.makeText(
                    this@AnalyticsActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun formatCurrency(amount: Double): String {
        return when {
            amount >= 100000 -> String.format("%.1fL", amount / 100000)
            amount >= 1000 -> String.format("%.1fK", amount / 1000)
            else -> String.format("%.0f", amount)
        }
    }
}

class TopEquipmentAdapter(private val items: List<TopEquipment>) :
    RecyclerView.Adapter<TopEquipmentAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvRank: TextView = view.findViewById(R.id.tvRank)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvBookings: TextView = view.findViewById(R.id.tvBookings)
        val tvRevenue: TextView = view.findViewById(R.id.tvRevenue)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_top_equipment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvRank.text = "#${position + 1}"
        holder.tvName.text = item.equipment_name
        holder.tvBookings.text = "${item.total_bookings} bookings"
        holder.tvRevenue.text = "₹${String.format("%,.0f", item.revenue)}"
    }

    override fun getItemCount() = items.size
}
