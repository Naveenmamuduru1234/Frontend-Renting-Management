package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyEquipmentActivity : AppCompatActivity() {

    private lateinit var adapter: MyEquipmentAdapter
    private val list = mutableListOf<Equipment>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_equipment)

        val rv = findViewById<RecyclerView>(R.id.rvEquipment)
        val btnAdd = findViewById<Button>(R.id.btnAddEquipment)

        rv.layoutManager = LinearLayoutManager(this)

        adapter = MyEquipmentAdapter(list) { id ->
            deleteEquipment(id)
        }
        rv.adapter = adapter

        btnAdd.setOnClickListener {
            startActivity(Intent(this, AddEquipmentActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadEquipment()
    }

    private fun loadEquipment() {
        ApiClient.apiService.getMyEquipment()
            .enqueue(object : Callback<EquipmentListResponse> {
                override fun onResponse(
                    call: Call<EquipmentListResponse>,
                    response: Response<EquipmentListResponse>
                ) {
                    if (response.isSuccessful) {
                        list.clear()
                        response.body()?.data?.let { list.addAll(it) }
                        adapter.notifyDataSetChanged()
                    }
                }

                override fun onFailure(call: Call<EquipmentListResponse>, t: Throwable) {
                    Toast.makeText(this@MyEquipmentActivity, "Failed to load equipment", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun deleteEquipment(id: Int) {
        ApiClient.apiService.deleteEquipment(id)
            .enqueue(object : Callback<GenericResponse> {
                override fun onResponse(
                    call: Call<GenericResponse>,
                    response: Response<GenericResponse>
                ) {
                    Toast.makeText(this@MyEquipmentActivity, "Deleted", Toast.LENGTH_SHORT).show()
                    loadEquipment() // Refresh the list after deletion
                }

                override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                     Toast.makeText(this@MyEquipmentActivity, "Failed to delete equipment", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
