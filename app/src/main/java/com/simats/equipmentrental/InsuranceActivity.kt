package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class InsuranceActivity : AppCompatActivity() {

    private lateinit var rvInsurance: RecyclerView
    private lateinit var llEmptyState: View
    private lateinit var tvTotalPolicies: TextView
    private lateinit var tvActivePolicies: TextView
    private var insuranceList = mutableListOf<InsuranceData>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_insurance)

        initViews()
        setupRecyclerView()
        loadInsurance()
    }

    private fun initViews() {
        rvInsurance = findViewById(R.id.rvInsurance)
        llEmptyState = findViewById(R.id.llEmptyState)
        tvTotalPolicies = findViewById(R.id.tvTotalPolicies)
        tvActivePolicies = findViewById(R.id.tvActivePolicies)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        findViewById<ExtendedFloatingActionButton>(R.id.fabAddInsurance).setOnClickListener {
            startActivity(Intent(this, AddInsuranceActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        rvInsurance.layoutManager = LinearLayoutManager(this)
        rvInsurance.adapter = InsuranceAdapter(insuranceList) { insurance ->
            showDeleteConfirmation(insurance)
        }
    }

    private fun loadInsurance() {
        ApiClient.apiService.getInsurance().enqueue(object : Callback<InsuranceListResponse> {
            override fun onResponse(
                call: Call<InsuranceListResponse>,
                response: Response<InsuranceListResponse>
            ) {
                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    insuranceList.clear()
                    res.data?.let { insuranceList.addAll(it) }
                    updateUI()
                } else {
                    Toast.makeText(
                        this@InsuranceActivity,
                        res?.message ?: "Failed to load insurance",
                        Toast.LENGTH_SHORT
                    ).show()
                    updateUI()
                }
            }

            override fun onFailure(call: Call<InsuranceListResponse>, t: Throwable) {
                Toast.makeText(
                    this@InsuranceActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
                updateUI()
            }
        })
    }

    private fun updateUI() {
        if (insuranceList.isEmpty()) {
            rvInsurance.visibility = View.GONE
            llEmptyState.visibility = View.VISIBLE
        } else {
            rvInsurance.visibility = View.VISIBLE
            llEmptyState.visibility = View.GONE
            rvInsurance.adapter?.notifyDataSetChanged()
        }

        tvTotalPolicies.text = insuranceList.size.toString()
        
        // Count active policies (end_date > today)
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val activePolicies = insuranceList.count { it.end_date >= today }
        tvActivePolicies.text = activePolicies.toString()
    }

    private fun showDeleteConfirmation(insurance: InsuranceData) {
        AlertDialog.Builder(this)
            .setTitle("Delete Insurance")
            .setMessage("Are you sure you want to delete this insurance policy for ${insurance.insurance_company}?")
            .setPositiveButton("Delete") { _, _ ->
                deleteInsurance(insurance.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteInsurance(insuranceId: Int) {
        ApiClient.apiService.deleteInsurance(insuranceId).enqueue(object : Callback<InsuranceResponse> {
            override fun onResponse(
                call: Call<InsuranceResponse>,
                response: Response<InsuranceResponse>
            ) {
                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    Toast.makeText(
                        this@InsuranceActivity,
                        "Insurance deleted successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadInsurance()
                } else {
                    Toast.makeText(
                        this@InsuranceActivity,
                        res?.message ?: "Failed to delete",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<InsuranceResponse>, t: Throwable) {
                Toast.makeText(
                    this@InsuranceActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        loadInsurance()
    }
}

class InsuranceAdapter(
    private val items: List<InsuranceData>,
    private val onDeleteClick: (InsuranceData) -> Unit
) : RecyclerView.Adapter<InsuranceAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvInsuranceType: TextView = view.findViewById(R.id.tvInsuranceType)
        val tvCompanyName: TextView = view.findViewById(R.id.tvCompanyName)
        val tvPolicyNumber: TextView = view.findViewById(R.id.tvPolicyNumber)
        val tvEquipmentName: TextView = view.findViewById(R.id.tvEquipmentName)
        val tvStartDate: TextView = view.findViewById(R.id.tvStartDate)
        val tvEndDate: TextView = view.findViewById(R.id.tvEndDate)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val ivDelete: ImageView = view.findViewById(R.id.ivDelete)
        val viewStatusDot: View = view.findViewById(R.id.viewStatusDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_insurance, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvInsuranceType.text = item.insurance_type
        holder.tvCompanyName.text = item.insurance_company
        holder.tvPolicyNumber.text = item.policy_number
        holder.tvEquipmentName.text = item.equipment_name ?: "Equipment #${item.equipment_id}"

        // Format dates
        holder.tvStartDate.text = formatDate(item.start_date)
        holder.tvEndDate.text = formatDate(item.end_date)

        // Format amount
        try {
            val amount = item.insurance_amount.toDouble()
            holder.tvAmount.text = "₹${String.format("%,.0f", amount)}"
        } catch (e: Exception) {
            holder.tvAmount.text = "₹${item.insurance_amount}"
        }

        // Check if active
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val isActive = item.end_date >= today
        
        if (isActive) {
            holder.tvInsuranceType.setTextColor(holder.itemView.context.getColor(android.R.color.holo_green_dark))
            holder.viewStatusDot.setBackgroundResource(R.drawable.bg_circle_green)
        } else {
            holder.tvInsuranceType.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
            holder.viewStatusDot.setBackgroundResource(R.drawable.bg_circle_red)
        }

        holder.ivDelete.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount() = items.size

    private fun formatDate(dateStr: String): String {
        return try {
            val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val outputFormat = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
            val date = inputFormat.parse(dateStr)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateStr
        }
    }
}
