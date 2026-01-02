package com.simats.equipmentrental

data class InsuranceData(
    val id: Int,
    val equipment_id: Int,
    val equipment_name: String?,
    val insurance_company: String,
    val policy_number: String,
    val insurance_type: String,
    val start_date: String,
    val end_date: String,
    val insurance_amount: String,
    val damage_deductible: String?,
    val remarks: String?
)

data class InsuranceListResponse(
    val status: String,
    val message: String?,
    val data: List<InsuranceData>?
)

data class InsuranceResponse(
    val status: String,
    val message: String?
)
