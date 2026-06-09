package com.example.parkeasy

import android.content.Intent
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProfileActivity : AppCompatActivity() {

    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    private lateinit var btnChangePasswordAction: View
    private lateinit var btnLogoutAction: View
    private lateinit var btnBack: ImageButton
    private lateinit var rvBookingHistory: RecyclerView
    
    private lateinit var tvUpcomingCount: TextView
    private lateinit var tvActiveCount: TextView
    private lateinit var tvCompletedCount: TextView
    private lateinit var tvCancelledCount: TextView

    private lateinit var bookingAdapter: BookingAdapter
    private val bookingHistoryList = mutableListOf<Booking>()
    
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        auth = FirebaseAuth.getInstance()
        val userId = auth.currentUser?.uid ?: return

        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileEmail = findViewById(R.id.tvProfileEmail)
        btnChangePasswordAction = findViewById(R.id.btnChangePasswordAction)
        btnLogoutAction = findViewById(R.id.btnLogoutAction)
        btnBack = findViewById(R.id.btnBack)
        rvBookingHistory = findViewById(R.id.rvBookingHistory)
        
        tvUpcomingCount = findViewById(R.id.tvUpcomingCount)
        tvActiveCount = findViewById(R.id.tvActiveCount)
        tvCompletedCount = findViewById(R.id.tvCompletedCount)
        tvCancelledCount = findViewById(R.id.tvCancelledCount)

        rvBookingHistory.layoutManager = LinearLayoutManager(this)
        bookingAdapter = BookingAdapter(bookingHistoryList)
        rvBookingHistory.adapter = bookingAdapter

        tvProfileEmail.text = auth.currentUser?.email
        auth.currentUser?.displayName?.let { tvProfileName.text = it }

        database = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("Users")
        database.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val finalName = snapshot.child("name").getValue(String::class.java) ?: 
                            snapshot.child("fullName").getValue(String::class.java)
                if (!finalName.isNullOrEmpty()) tvProfileName.text = finalName
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        fetchBookingHistory(userId)

        btnBack.setOnClickListener { finish() }

        btnChangePasswordAction.setOnClickListener { showChangePasswordDialog() }

        btnLogoutAction.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        
        findViewById<View>(R.id.btnEditProfile).setOnClickListener {
            showEditProfileDialog(userId)
        }

        setupBottomNav()
    }

    private fun setupBottomNav() {
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_profile
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_bookings -> {
                    startActivity(Intent(this, MyBookingsActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> true
                else -> false
            }
        }
    }

    private fun showEditProfileDialog(userId: String) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null)
        val etName = view.findViewById<EditText>(R.id.etEditName)
        etName.setText(tvProfileName.text)

        AlertDialog.Builder(this)
            .setTitle("Edit Profile")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
                val newName = etName.text.toString().trim()
                if (newName.isNotEmpty()) {
                    database.child(userId).child("name").setValue(newName).addOnSuccessListener {
                        Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showChangePasswordDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null)
        val etPass = view.findViewById<EditText>(R.id.etNewPassword)
        val btnToggle = view.findViewById<ImageButton>(R.id.btnTogglePass)

        var isVisible = false
        btnToggle.setOnClickListener {
            isVisible = !isVisible
            if (isVisible) {
                etPass.transformationMethod = null
                btnToggle.setImageResource(android.R.drawable.ic_menu_close_clear_cancel) // Eye off mock
            } else {
                etPass.transformationMethod = PasswordTransformationMethod.getInstance()
                btnToggle.setImageResource(android.R.drawable.ic_menu_view)
            }
            etPass.setSelection(etPass.text.length)
        }

        AlertDialog.Builder(this)
            .setTitle("Security Update")
            .setView(view)
            .setPositiveButton("Update") { _, _ ->
                val newPass = etPass.text.toString()
                if (newPass.length >= 6) {
                    auth.currentUser?.updatePassword(newPass)?.addOnCompleteListener { task ->
                        if (task.isSuccessful) Toast.makeText(this, "Password Updated!", Toast.LENGTH_SHORT).show()
                        else Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                } else Toast.makeText(this, "Password too short!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun fetchBookingHistory(userId: String) {
        val bookingsRef = FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("Bookings")
        bookingsRef.orderByChild("userId").equalTo(userId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    bookingHistoryList.clear()
                    var up = 0; var ac = 0; var co = 0; var ca = 0
                    for (ps in snapshot.children) {
                        val b = ps.getValue(Booking::class.java) ?: continue
                        bookingHistoryList.add(b)
                        when (b.getCalculatedStatus()) {
                            "UPCOMING" -> up++; "ACTIVE" -> ac++
                            "FINISHED", "COMPLETED" -> co++; "CANCELLED" -> ca++
                        }
                    }
                    tvUpcomingCount.text = up.toString()
                    tvActiveCount.text = ac.toString()
                    tvCompletedCount.text = co.toString()
                    tvCancelledCount.text = ca.toString()
                    bookingHistoryList.sortByDescending { it.getTimeInterval()?.first ?: 0L }
                    bookingAdapter.notifyDataSetChanged()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }
}
