package com.simats.equipmentrental

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BookingHistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyState: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_history)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        // Initialize views
        recyclerView = findViewById(R.id.rvBookingHistory)
        progressBar = findViewById(R.id.progressBar)
        emptyState = findViewById(R.id.emptyState)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // Get user ID from SharedPreferences
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        fetchBookingHistory(userId)
    }

    private fun fetchBookingHistory(userId: Int) {
        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        emptyState.visibility = View.GONE

        ApiClient.apiService.getUserBookings(userId)
            .enqueue(object : Callback<BookingHistoryResponse> {
                override fun onResponse(
                    call: Call<BookingHistoryResponse>,
                    response: Response<BookingHistoryResponse>
                ) {
                    progressBar.visibility = View.GONE

                    if (!response.isSuccessful || response.body() == null) {
                        showEmptyState()
                        Toast.makeText(this@BookingHistoryActivity, "Failed to load bookings", Toast.LENGTH_SHORT).show()
                        return
                    }

                    val bookingResponse = response.body()!!

                    if (bookingResponse.status == "success" && !bookingResponse.data.isNullOrEmpty()) {
                        recyclerView.visibility = View.VISIBLE
                        recyclerView.adapter = BookingHistoryAdapter(bookingResponse.data)
                    } else {
                        showEmptyState()
                    }
                }

                override fun onFailure(call: Call<BookingHistoryResponse>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    showEmptyState()
                    Log.e("BookingHistory", "Network error", t)
                    Toast.makeText(this@BookingHistoryActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun showEmptyState() {
        recyclerView.visibility = View.GONE
        emptyState.visibility = View.VISIBLE
    }
}
