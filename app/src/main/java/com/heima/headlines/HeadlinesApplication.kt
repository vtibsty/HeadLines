package com.heima.headlines

import android.app.Application

class HeadlinesApplication : Application() {

    companion object {
        lateinit var context: Application
            private set
    }

    override fun onCreate() {
        super.onCreate()
        context = this
    }
}