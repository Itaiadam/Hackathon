package com.seeingu.app

import android.app.Application
import com.seeingu.app.prefs.AppPreferences

class SeeingUApp : Application() {
    lateinit var prefs: AppPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        prefs = AppPreferences(this)
    }
}
