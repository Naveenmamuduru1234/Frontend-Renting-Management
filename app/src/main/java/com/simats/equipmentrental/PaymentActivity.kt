package com.simats.equipmentrental

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import org.json.JSONObject

class PaymentActivity : AppCompatActivity(), PaymentResultListener {

    private lateinit var tvEquipmentName: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvRentalCost: TextView
    private lateinit var tvOperatorCharges: TextView
    private lateinit var tvGst: TextView
    private lateinit var tvTotalAmount: TextView
    private lateinit var btnPay: MaterialButton

    private var equipmentName = ""
    private var totalAmount = 0.0
    private var bookingId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        // Initialize Razorpay
        Checkout.preload(applicationContext)

        // Get data from intent
        equipmentName = intent.getStringExtra("equipment_name") ?: "Equipment"
        totalAmount = intent.getDoubleExtra("total_amount", 0.0)
        bookingId = intent.getIntExtra("booking_id", -1)
        val duration = intent.getStringExtra("duration") ?: "8 hours"
        val rentalCost = intent.getDoubleExtra("rental_cost", 0.0)
        val operatorCharges = intent.getDoubleExtra("operator_charges", 0.0)

        initViews()
        displayOrderSummary(duration, rentalCost, operatorCharges)
        setupClickListeners()
    }

    private fun initViews() {
        tvEquipmentName = findViewById(R.id.tvEquipmentName)
        tvDuration = findViewById(R.id.tvDuration)
        tvRentalCost = findViewById(R.id.tvRentalCost)
        tvOperatorCharges = findViewById(R.id.tvOperatorCharges)
        tvGst = findViewById(R.id.tvGst)
        tvTotalAmount = findViewById(R.id.tvTotalAmount)
        btnPay = findViewById(R.id.btnPay)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }
    }

    private fun displayOrderSummary(duration: String, rentalCost: Double, operatorCharges: Double) {
        val subtotal = rentalCost + operatorCharges
        val gst = subtotal * 0.18
        val total = subtotal + gst

        tvEquipmentName.text = equipmentName
        tvDuration.text = duration
        tvRentalCost.text = "₹${String.format("%,.0f", rentalCost)}"
        tvOperatorCharges.text = "₹${String.format("%,.0f", operatorCharges)}"
        tvGst.text = "₹${String.format("%,.0f", gst)}"
        tvTotalAmount.text = "₹${String.format("%,.0f", total)}"

        // Update total amount for payment
        totalAmount = total
    }

    private fun setupClickListeners() {
        btnPay.setOnClickListener {
            startPayment()
        }
    }

    private fun startPayment() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userEmail = sharedPref.getString("user_email", "") ?: ""
        val userName = sharedPref.getString("user_name", "") ?: ""

        try {
            val checkout = Checkout()
            
            // Replace with your Razorpay API Key
            // For testing, use: rzp_test_xxxxxxxxxxxxx
            checkout.setKeyID("rzp_test_1234567890")

            val options = JSONObject()
            options.put("name", "Agro Rent")
            options.put("description", "Payment for $equipmentName")
            options.put("currency", "INR")
            // Amount in paise (multiply by 100)
            options.put("amount", (totalAmount * 100).toInt())
            
            val prefill = JSONObject()
            prefill.put("email", userEmail)
            prefill.put("contact", "")
            options.put("prefill", prefill)

            val theme = JSONObject()
            theme.put("color", "#16A34A")
            options.put("theme", theme)

            checkout.open(this, options)

        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?) {
        // Verify payment on server
        verifyPaymentOnServer(razorpayPaymentId ?: "")
    }

    private fun verifyPaymentOnServer(paymentId: String) {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        ApiClient.apiService.verifyPayment(
            paymentId = paymentId,
            orderId = "",  // Order ID if using Razorpay Orders API
            signature = "", // Signature if using server-side verification
            bookingId = bookingId,
            userId = userId,
            amount = totalAmount
        ).enqueue(object : retrofit2.Callback<GenericResponse> {
            override fun onResponse(
                call: retrofit2.Call<GenericResponse>,
                response: retrofit2.Response<GenericResponse>
            ) {
                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    Toast.makeText(
                        this@PaymentActivity,
                        "Payment Successful!",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        this@PaymentActivity,
                        "Payment recorded. Verification pending.",
                        Toast.LENGTH_LONG
                    ).show()
                }
                
                // Navigate back with success result
                setResult(RESULT_OK)
                finish()
            }

            override fun onFailure(call: retrofit2.Call<GenericResponse>, t: Throwable) {
                // Payment was successful on Razorpay, but server verification failed
                Toast.makeText(
                    this@PaymentActivity,
                    "Payment successful! Server sync pending.",
                    Toast.LENGTH_LONG
                ).show()
                setResult(RESULT_OK)
                finish()
            }
        })
    }

    override fun onPaymentError(code: Int, response: String?) {
        val message = when (code) {
            Checkout.NETWORK_ERROR -> "Network error. Please check your connection."
            Checkout.INVALID_OPTIONS -> "Invalid payment options."
            Checkout.PAYMENT_CANCELED -> "Payment cancelled."
            else -> response ?: "Payment failed. Please try again."
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
