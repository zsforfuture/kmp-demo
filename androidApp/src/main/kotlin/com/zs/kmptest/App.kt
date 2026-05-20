package com.zs.kmptest

import android.app.Application

class KmpApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContextProvider.context = applicationContext
    }
}