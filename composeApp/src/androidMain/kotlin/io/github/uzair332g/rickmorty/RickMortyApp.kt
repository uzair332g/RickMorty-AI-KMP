package io.github.uzair332g.rickmorty

import android.app.Application
import io.github.uzair332g.rickmorty.di.initKoin
import org.koin.android.ext.koin.androidContext

class RickMortyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@RickMortyApp)
        }
    }
}
