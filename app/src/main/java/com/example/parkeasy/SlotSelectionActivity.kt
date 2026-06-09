package com.example.parkeasy

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.*
import com.example.parkeasy.ui.screens.SlotSelectionFlow
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class SlotSelectionActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var spotsDatabase: DatabaseReference
    
    private var spotId: String = ""
    private var spotName: String = ""
    private var spotArea: String = ""
    private var spotAddress: String = ""
    private var spotPrice: Double = 0.0
    private var totalSlots: Int = 0
    private var ownerId: String = ""
    private var imageUrl: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        spotId = intent.getStringExtra("SPOT_ID") ?: ""
        spotName = intent.getStringExtra("SPOT_NAME") ?: "Parking"
        spotArea = intent.getStringExtra("SPOT_AREA") ?: ""
        spotAddress = intent.getStringExtra("SPOT_ADDRESS") ?: ""
        spotPrice = intent.getDoubleExtra("SPOT_PRICE", 0.0)
        totalSlots = intent.getIntExtra("TOTAL_SLOTS", 40)
        ownerId = intent.getStringExtra("OWNER_ID") ?: ""
        imageUrl = intent.getStringExtra("IMAGE_URL") ?: ""

        database = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("Bookings")
        spotsDatabase = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("ParkingSpots")

        setContent {
            var occupiedSlots by remember { mutableStateOf(setOf<Int>()) }
            var selectedDate by remember { mutableStateOf("") }
            var selectedTime by remember { mutableStateOf("") }
            var selectedDuration by remember { mutableStateOf("1") }

            // Fetch occupied slots whenever time selection changes
            LaunchedEffect(selectedDate, selectedTime, selectedDuration) {
                if (selectedDate.isEmpty() || selectedTime.isEmpty()) return@LaunchedEffect
                
                val userInterval = getUserInterval(selectedDate, selectedTime, selectedDuration) ?: return@LaunchedEffect

                database.orderByChild("spotId").equalTo(spotId).addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val occupied = mutableSetOf<Int>()
                        for (postSnapshot in snapshot.children) {
                            val booking = postSnapshot.getValue(Booking::class.java) ?: continue
                            if (booking.status == "CANCELLED") continue
                            
                            val bookingInterval = booking.getTimeInterval()
                            if (bookingInterval != null && intervalsOverlap(userInterval, bookingInterval)) {
                                booking.slots.forEach { slotStr ->
                                    val index = slotStr.removePrefix("S").toIntOrNull()?.minus(1)
                                    if (index != null && index in 0 until totalSlots) {
                                        occupied.add(index)
                                    }
                                }
                            }
                        }
                        occupiedSlots = occupied
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
            }

            SlotSelectionFlow(
                spotName = spotName,
                spotPrice = spotPrice,
                totalSlots = totalSlots,
                occupiedSlots = occupiedSlots,
                onBack = { finish() },
                onConfirm = { slots, date, time, duration ->
                    confirmBooking(slots, date, time, duration)
                },
                onTimeChange = { date, time, duration ->
                    selectedDate = date
                    selectedTime = time
                    selectedDuration = duration
                }
            )
        }
    }

    private fun getUserInterval(date: String, time: String, duration: String): Pair<Long, Long>? {
        return try {
            val sdf = java.text.SimpleDateFormat("d-M-yyyy h:mm a", java.util.Locale.US)
            val startTime = sdf.parse("$date $time")?.time ?: return null
            val endTime = startTime + (duration.toIntOrNull() ?: 1) * 3600000L
            Pair(startTime, endTime)
        } catch (e: Exception) {
            null
        }
    }

    private fun intervalsOverlap(i1: Pair<Long, Long>, i2: Pair<Long, Long>): Boolean {
        return i1.first < i2.second && i2.first < i1.second
    }

    private fun confirmBooking(selectedSlots: List<String>, date: String, time: String, duration: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        
        val bookingId = database.push().key ?: return
        val durInt = duration.toIntOrNull() ?: 1
        val totalAmount = selectedSlots.size * spotPrice * durInt

        val booking = Booking(
            id = bookingId,
            userId = userId,
            spotId = spotId,
            spotName = spotName,
            location = spotArea,
            address = spotAddress,
            date = date,
            time = time,
            rate = "₹${spotPrice.toInt()}/hr",
            duration = duration,
            total = "₹${totalAmount.toInt()}",
            status = "UPCOMING",
            imageUrl = imageUrl,
            ownerId = ownerId,
            slots = selectedSlots
        )
        
        database.child(bookingId).setValue(booking).addOnSuccessListener {
            // We update the static count, but the "real" check happens by overlap
            spotsDatabase.child(spotId).runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    val spot = currentData.getValue(ParkingSpot::class.java) ?: return Transaction.success(currentData)
                    spot.availableSlots = (spot.availableSlots - selectedSlots.size).coerceAtLeast(0)
                    currentData.value = spot
                    return Transaction.success(currentData)
                }
                override fun onComplete(error: DatabaseError?, committed: Boolean, snapshot: DataSnapshot?) {
                    Toast.makeText(this@SlotSelectionActivity, "Booking successful!", Toast.LENGTH_LONG).show()
                    finish()
                }
            })
        }
    }
}
