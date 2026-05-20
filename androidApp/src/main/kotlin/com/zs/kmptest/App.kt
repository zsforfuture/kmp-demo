package com.zs.kmptest

import android.app.Application

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContextProvider.context = applicationContext
    }
}