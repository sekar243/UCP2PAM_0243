package com.example.ternakku.repositori

import android.app.Application

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = ContainerApp(this)
    }
}