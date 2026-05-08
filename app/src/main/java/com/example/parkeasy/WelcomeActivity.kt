package com.example.parkeasy

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class WelcomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onStart() {
        super.onStart()
        // Removed auto-redirect to allow viewing the Welcome/Landing screen
        // auth = FirebaseAuth.getInstance()
        // if (auth.currentUser != null) {
        //     startActivity(Intent(this, HomeActivity::class.java))
        //     finish()
        // }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        auth = FirebaseAuth.getInstance()

        val btnRegisterNow = findViewById<Button>(R.id.btnRegisterNow)
        val btnGoToLogin = findViewById<Button>(R.id.btnGoToLogin)

        btnRegisterNow.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnGoToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}
