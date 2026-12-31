package io.github.uzair332g.rickmorty.di

// Desktop has no build types: `./gradlew :composeApp:run` turns this on, packaged apps leave it off.
internal actual val isDebugBuild: Boolean = System.getProperty("rickmorty.debug").toBoolean()
