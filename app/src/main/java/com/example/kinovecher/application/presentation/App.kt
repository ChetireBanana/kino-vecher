package com.example.kinovecher.application.presentation

import com.example.kinovecher.application.di.BaseApp
import com.example.kinovecher.localdatabase.db.AppDatabase
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App: BaseApp(){
    companion object{
        lateinit var database: AppDatabase
            private set
    }

    override fun onCreate() {
        super.onCreate()

        database = AppDatabase.Companion.createInstance(applicationContext)
    }

}