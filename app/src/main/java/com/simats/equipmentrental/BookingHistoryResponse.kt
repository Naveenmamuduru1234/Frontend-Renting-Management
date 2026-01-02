package com.simats.equipmentrental

data class BookingHistoryResponse(
    val status: String,
    val message: String,
    val data: List<BookingHistoryItem>?
)

data class BookingHistoryItem(
    val booking_id: Int,
    val equipment_name: String?,
    val type: String?,
    val start_date: String?,
    val end_date: String?,
    val total_price: String?,
    val booking_status: String?,
    val created_at: String?,
    val image: String?
)
