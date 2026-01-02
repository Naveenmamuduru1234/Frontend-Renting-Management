package com.simats.equipmentrental

import com.google.gson.annotations.SerializedName

// Defines the structure for a single equipment item from the server
data class EquipmentData(
    val id: String = "",
    @SerializedName(value = "equipment_name", alternate = ["name"])
    val equipment_name: String = "",
    val price_per_hour: String = "0",
    val availability: String = "Unknown",
    val image_url: String = "",
    val specification: String? = null,
    val type: String? = null,
    val year: String? = null,
    val model: String? = null,
    val fuel_type: String? = null,
    val power: String? = null,
    val insurance: String? = null,
    val description: String? = null,
    val image: String? = null  // Some PHP endpoints return 'image' instead of 'image_url'
)
