package com.simats.equipmentrental

data class EquipmentResponse(
    val status: String,
    val message: String,
    val equipment_id: Int?,
    val image: String?
)
