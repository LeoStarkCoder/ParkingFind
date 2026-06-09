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
    private lateinit var pieChart: com.example.parkeasy.ui.SimplePieChart
    private lateinit var layoutLegend: LinearLayout
    
    private lateinit var database: DatabaseReference
    private lateinit var bookingsDatabase: DatabaseReference
    private lateinit var auth: FirebaseAuth
    
    private val myPlacesList = mutableListOf<ParkingSpot>()
    private lateinit var adminAdapter: AdminParkingAdapter
     private var editingSpotId: String? = null
    private val parkingTypes = arrayOf("Mall", "Apartment", "Open Parking")
    private val typeImages = mapOf(
        "Mall" to "https://images.unsplash.com/photo-1590674899484-d5640e854abe?q=80&w=2070&auto=format&fit=crop",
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
        pieChart = findViewById(R.id.pieChart)
        layoutLegend = findViewById(R.id.layoutLegend)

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
        ivAdminLogo.setImageResource(R.drawable.ic_launcher_foreground)
        ivAdminLogo.setBackgroundResource(R.drawable.ic_launcher_background)
        ivAdminLogo.clipToOutline = true

        fetchUserData()

        rvMyPlaces.layoutManager = LinearLayoutManager(this)
        adminAdapter = AdminParkingAdapter(myPlacesList)
        rvMyPlaces.adapter = adminAdapter

        adminAdapter.setOnEditClickListener { spot ->
            editingSpotId = spot.id
            etName.setText(spot.name)
            etArea.setText(spot.area)
            etAddress.setText(spot.address)
            etSlots.setText(spot.totalSlots.toString())
            etRate.setText(spot.pricePerHour.toString())
            btnAdd.text = "Update Location"
            
            // Scroll to top to see the form
            findViewById<androidx.core.widget.NestedScrollView>(R.id.adminNestedScroll)?.smoothScrollTo(0, 0)
        }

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
        val id = editingSpotId ?: database.push().key ?: ""
        val isEditing = editingSpotId != null

        val selectedType = spinnerParkingType.selectedItem.toString()
        val finalImageUrl = typeImages[selectedType] ?: "https://images.unsplash.com/photo-1506521781263-d8422e82f27a?q=80&w=2070&auto=format&fit=crop"

        if (isEditing) {
            database.child(id).get().addOnSuccessListener { snapshot ->
                val existingSpot = snapshot.getValue(ParkingSpot::class.java)
                val diff = slots - (existingSpot?.totalSlots ?: slots)
                val newAvailable = ((existingSpot?.availableSlots ?: slots) + diff).coerceAtLeast(0)

                val spot = ParkingSpot(
                    id = id,
                    name = name,
                    area = area,
                    address = address,
                    totalSlots = slots,
                    availableSlots = newAvailable,
                    pricePerHour = rate,
                    imageUrl = finalImageUrl,
                    ownerId = ownerId
                )
                saveSpotToDb(spot, true)
            }
        } else {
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
            saveSpotToDb(spot, false)
        }
    }

    private fun saveSpotToDb(spot: ParkingSpot, wasEditing: Boolean) {
        database.child(spot.id).setValue(spot)
            .addOnSuccessListener {
                val action = if (wasEditing) "updated" else "added"
                Toast.makeText(this, "${spot.name} $action successfully!", Toast.LENGTH_LONG).show()
                clearFields()
                editingSpotId = null
                btnAdd.text = "Add Parking Location"
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Operation Failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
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
                val spotEarnings = mutableMapOf<String, Double>()
                
                for (postSnapshot in snapshot.children) {
                    val booking = postSnapshot.getValue(Booking::class.java)
                    if (booking != null && booking.ownerId == userId) {
                        val calcStatus = booking.getCalculatedStatus()
                        if (calcStatus == "FINISHED" || calcStatus == "ACTIVE") {
                            val amount = booking.total.replace("₹", "").trim().toDoubleOrNull() ?: 0.0
                            total += amount
                            spotEarnings[booking.spotName] = (spotEarnings[booking.spotName] ?: 0.0) + amount
                        }
                    }
                }
                tvTotalEarnings.text = "₹${total.toInt()}"
                updatePieChart(spotEarnings)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun updatePieChart(spotEarnings: Map<String, Double>) {
        if (spotEarnings.isEmpty()) {
            pieChart.visibility = android.view.View.GONE
            layoutLegend.removeAllViews()
            val emptyTv = TextView(this).apply {
                text = "No earnings data available"
                setTextColor(android.graphics.Color.GRAY)
            }
            layoutLegend.addView(emptyTv)
            return
        }

        pieChart.visibility = android.view.View.VISIBLE
        val colors = listOf(
            android.graphics.Color.parseColor("#3B82F6"), // Blue
            android.graphics.Color.parseColor("#10B981"), // Green
            android.graphics.Color.parseColor("#F59E0B"), // Amber
            android.graphics.Color.parseColor("#EF4444"), // Red
            android.graphics.Color.parseColor("#8B5CF6")  // Purple
        )

        val chartData = mutableListOf<Pair<Float, Int>>()
        layoutLegend.removeAllViews()

        spotEarnings.entries.toList().sortedByDescending { it.value }.take(5).forEachIndexed { index, entry ->
            val color = colors[index % colors.size]
            chartData.add(entry.value.toFloat() to color)

            // Add legend item
            val legendItem = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, 4, 0, 4)
            }

            val dot = android.view.View(this).apply {
                layoutParams = LinearLayout.LayoutParams(12, 12).apply {
                    marginEnd = 8
                }
                val drawable = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(color)
                }
                background = drawable
            }

            val label = TextView(this).apply {
                text = "${entry.key}: ₹${entry.value.toInt()}"
                textSize = 12f
                setTextColor(android.graphics.Color.GRAY)
            }

            legendItem.addView(dot)
            legendItem.addView(label)
            layoutLegend.addView(legendItem)
        }

        pieChart.setData(chartData)
    }

}
