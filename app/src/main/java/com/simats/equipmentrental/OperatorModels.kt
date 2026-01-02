package com.simats.equipmentrental

import com.google.gson.annotations.SerializedName

data class OperatorListResponse(
    val status: String,
    val message: String,
    val count: Int?,
    val data: List<OperatorData>?
)

data class OperatorDetailResponse(
    val status: String,
    val message: String,
    val data: OperatorDetailData?
)

data class OperatorData(
    @SerializedName("operator_id") val operatorId: Int,
    @SerializedName("operator_name") val operatorName: String?,
    val experience: String?,
    val specification: String?,
    val availability: String?,
    @SerializedName("avg_rating") val avgRating: Float?,
    @SerializedName("jobs_completed") val jobsCompleted: Int?,
    @SerializedName("price_per_hour") val pricePerHour: Int?,
    @SerializedName("distance_km") val distanceKm: Float?,
    @SerializedName("is_verified") val isVerified: Boolean?
)

data class OperatorDetailData(
    @SerializedName("operator_id") val operatorId: Int,
    @SerializedName("operator_name") val operatorName: String?,
    val experience: String?,
    val specification: String?,
    val availability: String?,
    @SerializedName("avg_rating") val avgRating: Float?,
    @SerializedName("jobs_completed") val jobsCompleted: Int?,
    @SerializedName("price_per_hour") val pricePerHour: Int?,
    @SerializedName("distance_km") val distanceKm: Float?,
    @SerializedName("is_verified") val isVerified: Boolean?,
    val reviews: List<OperatorReview>?
)

data class OperatorReview(
    val rating: Int?,
    val comment: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("reviewer_name") val reviewerName: String?
)
