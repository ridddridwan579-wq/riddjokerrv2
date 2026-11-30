package com.devridd.jokerv2

import android.app.Application
import com.devridd.jokerv2.data.local.AppDatabase

class JokerApplication : Application() {

    val database by lazy {
        AppDatabase.getDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()
    }
}

