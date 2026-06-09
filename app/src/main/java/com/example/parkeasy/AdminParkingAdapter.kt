package com.example.parkeasy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class AdminParkingAdapter(private val parkingList: List<ParkingSpot>) :
    RecyclerView.Adapter<AdminParkingAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivSpotImage: ImageView = view.findViewById(R.id.ivSpotImage)
        val tvSpotName: TextView = view.findViewById(R.id.tvSpotName)
        val tvLocationArea: TextView = view.findViewById(R.id.tvLocationArea)
        val tvSlots: TextView = view.findViewById(R.id.tvSlots)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val btnEditSpot: ImageView = view.findViewById(R.id.btnEditSpot)
    }

    private var onEditClickListener: ((ParkingSpot) -> Unit)? = null

    fun setOnEditClickListener(listener: (ParkingSpot) -> Unit) {
        onEditClickListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_parking_spot, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val spot = parkingList[position]
        holder.tvSpotName.text = spot.name
        holder.tvLocationArea.text = spot.area
        holder.tvSlots.text = "${spot.totalSlots} Slots"
        holder.tvPrice.text = "₹${spot.pricePerHour.toInt()}/hr"

        holder.btnEditSpot.setOnClickListener {
            onEditClickListener?.invoke(spot)
        }

        Glide.with(holder.itemView.context)
            .load(spot.imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .into(holder.ivSpotImage)
    }

    override fun getItemCount() = parkingList.size
}
