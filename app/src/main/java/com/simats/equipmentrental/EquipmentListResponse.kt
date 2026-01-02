package com.simats.equipmentrental



data class EquipmentListResponse(
    val status: String,
    val message: String,
    val data: List<Equipment>
)
