package com.simats.equipmentrental

data class BookingResponse(
    val status: String,
    val message: String,
    val booking_id: Int?
)
