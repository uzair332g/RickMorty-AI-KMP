plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.androidKotlinMultiplatformLibrary) apply false
    alias(libs.plugins.composeHotReload) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.buildKonfig) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.spotless)
    alias(libs.plugins.detekt)
}

// Static analysis is set up once here and covers the app and the server (which is a separate build).
// Rules for both tools are in .editorconfig and config/detekt/detekt.yml.
val kotlinSources = listOf("androidApp/src", "composeApp/src", "server/src")

spotless {
    kotlin {
        target(kotlinSources.map { "$it/**/*.kt" })
        ktlint(libs.versions.ktlint.get())
            .customRuleSets(listOf("io.nlopez.compose.rules:ktlint:${libs.versions.compose.rules.get()}"))
            // Spotless only reads ktlint's own settings from .editorconfig, so the Compose rule settings go here.
            // Theme values, like MaterialTheme's own CompositionLocals: the spacing scale and the
            // portal green that is readable on the current theme's background.
            .editorConfigOverride(mapOf("compose_allowed_composition_locals" to "LocalAppSpacing,LocalPortalAccent"))
    }
    kotlinGradle {
        target("*.gradle.kts", "androidApp/*.gradle.kts", "composeApp/*.gradle.kts", "server/*.gradle.kts")
        ktlint(libs.versions.ktlint.get())
    }
}

detekt {
    source.setFrom(kotlinSources)
    config.setFrom("config/detekt/detekt.yml")
    buildUponDefaultConfig = true
    parallel = true
}
