package com.example.agm.stepup

import android.app.Application
import android.util.Log

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FaceSdk.start(this) { ok, message -> Log.i("double-vote-guard", "engine ready=$ok ($message)") }
    }
}
