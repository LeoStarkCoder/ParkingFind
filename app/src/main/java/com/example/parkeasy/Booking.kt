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
    var ownerId: String = "",
    var slots: List<String> = emptyList()
) {
    fun getCalculatedStatus(): String {
        val s = status.uppercase()
        // If it's already cancelled or finished in DB, keep it
        if (s == "CANCELLED" || s == "FINISHED" || s == "COMPLETED") return s
        
        val interval = getTimeInterval()
        return if (interval != null) {
            val now = System.currentTimeMillis()
            when {
                now < interval.first -> "UPCOMING"
                now > interval.second -> "FINISHED"
                else -> "ACTIVE"
            }
        } else {
            s
        }
    }

    fun getTimeInterval(): Pair<Long, Long>? {
        return try {
            val dateClean = date.replace("/", "-")
            val formats = listOf(
                "d-M-yyyy", "d-M-yy", "dd-MM-yyyy", "dd-MM-yy",
                "d MMM yyyy", "dd MMM yyyy", "MMMM d, yyyy"
            )
            
            var startTime: Long = 0
            for (fmt in formats) {
                try {
                    val sdf = java.text.SimpleDateFormat("$fmt h:mm a", java.util.Locale.US)
                    val parsed = sdf.parse("$dateClean $time")
                    if (parsed != null) {
                        startTime = parsed.time
                        break
                    }
                } catch (e: Exception) {}
            }

            if (startTime == 0L) return null
            
            val durationHours = duration.toIntOrNull() ?: 1
            val endTime = startTime + (durationHours * 3600000L)
            Pair(startTime, endTime)
        } catch (e: Exception) {
            null
        }
    }
}
