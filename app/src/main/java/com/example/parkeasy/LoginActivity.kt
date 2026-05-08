package com.example.parkeasy

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onStart() {
        super.onStart()
        if (auth.currentUser != null) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }

    private fun updateThemeIcon(btn: ImageButton) {
        val isDark = ThemeManager.isDarkMode(this)
        btn.setImageResource(if (isDark) R.drawable.ic_sun else R.drawable.ic_moon)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)
        val btnToggleTheme = findViewById<ImageButton>(R.id.btnToggleTheme)
        updateThemeIcon(btnToggleTheme)
        btnToggleTheme.setOnClickListener {
            val isDark = ThemeManager.isDarkMode(this)
            ThemeManager.setDarkMode(this, !isDark)
            recreate()
        }

        val ivLoginLogo = findViewById<ImageView>(R.id.ivLoginLogo)
        Glide.with(this)
            .load("https://thumbs.dreamstime.com/b/parking-logo-white-background-parking-logo-230232402.jpg")
            .centerCrop()
            .into(ivLoginLogo)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener {
                        if (it.isSuccessful) {
                            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, HomeActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this, "Login Failed", Toast.LENGTH_SHORT).show()
                        }
                    }
            }
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}