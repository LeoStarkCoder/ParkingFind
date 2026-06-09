package com.example.parkeasy

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ParkingAdapter(private val parkingList: List<ParkingSpot>) :
    RecyclerView.Adapter<ParkingAdapter.ParkingViewHolder>() {

    class ParkingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivSpotImage: ImageView = view.findViewById(R.id.ivSpotImage)
        val tvSpotName: TextView = view.findViewById(R.id.tvSpotName)
        val tvLocationArea: TextView = view.findViewById(R.id.tvLocationArea)
        val tvLocationAddress: TextView = view.findViewById(R.id.tvLocationAddress)
        val tvSlots: TextView = view.findViewById(R.id.tvSlots)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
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

        Glide.with(holder.itemView.context)
            .load(spot.imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .into(holder.ivSpotImage)

        val navigateToSelection = {
            val context = holder.itemView.context
            val intent = Intent(context, SlotSelectionActivity::class.java).apply {
                putExtra("SPOT_ID", spot.id)
                putExtra("SPOT_NAME", spot.name)
                putExtra("SPOT_AREA", spot.area)
                putExtra("SPOT_ADDRESS", spot.address)
                putExtra("SPOT_PRICE", spot.pricePerHour)
                putExtra("TOTAL_SLOTS", spot.totalSlots)
                putExtra("OWNER_ID", spot.ownerId)
                putExtra("IMAGE_URL", spot.imageUrl)
            }
            context.startActivity(intent)
        }

        holder.itemView.setOnClickListener { navigateToSelection() }
        holder.btnBookNow.setOnClickListener { navigateToSelection() }
    }

    override fun getItemCount() = parkingList.size
}
