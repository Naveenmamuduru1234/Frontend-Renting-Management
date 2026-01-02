package com.simats.equipmentrental

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BookingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        val equipmentId = intent.getIntExtra("equipment_id", 0)
        val userId = intent.getIntExtra("user_id", 0)

        val etStartDate = findViewById<EditText>(R.id.etStartDate)
        val etEndDate = findViewById<EditText>(R.id.etEndDate)
        val etTotalPrice = findViewById<EditText>(R.id.etTotalPrice)
        val etOperatorId = findViewById<EditText>(R.id.etOperatorId)
        val btnBook = findViewById<Button>(R.id.btnBook)

        btnBook.setOnClickListener {

            if (equipmentId == 0 || userId == 0) {
                Toast.makeText(this, "Invalid booking data", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val startDate = etStartDate.text.toString()
            val endDate = etEndDate.text.toString()
            val totalPrice = etTotalPrice.text.toString()

            if (startDate.isEmpty() || endDate.isEmpty() || totalPrice.isEmpty()) {
                Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val operatorId =
                if (etOperatorId.text.toString().isEmpty()) null
                else etOperatorId.text.toString().toInt()

            ApiClient.apiService.bookEquipment(
                equipmentId,
                userId,
                startDate,
                endDate,
                totalPrice.toDouble(),
                operatorId
            ).enqueue(object : Callback<GenericResponse> { // CORRECTED: Changed to GenericResponse

                override fun onResponse(
                    call: Call<GenericResponse>,
                    response: Response<GenericResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        Toast.makeText(
                            this@BookingActivity,
                            "Booking Successful!",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@BookingActivity,
                            response.body()?.message ?: "Booking failed",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                    Toast.makeText(
                        this@BookingActivity,
                        t.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
        }
    }
}
