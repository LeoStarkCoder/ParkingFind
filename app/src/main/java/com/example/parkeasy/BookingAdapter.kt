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
        holder.tvBookingAddress.text = booking.address
        holder.tvBookingDate.text = "Date: ${booking.date}"
        holder.tvBookingTime.text = "Time: ${booking.time}"
        holder.tvBookingRate.text = "Rate: ${booking.rate}"
        holder.tvBookingStatus.text = booking.status

        // Status color
        val statusColor = when (booking.status.uppercase()) {

            "ACTIVE" -> Color.parseColor("#4CAF50")

            "UPCOMING" -> Color.parseColor("#FFC107")

            "CANCELLED" -> Color.parseColor("#F44336")

            "FINISHED" -> Color.parseColor("#000000")

            else -> Color.GRAY
        }

        holder.tvBookingStatus.backgroundTintList =
            ColorStateList.valueOf(statusColor)

        holder.tvBookingStatus.setTextColor(Color.WHITE)

        // Total
        val tvBookingTotal =
            holder.itemView.findViewById<TextView>(R.id.tvBookingTotal)

        tvBookingTotal?.text = "Total: ₹${booking.total}"

        // Duration
        val tvBookingDuration =
            holder.itemView.findViewById<TextView>(R.id.tvBookingDuration)

        tvBookingDuration?.text =
            "Duration: ${booking.duration} hr(s)"

        // Image
        val finalImageUrl =
            if (
                booking.imageUrl.isNullOrEmpty() ||
                booking.imageUrl.contains("example.com")
            ) {

                when {

                    booking.spotName.contains("Mall", ignoreCase = true) -> {
                        "https://images.unsplash.com/photo-1542210890-76bac019808d?q=80&w=2070&auto=format&fit=crop"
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

    override fun getItemCount(): Int {
        return bookingList.size
    }
}