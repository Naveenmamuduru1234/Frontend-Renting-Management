package com.simats.equipmentrental

data class Tractor(
    val id: Int,
    val name: String,
    val hp: Int,
    val fuelType: String,
    val distance: Double,
    val price: Int,
    val rating: Double,
    val availability: String,
    val icon: Int // Local drawable resource ID
)
