package com.example.rickmortykmp

import android.app.Application
import com.example.rickmortykmp.di.initKoin
import org.koin.android.ext.koin.androidContext

class RickMortyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@RickMortyApp)
        }
    }
}
