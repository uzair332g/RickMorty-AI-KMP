package io.github.uzair332g.rickmorty.ui

import android.app.Application
import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.test.core.app.ApplicationProvider
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

// JUnit inherits @RunWith, so every UiTest in commonTest runs with Robolectric on Android.
@RunWith(RobolectricTestRunner::class)
actual abstract class PlatformUiTest actual constructor() {

    // Compose tests launch a ComponentActivity, which ui-test-manifest only declares in debug builds.
    // Registering it here lets the tests run in release unit tests too.
    @Before
    fun registerComposeTestActivity() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val activity = ActivityInfo().apply {
            name = ComponentActivity::class.java.name
            packageName = context.packageName
            // Match androidApp's manifest theme so tests don't lose vertical space to a default action bar.
            theme = android.R.style.Theme_Material_Light_NoActionBar
        }
        shadowOf(context.packageManager).addOrUpdateActivity(activity)
    }
}
