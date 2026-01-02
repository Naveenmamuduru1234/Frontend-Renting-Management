package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TractorListActivity : AppCompatActivity() {

    private lateinit var adapter: TractorAdapter
    private lateinit var rvTractors: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tractor_list) 

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        rvTractors = findViewById(R.id.rvTractors)
        rvTractors.layoutManager = LinearLayoutManager(this)

        adapter = TractorAdapter(emptyList()) { tractor ->
            val intent = Intent(this, EquipmentDetailActivity::class.java)
            intent.putExtra("equipment_id", tractor.id)
            startActivity(intent)
        }

        rvTractors.adapter = adapter

        loadTractors()
    }

    private fun loadTractors() {
        ApiClient.apiService.getTractors()
            .enqueue(object : Callback<TractorResponse> { 

                override fun onResponse(
                    call: Call<TractorResponse>,
                    response: Response<TractorResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        response.body()?.data?.let {
                            adapter.updateList(it)
                        } ?: Toast.makeText(this@TractorListActivity, "No tractors found", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(
                            this@TractorListActivity,
                            response.body()?.message ?: "Failed to load tractors",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<TractorResponse>, t: Throwable) {
                    Toast.makeText(
                        this@TractorListActivity,
                        "Failed: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}
