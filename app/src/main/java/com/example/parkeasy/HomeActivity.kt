package com.example.parkeasy

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class HomeActivity : AppCompatActivity() {

    private lateinit var rvParkingSpots: RecyclerView
    private lateinit var rvMyBookings: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var tvUserName: TextView
    private lateinit var parkingAdapter: ParkingAdapter
    private lateinit var bookingAdapter: BookingAdapter
    private val parkingList = mutableListOf<ParkingSpot>()
    private val filteredParkingList = mutableListOf<ParkingSpot>()
    private val bookingList = mutableListOf<Booking>()
    private val filteredBookingList = mutableListOf<Booking>()
    private lateinit var database: DatabaseReference
    private lateinit var bookingsDatabase: DatabaseReference

    private lateinit var tvFilterAll: TextView
    private lateinit var tvFilterUpcoming: TextView
    private lateinit var tvFilterActive: TextView
    private lateinit var tvFilterFinished: TextView
    private lateinit var tvFilterCancelled: TextView
    private var currentFilter = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        rvParkingSpots = findViewById(R.id.rvParkingSpots)
        rvParkingSpots.layoutManager = LinearLayoutManager(this)
        parkingAdapter = ParkingAdapter(filteredParkingList)
        rvParkingSpots.adapter = parkingAdapter

        tvUserName = findViewById(R.id.tvUserName)

        etSearch = findViewById(R.id.etSearch)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterParkingSpots(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        rvMyBookings = findViewById(R.id.rvMyBookings)
        rvMyBookings.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        bookingAdapter = BookingAdapter(filteredBookingList)
        rvMyBookings.adapter = bookingAdapter

        setupFilters()

        database = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("ParkingSpots")
        bookingsDatabase = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("Bookings")

        val btnLogout = findViewById<Button>(R.id.btnLogout)
        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnAdmin).setOnClickListener {
            startActivity(Intent(this, AdminActivity::class.java))
        }

        val btnToggleTheme = findViewById<ImageButton>(R.id.btnToggleTheme)
        updateThemeIcon(btnToggleTheme)
        btnToggleTheme.setOnClickListener {
            val isDark = ThemeManager.isDarkMode(this)
            ThemeManager.setDarkMode(this, !isDark)
            recreate()
        }

        fetchUserData()
        fetchParkingSpots()
        fetchMyBookings()
        
        // Run this once to populate your database with the design's data
        // addSampleData()
    }

    private fun fetchUserData() {
        val user = FirebaseAuth.getInstance().currentUser
        val userId = user?.uid ?: return
        
        // Initial display from Auth Profile
        user.displayName?.let { 
            tvUserName.text = "Hello $it 👋"
        }

        // Real-time sync from Database
        FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/")
            .getReference("Users")
            .child(userId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val name = snapshot.child("name").getValue(String::class.java)
                    // Check for both 'name' and 'fullName' (common keys)
                    val fullName = snapshot.child("fullName").getValue(String::class.java)
                    val finalName = name ?: fullName
                    
                    if (!finalName.isNullOrEmpty()) {
                        tvUserName.text = "Hello $finalName 👋"
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun fetchParkingSpots() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                parkingList.clear()
                for (postSnapshot in snapshot.children) {
                    val spot = postSnapshot.getValue(ParkingSpot::class.java)
                    spot?.let { parkingList.add(it) }
                }
                filterParkingSpots(etSearch.text.toString())
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@HomeActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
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
        
        val activeColor = android.graphics.Color.parseColor("#3B82F6") // accent_blue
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
                if (booking.status.uppercase() == currentFilter) {
                    filteredBookingList.add(booking)
                }
            }
        }
        bookingAdapter.notifyDataSetChanged()
    }

    private fun updateThemeIcon(btn: ImageButton) {
        val isDark = ThemeManager.isDarkMode(this)
        btn.setImageResource(if (isDark) R.drawable.ic_sun else R.drawable.ic_moon)
    }

    private fun filterParkingSpots(query: String) {
        filteredParkingList.clear()
        if (query.isEmpty()) {
            filteredParkingList.addAll(parkingList)
        } else {
            val lowerCaseQuery = query.lowercase()
            for (spot in parkingList) {
                if (spot.area.lowercase().contains(lowerCaseQuery) || 
                    spot.name.lowercase().contains(lowerCaseQuery)) {
                    filteredParkingList.add(spot)
                }
            }
        }
        parkingAdapter.notifyDataSetChanged()
    }

    private fun addSampleData() {
        val spots = listOf(
            ParkingSpot("1", "Orion Mall", "Malleshwaram", "Dr Rajkumar Road", 37, 36, 45.0, "https://example.com/orion.jpg"),
            ParkingSpot("2", "Mall of Asia", "Yelahanka", "Airport Rd, Multi-Storey", 100, 100, 90.0, "https://example.com/moa.jpg"),
            ParkingSpot("3", "Sampige Parking Area", "Malleshwaram", "Sampige Road, Open Space", 30, 29, 35.0, "https://example.com/sampige.jpg")
        )
        
        for (spot in spots) {
            database.child(spot.id).setValue(spot)
        }
    }
}