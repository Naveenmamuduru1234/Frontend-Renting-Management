package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AvailableOperatorsActivity : AppCompatActivity() {

    private lateinit var rvOperators: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var operatorAdapter: OperatorAdapter
    private var operators = mutableListOf<OperatorData>()

    // Booking data passed from previous screen
    private var equipmentId: Int = -1
    private var equipmentName: String = ""
    private var pricePerHour: Double = 0.0
    private var selectedDate: String = ""
    private var selectedTime: String = ""
    private var selectedDuration: Int = 0
    private var totalEquipmentPrice: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_available_operators)

        // Get booking data
        equipmentId = intent.getIntExtra("equipment_id", -1)
        equipmentName = intent.getStringExtra("equipment_name") ?: ""
        pricePerHour = intent.getDoubleExtra("price_per_hour", 0.0)
        selectedDate = intent.getStringExtra("selected_date") ?: ""
        selectedTime = intent.getStringExtra("selected_time") ?: ""
        selectedDuration = intent.getIntExtra("selected_duration", 0)
        totalEquipmentPrice = intent.getDoubleExtra("total_equipment_price", 0.0)

        setupViews()
        setupRecyclerView()
        setupFilterChips()
        fetchOperators()
    }

    private fun setupViews() {
        rvOperators = findViewById(R.id.rvOperators)
        progressBar = findViewById(R.id.progressBar)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        operatorAdapter = OperatorAdapter(operators) { operator ->
            navigateToOperatorDetail(operator)
        }
        rvOperators.layoutManager = LinearLayoutManager(this)
        rvOperators.adapter = operatorAdapter
    }

    private fun setupFilterChips() {
        val chipRecommended = findViewById<Chip>(R.id.chipRecommended)
        val chipHighestRated = findViewById<Chip>(R.id.chipHighestRated)
        val chipNearest = findViewById<Chip>(R.id.chipNearest)

        chipRecommended.setOnClickListener {
            operatorAdapter.sortByRecommended()
        }

        chipHighestRated.setOnClickListener {
            operatorAdapter.sortByRating()
        }

        chipNearest.setOnClickListener {
            operatorAdapter.sortByDistance()
        }
    }

    private fun fetchOperators() {
        progressBar.visibility = View.VISIBLE

        ApiClient.apiService.getAvailableOperators().enqueue(object : Callback<OperatorListResponse> {
            override fun onResponse(call: Call<OperatorListResponse>, response: Response<OperatorListResponse>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body()?.status == "success") {
                    val operatorList = response.body()?.data ?: emptyList()
                    operators.clear()
                    operators.addAll(operatorList)
                    operatorAdapter.updateList(operators)
                    
                    findViewById<TextView>(R.id.tvOperatorCount).text = 
                        "${operators.size} operators for your slot"
                } else {
                    val errorMsg = response.body()?.message ?: "Failed to load operators"
                    android.util.Log.e("OperatorsAPI", "Error: $errorMsg, Code: ${response.code()}")
                    Toast.makeText(this@AvailableOperatorsActivity, 
                        errorMsg, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<OperatorListResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                android.util.Log.e("OperatorsAPI", "Network Error: ${t.message}", t)
                Toast.makeText(this@AvailableOperatorsActivity, 
                    "Network Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun navigateToOperatorDetail(operator: OperatorData) {
        val intent = Intent(this, OperatorDetailActivity::class.java).apply {
            putExtra("operator_id", operator.operatorId)
            putExtra("operator_name", operator.operatorName)
            putExtra("operator_rating", operator.avgRating)
            putExtra("operator_experience", operator.experience)
            putExtra("operator_jobs", operator.jobsCompleted)
            putExtra("operator_price", operator.pricePerHour ?: 300)
            putExtra("operator_distance", operator.distanceKm)
            putExtra("operator_specification", operator.specification)
            
            // Pass booking data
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
}
