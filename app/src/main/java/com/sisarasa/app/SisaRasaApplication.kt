package com.sisarasa.app

import android.app.Application
import com.sisarasa.app.di.AppContainer
import com.sisarasa.app.di.ContainerApp

class SisaRasaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = ContainerApp(this)
    }
}