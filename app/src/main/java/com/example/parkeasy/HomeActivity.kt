package com.example.parkeasy

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class HomeActivity : AppCompatActivity() {

    private lateinit var rvParkingSpots: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var tvUserName: TextView
    private lateinit var parkingAdapter: ParkingAdapter
    private val parkingList = mutableListOf<ParkingSpot>()
    private val filteredParkingList = mutableListOf<ParkingSpot>()
    private lateinit var database: DatabaseReference
    private lateinit var bookingsDatabase: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        rvParkingSpots = findViewById(R.id.rvParkingSpots)
        rvParkingSpots.layoutManager = LinearLayoutManager(this)
        parkingAdapter = ParkingAdapter(filteredParkingList)
        rvParkingSpots.adapter = parkingAdapter

        tvUserName = findViewById(R.id.tvUserName)
        tvUserName.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        etSearch = findViewById(R.id.etSearch)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterParkingSpots(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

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
        setupBottomNav()
        setupSupportClicks()
    }

    private fun setupSupportClicks() {
        findViewById<android.view.View>(R.id.layoutEmailUs).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = android.net.Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf("support@parkeasy.in"))
                putExtra(Intent.EXTRA_SUBJECT, "Support Request - ParkEasy")
            }
            try {
                startActivity(Intent.createChooser(intent, "Send Email..."))
            } catch (e: Exception) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupBottomNav() {
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_bookings -> {
                    startActivity(Intent(this, MyBookingsActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun fetchUserData() {
        val user = FirebaseAuth.getInstance().currentUser
        val userId = user?.uid ?: return
        
        user.displayName?.let { 
            tvUserName.text = "Hello $it 👋"
        }

        FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/")
            .getReference("Users")
            .child(userId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val name = snapshot.child("name").getValue(String::class.java)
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
                recalculateAvailability()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@HomeActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun recalculateAvailability() {
        bookingsDatabase.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val spotActiveCounts = mutableMapOf<String, Int>()
                val now = System.currentTimeMillis()

                for (postSnapshot in snapshot.children) {
                    val booking = postSnapshot.getValue(Booking::class.java) ?: continue
                    if (booking.status == "CANCELLED") continue
                    
                    val interval = booking.getTimeInterval()
                    if (interval != null && now >= interval.first && now <= interval.second) {
                        val currentCount = spotActiveCounts.getOrDefault(booking.spotId, 0)
                        spotActiveCounts[booking.spotId] = currentCount + booking.slots.size
                    }
                }

                var changed = false
                for (spot in parkingList) {
                    val activeNow = spotActiveCounts.getOrDefault(spot.id, 0)
                    val calculatedAvailable = (spot.totalSlots - activeNow).coerceAtLeast(0)
                    
                    if (spot.availableSlots != calculatedAvailable) {
                        spot.availableSlots = calculatedAvailable
                        database.child(spot.id).child("availableSlots").setValue(calculatedAvailable)
                        changed = true
                    }
                }
                if (changed) {
                    filterParkingSpots(etSearch.text.toString())
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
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
}
