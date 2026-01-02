package com.simats.equipmentrental

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddOperatorActivity : AppCompatActivity() {

    private lateinit var etOperatorName: EditText
    private lateinit var etExperience: EditText
    private lateinit var etSpecification: EditText
    private lateinit var etAvailability: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_operator)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        etOperatorName = findViewById(R.id.etOperatorName)
        etExperience = findViewById(R.id.etExperience)
        etSpecification = findViewById(R.id.etSpecification)
        etAvailability = findViewById(R.id.etAvailability)

        findViewById<Button>(R.id.btnSaveOperator).setOnClickListener {
            saveOperator()
        }
    }

    private fun saveOperator() {
        val name = etOperatorName.text.toString().trim()
        val experience = etExperience.text.toString().trim()
        val specification = etSpecification.text.toString().trim()
        // Default to "Available" if empty
        val availability = etAvailability.text.toString().trim().ifEmpty { "Available" }

        if (name.isEmpty()) {
            Toast.makeText(this, "Operator Name is required", Toast.LENGTH_SHORT).show()
            return
        }

        ApiClient.apiService.addOperator(name, experience, specification, availability)
            .enqueue(object : Callback<GenericResponse> {
                override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        Toast.makeText(this@AddOperatorActivity, "Operator added successfully", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        val errorMessage = response.body()?.message ?: "Failed to add operator"
                        Toast.makeText(this@AddOperatorActivity, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                    Toast.makeText(this@AddOperatorActivity, "An error occurred: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }
}
