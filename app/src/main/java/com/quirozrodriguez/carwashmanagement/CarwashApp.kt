package com.quirozrodriguez.carwashmanagement

import android.app.Application
import com.quirozrodriguez.carwashmanagement.di.AppContainer

class CarwashApp : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}