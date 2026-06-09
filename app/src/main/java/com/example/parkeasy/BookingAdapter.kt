package com.example.parkeasy

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class BookingAdapter(private val bookingList: List<Booking>) :
    RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val ivBookingImage: ImageView =
            view.findViewById(R.id.ivBookingImage)

        val tvBookingSpotName: TextView =
            view.findViewById(R.id.tvBookingSpotName)

        val tvBookingArea: TextView =
            view.findViewById(R.id.tvBookingArea)

        val tvBookingAddress: TextView =
            view.findViewById(R.id.tvBookingAddress)

        val tvBookingDate: TextView =
            view.findViewById(R.id.tvBookingDate)

        val tvBookingTime: TextView =
            view.findViewById(R.id.tvBookingTime)

        val tvBookingRate: TextView =
            view.findViewById(R.id.tvBookingRate)

        val tvBookingStatus: TextView =
            view.findViewById(R.id.tvBookingStatus)

        val btnTicket: Button =
            view.findViewById(R.id.btnTicket)


        val btnCancel: Button =
            view.findViewById(R.id.btnCancel)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BookingViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking_card, parent, false)

        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: BookingViewHolder,
        position: Int
    ) {

        val booking = bookingList[position]

        holder.tvBookingSpotName.text = booking.spotName
        holder.tvBookingArea.text = booking.location
        holder.tvBookingDate.text = booking.date
        holder.tvBookingTime.text = booking.time
        val cleanRate = booking.rate.replace("₹", "").replace("/hr", "").trim()
        holder.tvBookingRate.text = "₹$cleanRate /hr"
        
        val currentStatus = booking.getCalculatedStatus()
        holder.tvBookingStatus.text = currentStatus

        // Status color and background
        val (statusColor, statusBg) = when (currentStatus) {
            "UPCOMING" -> Color.parseColor("#F97316") to Color.parseColor("#FFF7ED")
            "ACTIVE" -> Color.parseColor("#3B82F6") to Color.parseColor("#EFF6FF")
            "FINISHED", "COMPLETED" -> Color.parseColor("#22C55E") to Color.parseColor("#F0FDF4")
            "CANCELLED" -> Color.parseColor("#EF4444") to Color.parseColor("#FEF2F2")
            else -> Color.GRAY to Color.parseColor("#F1F5F9")
        }

        holder.tvBookingStatus.backgroundTintList = ColorStateList.valueOf(statusBg)
        holder.tvBookingStatus.setTextColor(statusColor)

        // Sub status text (dynamic based on new status)
        val tvStatusSub = holder.itemView.findViewById<TextView>(R.id.tvStatusSub)
        if (currentStatus == "UPCOMING") {
            tvStatusSub?.visibility = View.VISIBLE
            tvStatusSub?.text = "Starts soon"
            tvStatusSub?.setTextColor(statusColor)
        } else if (currentStatus == "ACTIVE") {
            tvStatusSub?.visibility = View.VISIBLE
            tvStatusSub?.text = "In Progress"
            tvStatusSub?.setTextColor(statusColor)
        } else {
            tvStatusSub?.visibility = View.GONE
        }

        // Total
        val tvBookingTotal = holder.itemView.findViewById<TextView>(R.id.tvBookingTotal)
        val cleanTotal = booking.total.replace("₹", "").trim()
        tvBookingTotal?.text = "₹$cleanTotal"

        // Slots
        val tvBookingSlots = holder.itemView.findViewById<TextView>(R.id.tvBookingSlots)
        tvBookingSlots?.text = if (booking.slots.isNotEmpty()) "Slot: ${booking.slots.joinToString(", ")}" else "No slots"

        // Cancel button
        if (currentStatus == "UPCOMING") {
            holder.btnCancel.visibility = View.VISIBLE
            holder.btnCancel.setOnClickListener {
                cancelBooking(booking, holder.itemView.context)
            }
        } else {
            holder.btnCancel.visibility = View.GONE
        }

        // Duration
        val tvBookingDuration = holder.itemView.findViewById<TextView>(R.id.tvBookingDuration)
        tvBookingDuration?.text = "${booking.duration} hr(s)"

        // Image
        val finalImageUrl =
            if (
                booking.imageUrl.isNullOrEmpty() ||
                booking.imageUrl.contains("example.com")
            ) {

                when {

                    booking.spotName.contains("Mall", ignoreCase = true) -> {
                        "https://images.unsplash.com/photo-1590674899484-d5640e854abe?q=80&w=2070&auto=format&fit=crop"
                    }

                    booking.spotName.contains("Open Park", ignoreCase = true) -> {
                        "https://images.unsplash.com/photo-1506521781263-d8422e82f27a?q=80&w=2070&auto=format&fit=crop"
                    }

                    booking.spotName.contains("Apartment", ignoreCase = true) -> {
                        "https://images.unsplash.com/photo-1545179605-1296651e9d43?q=80&w=2070&auto=format&fit=crop"
                    }

                    booking.spotName.contains("Basement", ignoreCase = true) -> {
                        "https://images.unsplash.com/photo-1573348722427-f1d6819fdf98?q=80&w=2070&auto=format&fit=crop"
                    }

                    else -> {
                        "https://images.unsplash.com/photo-1506521781263-d8422e82f27a?q=80&w=2070&auto=format&fit=crop"
                    }
                }

            } else {
                booking.imageUrl
            }

        Glide.with(holder.itemView.context)
            .load(finalImageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .into(holder.ivBookingImage)

        // Ticket button click
        holder.btnTicket.setOnClickListener {

            try {

                val context = holder.itemView.context

                val intent = Intent(
                    context,
                    TicketActivity::class.java
                )

                // Send all data safely as String
                intent.putExtra(
                    "BOOKING_ID",
                    booking.id.toString()
                )

                intent.putExtra(
                    "SPOT_NAME",
                    booking.spotName.toString()
                )

                intent.putExtra(
                    "ADDRESS",
                    booking.address.toString()
                )

                intent.putExtra(
                    "DATE",
                    booking.date.toString()
                )

                intent.putExtra(
                    "TIME",
                    booking.time.toString()
                )

                intent.putExtra(
                    "DURATION",
                    booking.duration.toString()
                )

                intent.putExtra(
                    "TOTAL",
                    booking.total.toString()
                )

                intent.putExtra(
                    "SLOTS",
                    booking.slots.joinToString(", ")
                )

                context.startActivity(intent)

            } catch (e: Exception) {

                e.printStackTrace()

                Toast.makeText(
                    holder.itemView.context,
                    "Error opening ticket: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun cancelBooking(booking: Booking, context: android.content.Context) {
        val database = com.google.firebase.database.FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/")
        val bookingRef = database.getReference("Bookings").child(booking.id)
        val spotRef = database.getReference("ParkingSpots").child(booking.spotId)

        // 1. Update Booking Status
        bookingRef.child("status").setValue("CANCELLED").addOnSuccessListener {
            // 2. Increment Available Slots
            spotRef.runTransaction(object : com.google.firebase.database.Transaction.Handler {
                override fun doTransaction(currentData: com.google.firebase.database.MutableData): com.google.firebase.database.Transaction.Result {
                    val spot = currentData.getValue(ParkingSpot::class.java) ?: return com.google.firebase.database.Transaction.success(currentData)
                    
                    // Add back the slots from this booking
                    val slotsToRestore = booking.slots.size
                    spot.availableSlots = (spot.availableSlots + slotsToRestore).coerceAtMost(spot.totalSlots)
                    
                    currentData.value = spot
                    return com.google.firebase.database.Transaction.success(currentData)
                }

                override fun onComplete(error: com.google.firebase.database.DatabaseError?, committed: Boolean, snapshot: com.google.firebase.database.DataSnapshot?) {
                    if (committed) {
                        Toast.makeText(context, "Booking cancelled and slots restored", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Failed to update availability: ${error?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to cancel booking", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int {
        return bookingList.size
    }
}