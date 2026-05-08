package com.example.parkeasy

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class
ParkingSpot(
    var id: String = "",
    var name: String = "",
    var area: String = "",
    var address: String = "",
    var totalSlots: Int = 0,
    var availableSlots: Int = 0,
    var pricePerHour: Double = 0.0,
    var imageUrl: String = "",
    var ownerId: String = ""
)
