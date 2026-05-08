package com.example.parkeasy

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth


import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import com.bumptech.glide.Glide

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private fun updateThemeIcon(btn: ImageButton) {
        val isDark = ThemeManager.isDarkMode(this)
        btn.setImageResource(if (isDark) R.drawable.ic_sun else R.drawable.ic_moon)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)
        val btnToggleTheme = findViewById<ImageButton>(R.id.btnToggleTheme)
        updateThemeIcon(btnToggleTheme)
        btnToggleTheme.setOnClickListener {
            val isDark = ThemeManager.isDarkMode(this)
            ThemeManager.setDarkMode(this, !isDark)
            recreate()
        }

        tvLogin.setOnClickListener {
            finish()
        }

        val ivRegisterLogo = findViewById<ImageView>(R.id.ivRegisterLogo)
        Glide.with(this)
            .load("https://thumbs.dreamstime.com/b/parking-logo-white-background-parking-logo-230232402.jpg")
            .centerCrop()
            .into(ivRegisterLogo)

        btnRegister.setOnClickListener {
            
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val user = auth.currentUser
                            val userId = user?.uid
                            
                            // 1. Update Profile Display Name
                            val profileUpdates = UserProfileChangeRequest.Builder()
                                .setDisplayName(name)
                                .build()
                            user?.updateProfile(profileUpdates)

                            // 2. Save to Realtime Database
                            val userMap = mapOf("name" to name, "email" to email)
                            if (userId != null) {
                                FirebaseDatabase.getInstance("https://parkeasy-ff621-default-rtdb.firebaseio.com/").getReference("Users")
                                    .child(userId)
                                    .setValue(userMap)
                                    .addOnSuccessListener {
                                        Toast.makeText(this, "Registered Successfully!", Toast.LENGTH_SHORT).show()
                                        startActivity(Intent(this, LoginActivity::class.java))
                                        finish()
                                    }
                            }
                        } else {
                            Toast.makeText(this, task.exception?.message, Toast.LENGTH_LONG).show()
                        }
                    }
            }
        }
    }
}