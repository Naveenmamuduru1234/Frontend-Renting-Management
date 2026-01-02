package com.simats.equipmentrental

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RatingActivity : AppCompatActivity() {

    private lateinit var stars: List<ImageView>
    private lateinit var tvRatingText: TextView
    private lateinit var tvEquipmentName: TextView
    private lateinit var etComment: EditText
    private lateinit var btnSubmit: MaterialButton

    private var currentRating = 0
    private var equipmentId = -1
    private var operatorId = -1
    private var equipmentName = ""

    private val ratingTexts = listOf(
        "Tap to rate",
        "Poor",
        "Fair",
        "Good",
        "Very Good",
        "Excellent"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rating)

        equipmentId = intent.getIntExtra("equipment_id", -1)
        operatorId = intent.getIntExtra("operator_id", -1)
        equipmentName = intent.getStringExtra("equipment_name") ?: "Equipment"

        initViews()
        setupStarRating()
        setupClickListeners()
    }

    private fun initViews() {
        stars = listOf(
            findViewById(R.id.star1),
            findViewById(R.id.star2),
            findViewById(R.id.star3),
            findViewById(R.id.star4),
            findViewById(R.id.star5)
        )
        tvRatingText = findViewById(R.id.tvRatingText)
        tvEquipmentName = findViewById(R.id.tvEquipmentName)
        etComment = findViewById(R.id.etComment)
        btnSubmit = findViewById(R.id.btnSubmit)

        tvEquipmentName.text = equipmentName
    }

    private fun setupStarRating() {
        stars.forEachIndexed { index, star ->
            star.setOnClickListener {
                currentRating = index + 1
                updateStars()
            }
        }
    }

    private fun updateStars() {
        stars.forEachIndexed { index, star ->
            if (index < currentRating) {
                star.setImageResource(R.drawable.ic_star_filled)
            } else {
                star.setImageResource(R.drawable.ic_star_outline)
            }
        }
        tvRatingText.text = ratingTexts[currentRating]
    }

    private fun setupClickListeners() {
        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        btnSubmit.setOnClickListener { submitRating() }
    }

    private fun submitRating() {
        if (currentRating == 0) {
            Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show()
            return
        }

        val comment = etComment.text.toString().trim()
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        btnSubmit.isEnabled = false
        btnSubmit.text = "Submitting..."

        ApiClient.apiService.submitRating(
            userId = userId,
            equipmentId = equipmentId,
            operatorId = operatorId,
            rating = currentRating,
            comment = comment
        ).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(
                call: Call<GenericResponse>,
                response: Response<GenericResponse>
            ) {
                btnSubmit.isEnabled = true
                btnSubmit.text = "Submit Rating"

                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    Toast.makeText(
                        this@RatingActivity,
                        "Thank you for your rating!",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@RatingActivity,
                        res?.message ?: "Failed to submit rating",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                btnSubmit.isEnabled = true
                btnSubmit.text = "Submit Rating"
                Toast.makeText(
                    this@RatingActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}
