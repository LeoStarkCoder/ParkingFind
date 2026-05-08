package com.example.parkeasy

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.*

class ParkingAdapter(private val parkingList: List<ParkingSpot>) :
    RecyclerView.Adapter<ParkingAdapter.ParkingViewHolder>() {

    class ParkingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivSpotImage: ImageView = view.findViewById(R.id.ivSpotImage)
        val tvSpotName: TextView = view.findViewById(R.id.tvSpotName)
        val tvLocationArea: TextView = view.findViewById(R.id.tvLocationArea)
        val tvLocationAddress: TextView = view.findViewById(R.id.tvLocationAddress)
        val tvSlots: TextView = view.findViewById(R.id.tvSlots)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val etDate: EditText = view.findViewById(R.id.etDate)
        val etTime: EditText = view.findViewById(R.id.etTime)
        val etDuration: EditText = view.findViewById(R.id.etDuration)
        val btnBookNow: Button = view.findViewById(R.id.btnBookNow)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParkingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_parking_spot, parent, false)
        return ParkingViewHolder(view)
    }

    override fun onBindViewHolder(holder: ParkingViewHolder, position: Int) {
        val spot = parkingList[position]
        
        holder.tvSpotName.text = spot.name
        holder.tvLocationArea.text = spot.area
        holder.tvLocationAddress.text = spot.address
        holder.tvSlots.text = "${spot.availableSlots} / ${spot.totalSlots} slots"
        holder.tvPrice.text = "₹${spot.pricePerHour} / hour"

        // 1. Load Image using Glide
        Glide.with(holder.itemView.context)
            .load(spot.imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .into(holder.ivSpotImage)

        // 2. Date Picker Implementation
        holder.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(holder.itemView.context, { _, year, month, day ->
                // Use consistent format: day-month-year
                val selectedDate = "$day-${month + 1}-$year"
                holder.etDate.setText(selectedDate)
                // Clear time if date changes to ensure re-validation
                holder.etTime.setText("")
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            
            // Restrict to current date and future
            datePickerDialog.datePicker.minDate = calendar.timeInMillis
            datePickerDialog.show()
        }

        // 3. Time Picker Implementation
        holder.etTime.setOnClickListener {
            val dateStr = holder.etDate.text.toString()
            if (dateStr.isEmpty()) {
                Toast.makeText(holder.itemView.context, "Please select a date first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val calendar = Calendar.getInstance()
            val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
            val currentMinute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(holder.itemView.context, { _, hour, minute ->
                val selectedCalendar = Calendar.getInstance()
                val dateParts = dateStr.split("-")
                selectedCalendar.set(Calendar.DAY_OF_MONTH, dateParts[0].toInt())
                selectedCalendar.set(Calendar.MONTH, dateParts[1].toInt() - 1)
                selectedCalendar.set(Calendar.YEAR, dateParts[2].toInt())
                selectedCalendar.set(Calendar.HOUR_OF_DAY, hour)
                selectedCalendar.set(Calendar.MINUTE, minute)

                if (selectedCalendar.before(Calendar.getInstance())) {
                    Toast.makeText(holder.itemView.context, "Cannot select a past time", Toast.LENGTH_SHORT).show()
                } else {
                    val format = if (hour < 12) "AM" else "PM"
                    val displayHour = if (hour > 12) hour - 12 else if (hour == 0) 12 else hour
                    holder.etTime.setText(String.format("%02d:%02d %s", displayHour, minute, format))
                }
            }, currentHour, currentMinute, false).show()
        }

        holder.btnBookNow.setOnClickListener {
            val date = holder.etDate.text.toString()
            val time = holder.etTime.text.toString()
            val durationStr = holder.etDuration.text.toString()
            
            if (date.isEmpty() || time.isEmpty() || durationStr.isEmpty()) {
                Toast.makeText(holder.itemView.context, "Please select date, time and duration", Toast.LENGTH_SHORT).show()
            } else if (spot.availableSlots <= 0) {
                Toast.makeText(holder.itemView.context, "No slots available", Toast.LENGTH_SHORT).show()
            } else {
                saveBooking(holder, spot, date, time, durationStr)
            }
        }
    }

    private fun saveBooking(holder: ParkingViewHolder, spot: ParkingSpot, date: String, time: String, durationStr: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("Bookings")
        val spotsDatabase = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("ParkingSpots")
        val bookingId = database.push().key ?: return

        val duration = durationStr.toIntOrNull() ?: 1
        val totalPrice = spot.pricePerHour * duration

        // Advanced Status Logic: Compare booking start time with current time
        val bookingStatus = try {
            val sdf = java.text.SimpleDateFormat("d-M-yyyy h:mm a", Locale.getDefault())
            val startDateTime = sdf.parse("$date $time")
            val now = Calendar.getInstance()
            
            // If booking starts more than 5 minutes from now, mark as UPCOMING
            if (startDateTime != null && startDateTime.time > (now.timeInMillis + 300000)) {
                "UPCOMING"
            } else {
                "ACTIVE"
            }
        } catch (e: Exception) {
            "ACTIVE"
        }

        val booking = Booking(
            id = bookingId,
            userId = userId,
            spotId = spot.id,
            spotName = spot.name,
            location = spot.area,
            address = spot.address,
            date = date,
            time = time,
            rate = "₹${spot.pricePerHour}/hr",
            duration = duration.toString(),
            total = "₹$totalPrice",
            status = bookingStatus,
            imageUrl = spot.imageUrl,
            ownerId = spot.ownerId
        )

        database.child(bookingId).setValue(booking).addOnSuccessListener {
            // Update available slots
            val newAvailableSlots = spot.availableSlots - 1
            spotsDatabase.child(spot.id).child("availableSlots").setValue(newAvailableSlots)
            
            Toast.makeText(holder.itemView.context, "Booking successful for ${spot.name}", Toast.LENGTH_LONG).show()
            holder.etDate.setText("")
            holder.etTime.setText("")
            holder.etDuration.setText("")
        }.addOnFailureListener {
            Toast.makeText(holder.itemView.context, "Booking failed: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount() = parkingList.size
}
