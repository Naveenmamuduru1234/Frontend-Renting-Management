package com.simats.equipmentrental

data class EquipmentDetailResponse(
    val status: String,          // ✅ REQUIRED
    val data: EquipmentDetail?,  // equipment object
    val message: String?         // error message (optional)
)
