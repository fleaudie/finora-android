// Top-level build file where you can add configuration options common to all sub-projects/modules.

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.androidx.room) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
val detektConfigFile = rootProject.file("config/detekt/detekt.yml")

subprojects {
    if (path != ":core") {
        apply(plugin = "dev.detekt")
        apply(plugin = "org.jlleitschuh.gradle.ktlint")

        extensions.configure<DetektExtension> {
            buildUponDefaultConfig = true
            config.setFrom(detektConfigFile)
            parallel = true
            ignoreFailures = false
        }

        tasks.withType<Detekt>().configureEach {
            jvmTarget = "11"
        }
    }
}
