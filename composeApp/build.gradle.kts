import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.buildKonfig)
    alias(libs.plugins.roborazzi)
}

kotlin {
    compilerOptions {
        // UI tests use an expect class (PlatformUiTest) to run with Robolectric on Android.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    jvm()

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.koin.android)
            implementation(libs.kotlinx.coroutines.android)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.material.icons.extended)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            implementation(libs.koog.agents)
            implementation(libs.koog.google.client)
            implementation(libs.kotlin.logging)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
            implementation(libs.koog.agents.test)
            implementation(libs.compose.uiTest)
        }
        androidUnitTest.dependencies {
            implementation(libs.junit)
            implementation(libs.robolectric)
            implementation(libs.roborazzi)
            implementation(libs.roborazzi.compose)
            implementation(libs.roborazzi.annotations)
            implementation(libs.roborazzi.previewScannerSupport)
            implementation(libs.composable.preview.scanner)
            implementation(libs.androidx.compose.ui.test.junit4)
        }
        jvmTest.dependencies {
            implementation(libs.junit)
            implementation(libs.roborazzi.desktopPreviewScannerSupport)
            implementation(libs.composable.preview.scanner)
        }
        iosTest.dependencies {
            implementation(libs.roborazzi.compose.ios)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }
}

android {
    namespace = "io.github.uzair332g.rickmorty"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "io.github.uzair332g.rickmorty"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildFeatures {
        buildConfig = true
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        unitTests {
            // Robolectric needs the merged Android resources to render Compose.
            isIncludeAndroidResources = true
            all { it.systemProperties["robolectric.pixelCopyRenderMode"] = "hardware" }
        }
    }
}

dependencies {
    debugImplementation(libs.compose.uiTooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// Android and desktop: one screenshot test per @Preview under the ui package (App/MainActivity previews need Koin
// and the network, so they stay out). iOS can't scan previews, so iosTest calls them by hand.
// Each platform renders differently, so each keeps its own reference images under screenshots/<target>.
roborazzi {
    outputDir.set(layout.projectDirectory.dir("screenshots"))
    @OptIn(ExperimentalRoborazziApi::class)
    separateOutputDirs.set(true)
    @OptIn(ExperimentalRoborazziApi::class)
    generateComposePreviewDesktopTests {
        enable = true
        packages = listOf("io.github.uzair332g.rickmorty.ui")
        includePrivatePreviews = true
        // Fixes the theme of light previews, see DesktopPreviewTester.
        testerQualifiedClassName = "io.github.uzair332g.rickmorty.ui.DesktopPreviewTester"
        useScanOptionParametersInTester = true
    }
    @OptIn(ExperimentalRoborazziApi::class)
    generateComposePreviewRobolectricTests {
        enable = true
        packages = listOf("io.github.uzair332g.rickmorty.ui")
        includePrivatePreviews = true
        robolectricConfig = mapOf(
            "sdk" to "[35]",
            "qualifiers" to "RobolectricDeviceQualifiers.Pixel5",
        )
    }
}

val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

// The proxy URL isn't secret, so it's in gradle.properties; local.properties can override it (blank = no proxy).
val aiProxyUrl = localProperties.getProperty("AI_PROXY_URL")
    ?: providers.gradleProperty("AI_PROXY_URL").getOrElse("")

// Keys are for development without the proxy. With a proxy they are left out, so no build can contain them by accident.
fun developmentKey(name: String): String = if (aiProxyUrl.isBlank()) localProperties.getProperty(name, "") else ""

buildkonfig {
    packageName = "io.github.uzair332g.rickmorty"
    defaultConfigs {
        buildConfigField(STRING, "GEMINI_API_KEY", developmentKey("GEMINI_API_KEY"))
        buildConfigField(STRING, "GROQ_API_KEY", developmentKey("GROQ_API_KEY"))
        buildConfigField(STRING, "AI_PROXY_URL", aiProxyUrl.trim().trimEnd('/'))
    }
}

compose.resources {
    packageOfResClass = "io.github.uzair332g.rickmorty.generated.resources"
}

compose.desktop {
    application {
        mainClass = "io.github.uzair332g.rickmorty.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "io.github.uzair332g.rickmorty"
            packageVersion = "1.0.0"
        }
    }
}

// Request logging for `./gradlew :composeApp:run` only; packaged desktop apps don't log (see DebugBuild.jvm.kt).
tasks.withType<JavaExec>().matching { it.name == "run" }.configureEach {
    systemProperty("rickmorty.debug", "true")
}
