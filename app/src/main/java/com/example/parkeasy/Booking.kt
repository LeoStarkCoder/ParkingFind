package com.example.parkeasy

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Booking(
    var id: String = "",
    var userId: String = "",
    var spotId: String = "",
    var spotName: String = "",
    var location: String = "",
    var address: String = "",
    var date: String = "",
    var time: String = "",
    var rate: String = "",
    var duration: String = "",
    var total: String = "",
    var status: String = "ACTIVE", // ACTIVE, FINISHED, CANCELLED
    var imageUrl: String = "",
    var ownerId: String = ""
)
