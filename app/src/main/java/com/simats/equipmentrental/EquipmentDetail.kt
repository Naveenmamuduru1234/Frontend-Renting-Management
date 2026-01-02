package com.simats.equipmentrental

import com.google.gson.annotations.SerializedName

// Data class that matches the JSON response from get_equipment_detail.php
data class EquipmentDetail(
    @SerializedName("id") val id: Int?,
    @SerializedName("equipment_name") val equipment_name: String?,
    @SerializedName("specification") val specification: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("price_per_hour") val price_per_hour: String?,
    @SerializedName("availability") val availability: String?,
    @SerializedName("year") val year: String?,  // Changed from Int? to String?
    @SerializedName("model") val model: String?,
    @SerializedName("fuel_type") val fuel_type: String?,
    @SerializedName("power") val power: String?,
    @SerializedName("insurance") val insurance: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("image") val image: String?,
    @SerializedName("avg_rating") val avg_rating: Float?,
    @SerializedName("total_reviews") val total_reviews: Int?,
    @SerializedName("owner_name") val owner_name: String?,
    @SerializedName("owner_rating") val owner_rating: Float?
)


