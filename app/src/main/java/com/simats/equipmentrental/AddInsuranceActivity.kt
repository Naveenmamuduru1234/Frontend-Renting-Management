package com.simats.equipmentrental

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class AddInsuranceActivity : AppCompatActivity() {

    private lateinit var spinnerEquipment: Spinner
    private lateinit var etCompanyName: EditText
    private lateinit var etPolicyNumber: EditText
    private lateinit var spinnerInsuranceType: Spinner
    private lateinit var tvStartDate: TextView
    private lateinit var tvEndDate: TextView
    private lateinit var etAmount: EditText
    private lateinit var etDeductible: EditText
    private lateinit var etRemarks: EditText
    private lateinit var btnSubmit: MaterialButton

    private var equipmentList = mutableListOf<EquipmentData>()
    private var selectedEquipmentId: Int = -1
    private var startDate: String = ""
    private var endDate: String = ""

    private val insuranceTypes = listOf(
        "Select Type",
        "Comprehensive",
        "Third Party",
        "Fire & Theft",
        "Accidental Damage",
        "All Risk"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_insurance)

        initViews()
        setupSpinners()
        setupDatePickers()
        loadEquipment()
    }

    private fun initViews() {
        spinnerEquipment = findViewById(R.id.spinnerEquipment)
        etCompanyName = findViewById(R.id.etCompanyName)
        etPolicyNumber = findViewById(R.id.etPolicyNumber)
        spinnerInsuranceType = findViewById(R.id.spinnerInsuranceType)
        tvStartDate = findViewById(R.id.tvStartDate)
        tvEndDate = findViewById(R.id.tvEndDate)
        etAmount = findViewById(R.id.etAmount)
        etDeductible = findViewById(R.id.etDeductible)
        etRemarks = findViewById(R.id.etRemarks)
        btnSubmit = findViewById(R.id.btnSubmit)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        btnSubmit.setOnClickListener { submitInsurance() }
    }

    private fun setupSpinners() {
        // Insurance type spinner
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, insuranceTypes)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerInsuranceType.adapter = typeAdapter
    }

    private fun setupDatePickers() {
        val calendar = Calendar.getInstance()

        findViewById<View>(R.id.llStartDate).setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    startDate = format.format(calendar.time)
                    val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    tvStartDate.text = displayFormat.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        findViewById<View>(R.id.llEndDate).setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    endDate = format.format(calendar.time)
                    val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    tvEndDate.text = displayFormat.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun loadEquipment() {
        ApiClient.apiService.getAllEquipment().enqueue(object : Callback<AllEquipmentResponse> {
            override fun onResponse(
                call: Call<AllEquipmentResponse>,
                response: Response<AllEquipmentResponse>
            ) {
                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    equipmentList.clear()
                    res.data?.let { equipmentList.addAll(it) }
                    setupEquipmentSpinner()
                }
            }

            override fun onFailure(call: Call<AllEquipmentResponse>, t: Throwable) {
                Toast.makeText(
                    this@AddInsuranceActivity,
                    "Failed to load equipment",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun setupEquipmentSpinner() {
        val equipmentNames = mutableListOf("Select Equipment")
        equipmentNames.addAll(equipmentList.map { it.equipment_name })

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, equipmentNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerEquipment.adapter = adapter

        spinnerEquipment.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedEquipmentId = if (position > 0) {
                    equipmentList[position - 1].id.toIntOrNull() ?: -1
                } else {
                    -1
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedEquipmentId = -1
            }
        }
    }

    private fun submitInsurance() {
        val company = etCompanyName.text.toString().trim()
        val policyNumber = etPolicyNumber.text.toString().trim()
        val insuranceType = spinnerInsuranceType.selectedItem.toString()
        val amount = etAmount.text.toString().trim()
        val deductible = etDeductible.text.toString().trim().ifEmpty { "0" }
        val remarks = etRemarks.text.toString().trim()

        // Validation
        if (selectedEquipmentId == -1) {
            Toast.makeText(this, "Please select equipment", Toast.LENGTH_SHORT).show()
            return
        }
        if (company.isEmpty()) {
            etCompanyName.error = "Company name is required"
            return
        }
        if (policyNumber.isEmpty()) {
            etPolicyNumber.error = "Policy number is required"
            return
        }
        if (insuranceType == "Select Type") {
            Toast.makeText(this, "Please select insurance type", Toast.LENGTH_SHORT).show()
            return
        }
        if (startDate.isEmpty()) {
            Toast.makeText(this, "Please select start date", Toast.LENGTH_SHORT).show()
            return
        }
        if (endDate.isEmpty()) {
            Toast.makeText(this, "Please select end date", Toast.LENGTH_SHORT).show()
            return
        }
        if (amount.isEmpty()) {
            etAmount.error = "Amount is required"
            return
        }

        btnSubmit.isEnabled = false
        btnSubmit.text = "Adding..."

        ApiClient.apiService.addInsurance(
            equipmentId = selectedEquipmentId,
            insuranceCompany = company,
            policyNumber = policyNumber,
            insuranceType = insuranceType,
            startDate = startDate,
            endDate = endDate,
            insuranceAmount = amount,
            damageDeductible = deductible,
            remarks = remarks
        ).enqueue(object : Callback<InsuranceResponse> {
            override fun onResponse(
                call: Call<InsuranceResponse>,
                response: Response<InsuranceResponse>
            ) {
                btnSubmit.isEnabled = true
                btnSubmit.text = "Add Insurance"

                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    Toast.makeText(
                        this@AddInsuranceActivity,
                        "Insurance added successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@AddInsuranceActivity,
                        res?.message ?: "Failed to add insurance",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<InsuranceResponse>, t: Throwable) {
                btnSubmit.isEnabled = true
                btnSubmit.text = "Add Insurance"
                Toast.makeText(
                    this@AddInsuranceActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}
