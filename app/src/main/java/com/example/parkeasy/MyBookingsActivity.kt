package com.example.parkeasy

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MyBookingsActivity : AppCompatActivity() {

    private lateinit var rvMyBookings: RecyclerView
    private lateinit var bookingAdapter: BookingAdapter
    private val bookingList = mutableListOf<Booking>()
    private val filteredBookingList = mutableListOf<Booking>()
    private lateinit var bookingsDatabase: DatabaseReference

    private lateinit var tvFilterAll: TextView
    private lateinit var tvFilterUpcoming: TextView
    private lateinit var tvFilterActive: TextView
    private lateinit var tvFilterFinished: TextView
    private lateinit var tvFilterCancelled: TextView
    private var currentFilter = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_bookings)

        rvMyBookings = findViewById(R.id.rvMyBookings)
        rvMyBookings.layoutManager = LinearLayoutManager(this)
        bookingAdapter = BookingAdapter(filteredBookingList)
        rvMyBookings.adapter = bookingAdapter

        setupFilters()

        bookingsDatabase = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("Bookings")

        fetchMyBookings()
        setupBottomNav()
    }

    private fun setupBottomNav() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_bookings
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_bookings -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun fetchMyBookings() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        bookingsDatabase.orderByChild("userId").equalTo(userId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    bookingList.clear()
                    for (postSnapshot in snapshot.children) {
                        val booking = postSnapshot.getValue(Booking::class.java)
                        booking?.let { bookingList.add(it) }
                    }
                    // Sort by time descending (recent first)
                    bookingList.sortByDescending { it.getTimeInterval()?.first ?: 0L }
                    applyBookingFilter()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun setupFilters() {
        tvFilterAll = findViewById(R.id.tvFilterAll)
        tvFilterUpcoming = findViewById(R.id.tvFilterUpcoming)
        tvFilterActive = findViewById(R.id.tvFilterActive)
        tvFilterFinished = findViewById(R.id.tvFilterFinished)
        tvFilterCancelled = findViewById(R.id.tvFilterCancelled)

        val filters = listOf(tvFilterAll, tvFilterUpcoming, tvFilterActive, tvFilterFinished, tvFilterCancelled)

        tvFilterAll.setOnClickListener { updateFilter("All", filters) }
        tvFilterUpcoming.setOnClickListener { updateFilter("UPCOMING", filters) }
        tvFilterActive.setOnClickListener { updateFilter("ACTIVE", filters) }
        tvFilterFinished.setOnClickListener { updateFilter("FINISHED", filters) }
        tvFilterCancelled.setOnClickListener { updateFilter("CANCELLED", filters) }
    }

    private fun updateFilter(status: String, filterViews: List<TextView>) {
        currentFilter = status
        val activeColor = android.graphics.Color.parseColor("#3B82F6")
        val inactiveColor = android.graphics.Color.GRAY

        for (view in filterViews) {
            val viewStatus = when(view.id) {
                R.id.tvFilterAll -> "All"
                R.id.tvFilterUpcoming -> "UPCOMING"
                R.id.tvFilterActive -> "ACTIVE"
                R.id.tvFilterFinished -> "FINISHED"
                R.id.tvFilterCancelled -> "CANCELLED"
                else -> "All"
            }
            val isSelected = viewStatus == currentFilter
            view.setTextColor(if (isSelected) activeColor else inactiveColor)
            view.setTypeface(null, if (isSelected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
        }
        applyBookingFilter()
    }

    private fun applyBookingFilter() {
        filteredBookingList.clear()
        if (currentFilter == "All") {
            filteredBookingList.addAll(bookingList)
        } else {
            for (booking in bookingList) {
                if (booking.getCalculatedStatus() == currentFilter) {
                    filteredBookingList.add(booking)
                }
            }
        }
        bookingAdapter.notifyDataSetChanged()
    }
}
