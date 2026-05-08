package com.example.parkeasy

import android.app.Application

class ParkEasyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeManager.init(this)
    }
}
