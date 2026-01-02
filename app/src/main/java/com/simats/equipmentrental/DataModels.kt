package com.simats.equipmentrental

// Rating models
data class RatingData(
    val id: Int,
    val user_id: Int,
    val user_name: String?,
    val equipment_id: Int,
    val operator_id: Int,
    val rating: Int,
    val comment: String?,
    val created_at: String?
)

data class RatingListResponse(
    val status: String,
    val message: String?,
    val data: List<RatingData>?,
    val average_rating: Double?
)

// Wallet models
data class WalletData(
    val balance: Double,
    val currency: String
)

data class WalletResponse(
    val status: String,
    val message: String?,
    val data: WalletData?
)

data class TransactionData(
    val id: Int,
    val user_id: Int,
    val type: String,
    val amount: Double,
    val description: String?,
    val reference_id: String?,
    val created_at: String?
)

data class TransactionListResponse(
    val status: String,
    val message: String?,
    val data: List<TransactionData>?
)

// Analytics models
data class AnalyticsData(
    val total_revenue: Double,
    val total_bookings: Int,
    val total_equipment: Int,
    val average_rating: Double,
    val monthly_revenue: List<MonthlyRevenue>?,
    val top_equipment: List<TopEquipment>?
)

data class MonthlyRevenue(
    val month: String,
    val revenue: Double
)

data class TopEquipment(
    val equipment_id: Int,
    val equipment_name: String,
    val total_bookings: Int,
    val revenue: Double
)

data class AnalyticsResponse(
    val status: String,
    val message: String?,
    val data: AnalyticsData?
)

// Notification models
data class NotificationData(
    val id: Int,
    val title: String,
    val message: String,
    val type: String,
    val is_read: Boolean,
    val time_ago: String,
    val created_at: String?,
    val reference_id: Int?,
    val reference_type: String?
)

data class NotificationListResponse(
    val status: String,
    val message: String?,
    val unread_count: Int,
    val data: List<NotificationData>?
)

