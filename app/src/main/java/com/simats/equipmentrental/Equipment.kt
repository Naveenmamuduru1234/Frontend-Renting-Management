package com.simats.equipmentrental

data class Equipment(
    val id: Int,
    val name: String?,
    val type: String?,
    val price_per_hour: String?,
    val availability: String?,
    val bookings: String?,
    val image_url: String?
)
