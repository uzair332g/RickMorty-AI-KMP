package io.github.uzair332g.rickmorty.di

private var debugBuild: Boolean = false

/** Set from the Android Application entry point because KMP libraries do not generate BuildConfig. */
fun setAndroidDebugBuild(isDebug: Boolean) {
    debugBuild = isDebug
}

internal actual val isDebugBuild: Boolean
    get() = debugBuild
