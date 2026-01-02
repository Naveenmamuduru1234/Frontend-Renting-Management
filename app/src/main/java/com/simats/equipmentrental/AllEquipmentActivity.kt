package com.simats.equipmentrental

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AllEquipmentActivity : AppCompatActivity() {

    private lateinit var adapter: AllEquipmentAdapter
    private var searchQuery: String? = null
    private var categoryName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_equipment)

        // Get search query or category from intent
        searchQuery = intent.getStringExtra("search_query")
        categoryName = intent.getStringExtra("category_name")

        // Toolbar setup
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        // Set title based on filter
        when {
            !searchQuery.isNullOrEmpty() -> supportActionBar?.title = "Search: $searchQuery"
            !categoryName.isNullOrEmpty() -> supportActionBar?.title = categoryName
            else -> supportActionBar?.title = "All Equipment"
        }
        
        toolbar.setNavigationOnClickListener { finish() }

        // RecyclerView setup
        val rvAllEquipment = findViewById<RecyclerView>(R.id.rvAllEquipment)
        rvAllEquipment.layoutManager = LinearLayoutManager(this)
        adapter = AllEquipmentAdapter(emptyList())
        rvAllEquipment.adapter = adapter

        // Fetch equipment based on filter
        when {
            !searchQuery.isNullOrEmpty() -> searchEquipment(searchQuery!!)
            !categoryName.isNullOrEmpty() -> fetchEquipmentByCategory(categoryName!!)
            else -> fetchAllEquipment()
        }
    }

    private fun fetchAllEquipment() {
        ApiClient.apiService.getAllEquipment()
            .enqueue(object : Callback<AllEquipmentResponse> {

                override fun onResponse(
                    call: Call<AllEquipmentResponse>,
                    response: Response<AllEquipmentResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        adapter.updateList(response.body()!!.data)
                    } else {
                        Toast.makeText(
                            this@AllEquipmentActivity,
                            response.body()?.message ?: "Failed to fetch equipment",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<AllEquipmentResponse>, t: Throwable) {
                    Toast.makeText(
                        this@AllEquipmentActivity,
                        "Error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun searchEquipment(query: String) {
        ApiClient.apiService.searchEquipment(query)
            .enqueue(object : Callback<AllEquipmentResponse> {

                override fun onResponse(
                    call: Call<AllEquipmentResponse>,
                    response: Response<AllEquipmentResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val results = response.body()!!.data
                        adapter.updateList(results)
                        if (results.isEmpty()) {
                            Toast.makeText(
                                this@AllEquipmentActivity,
                                "No equipment found for '$query'",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@AllEquipmentActivity,
                            response.body()?.message ?: "Search failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<AllEquipmentResponse>, t: Throwable) {
                    Toast.makeText(
                        this@AllEquipmentActivity,
                        "Search error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun fetchEquipmentByCategory(category: String) {
        // First fetch all equipment, then filter locally by category/type
        ApiClient.apiService.getAllEquipment()
            .enqueue(object : Callback<AllEquipmentResponse> {

                override fun onResponse(
                    call: Call<AllEquipmentResponse>,
                    response: Response<AllEquipmentResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val allEquipment = response.body()!!.data
                        // Filter by type (category)
                        val filteredEquipment = allEquipment.filter { 
                            it.type.equals(category, ignoreCase = true) ||
                            it.type.equals(category.dropLast(1), ignoreCase = true) || // Handle "Tractors" -> "Tractor"
                            it.equipment_name.contains(category, ignoreCase = true)
                        }
                        adapter.updateList(filteredEquipment)
                        
                        if (filteredEquipment.isEmpty()) {
                            Toast.makeText(
                                this@AllEquipmentActivity,
                                "No $category found",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@AllEquipmentActivity,
                            response.body()?.message ?: "Failed to fetch equipment",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<AllEquipmentResponse>, t: Throwable) {
                    Toast.makeText(
                        this@AllEquipmentActivity,
                        "Error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}

