package io.github.uzair332g.rickmorty

import android.app.Application
import io.github.uzair332g.rickmorty.di.initKoin
import io.github.uzair332g.rickmorty.di.setAndroidDebugBuild
import org.koin.android.ext.koin.androidContext

class RickMortyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        setAndroidDebugBuild(BuildConfig.DEBUG)
        initKoin {
            androidContext(this@RickMortyApp)
        }
    }
}
