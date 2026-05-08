package com.example.parkeasy

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class AdminActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etArea: EditText
    private lateinit var etAddress: EditText
    private lateinit var etSlots: EditText
    private lateinit var etRate: EditText
    private lateinit var btnAdd: Button
    private lateinit var spinnerParkingType: Spinner
    private lateinit var rvMyPlaces: RecyclerView
    private lateinit var tvTotalEarnings: TextView
    private lateinit var tvAdminGreeting: TextView
    
    private lateinit var database: DatabaseReference
    private lateinit var bookingsDatabase: DatabaseReference
    private lateinit var auth: FirebaseAuth
    
    private val myPlacesList = mutableListOf<ParkingSpot>()
    private lateinit var adminAdapter: AdminParkingAdapter
    private val parkingTypes = arrayOf("Mall", "Apartment", "Open Parking")
    private val typeImages = mapOf(
        "Mall" to "https://images.unsplash.com/photo-1542210890-76bac019808d?q=80&w=2070&auto=format&fit=crop",
        "Apartment" to "https://images.unsplash.com/photo-1545179605-1296651e9d43?q=80&w=2070&auto=format&fit=crop",
        "Open Parking" to "https://images.unsplash.com/photo-1506521781263-d8422e82f27a?q=80&w=2070&auto=format&fit=crop"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("ParkingSpots")
        bookingsDatabase = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("Bookings")

        etName = findViewById(R.id.etAdminParkingName)
        etArea = findViewById(R.id.etAdminArea)
        etAddress = findViewById(R.id.etAdminFullAddress)
        etSlots = findViewById(R.id.etAdminTotalSlots)
        etRate = findViewById(R.id.etAdminHourlyRate)
        btnAdd = findViewById(R.id.btnAddParkingLocation)
        spinnerParkingType = findViewById(R.id.spinnerParkingType)
        rvMyPlaces = findViewById(R.id.rvAdminMyPlaces)
        tvTotalEarnings = findViewById(R.id.tvTotalEarnings)
        tvAdminGreeting = findViewById(R.id.tvAdminGreeting)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, parkingTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerParkingType.adapter = adapter

        val btnToggleTheme = findViewById<ImageButton>(R.id.btnAdminToggleTheme)
        updateThemeIcon(btnToggleTheme)
        btnToggleTheme.setOnClickListener {
            val isDark = ThemeManager.isDarkMode(this)
            ThemeManager.setDarkMode(this, !isDark)
            recreate()
        }

        val ivAdminLogo = findViewById<ImageView>(R.id.ivAdminLogo)
        Glide.with(this)
            .load("https://thumbs.dreamstime.com/b/parking-logo-white-background-parking-logo-230232402.jpg")
            .circleCrop()
            .into(ivAdminLogo)

        fetchUserData()

        rvMyPlaces.layoutManager = LinearLayoutManager(this)
        adminAdapter = AdminParkingAdapter(myPlacesList)
        rvMyPlaces.adapter = adminAdapter

        findViewById<Button>(R.id.btnAdminHome).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }

        findViewById<Button>(R.id.btnAdminLogout).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        btnAdd.setOnClickListener {
            addParkingLocation()
        }

        fetchMyPlaces()
        calculateEarnings()
    }

    private fun fetchUserData() {
        tvAdminGreeting.text = "Admin Panel"
    }

    private fun updateThemeIcon(btn: ImageButton) {
        val isDark = ThemeManager.isDarkMode(this)
        btn.setImageResource(if (isDark) R.drawable.ic_sun else R.drawable.ic_moon)
    }

    private fun addParkingLocation() {
        val name = etName.text.toString().trim()
        val area = etArea.text.toString().trim()
        val address = etAddress.text.toString().trim()
        val slotsStr = etSlots.text.toString().trim()
        val rateStr = etRate.text.toString().trim()

        val slots = slotsStr.toIntOrNull() ?: 0
        val rate = rateStr.toDoubleOrNull() ?: 0.0
        val currentUser = auth.currentUser
        val ownerId = currentUser?.uid ?: ""

        // 1. Check Authentication
        if (currentUser == null) {
            Toast.makeText(this, "Error: You must be logged in to add a place", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Validate Inputs
        if (name.isEmpty() || area.isEmpty() || address.isEmpty() || slots <= 0 || rate <= 0) {
            Toast.makeText(this, "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
            return
        }

        // 3. Create ID and Object
        val id = database.push().key ?: ""

        val selectedType = spinnerParkingType.selectedItem.toString()
        val finalImageUrl = typeImages[selectedType] ?: "https://images.unsplash.com/photo-1506521781263-d8422e82f27a?q=80&w=2070&auto=format&fit=crop"

        val spot = ParkingSpot(
            id = id,
            name = name,
            area = area,
            address = address,
            totalSlots = slots,
            availableSlots = slots,
            pricePerHour = rate,
            imageUrl = finalImageUrl,
            ownerId = ownerId
        )

        // 4. Save to Database with Detailed Failure Handling
        database.child(id).setValue(spot)
            .addOnSuccessListener {
                Toast.makeText(this, "$name added successfully!", Toast.LENGTH_LONG).show()
                clearFields()
                // We don't need to call fetchMyPlaces() manually if addValueEventListener is working
            }
            .addOnFailureListener { e ->
                // This will tell you if it's a "Permission Denied" or "Network Error"
                Toast.makeText(this, "Upload Failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                android.util.Log.e("AdminActivity", "Database Error", e)
            }
    }

    private fun clearFields() {
        etName.text.clear()
        etArea.text.clear()
        etAddress.text.clear()
        etSlots.text.clear()
        etRate.text.clear()
    }

    private fun fetchMyPlaces() {
        val userId = auth.currentUser?.uid ?: return
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                myPlacesList.clear()
                for (postSnapshot in snapshot.children) {
                    try {
                        val spot = postSnapshot.getValue(ParkingSpot::class.java)
                        if (spot != null && spot.ownerId == userId) {
                            myPlacesList.add(spot)
                        }
                    } catch (e: Exception) {
                        // Log or handle deserialization error
                    }
                }
                adminAdapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun calculateEarnings() {
        val userId = auth.currentUser?.uid ?: return
        bookingsDatabase.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var total = 0.0
                for (postSnapshot in snapshot.children) {
                    val booking = postSnapshot.getValue(Booking::class.java)
                    // Include both ACTIVE and FINISHED bookings in earnings
                    if (booking?.ownerId == userId && (booking.status == "FINISHED" || booking.status == "ACTIVE")) {
                        val amount = booking.total.replace("₹", "").trim().toDoubleOrNull() ?: 0.0
                        total += amount
                    }
                }
                tvTotalEarnings.text = "₹${total.toInt()}"
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}