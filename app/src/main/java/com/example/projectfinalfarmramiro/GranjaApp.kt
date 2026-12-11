package com.example.projectfinalfarmramiro

import android.app.Application
import com.example.projectfinalfarmramiro.di.AppContainer

class GranjaApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
