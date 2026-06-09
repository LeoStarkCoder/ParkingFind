package com.example.parkeasy

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth


import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import com.bumptech.glide.Glide

import androidx.activity.compose.setContent
import com.example.parkeasy.ui.screens.RegisterScreen

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        auth = FirebaseAuth.getInstance()

        setContent {
            RegisterScreen(
                onRegisterClick = { name, email, phone, password ->
                    if (name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                    } else {
                        auth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    val user = auth.currentUser
                                    val userId = user?.uid
                                    
                                    val profileUpdates = UserProfileChangeRequest.Builder()
                                        .setDisplayName(name)
                                        .build()
                                    user?.updateProfile(profileUpdates)

                                    val userMap = mapOf("name" to name, "email" to email, "phone" to phone)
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
                },
                onLoginClick = {
                    finish()
                }
            )
        }
    }
}
