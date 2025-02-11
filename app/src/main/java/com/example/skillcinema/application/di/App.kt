package com.example.skillcinema.application.di

import android.app.Application
import com.example.skillcinema.localdatabase.db.AppDatabase
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App: Application(){

    companion object{
        lateinit var database: AppDatabase
            private set
    }

    override fun onCreate() {
        super.onCreate()

        database = AppDatabase.createInstance(applicationContext)
    }

}