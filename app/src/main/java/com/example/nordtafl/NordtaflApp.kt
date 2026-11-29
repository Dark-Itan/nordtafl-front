package com.example.nordtafl

import android.app.Application
import com.example.nordtafl.core.network.RetrofitClient

class NordtaflApp : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.init(this)
    }
}