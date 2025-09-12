package com.example.gym.tuner

import android.app.Application
import android.util.Log

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FaceSdk.start(this) { ok, message -> Log.i("gym-threshold-lab", "engine ready=$ok ($message)") }
    }
}
