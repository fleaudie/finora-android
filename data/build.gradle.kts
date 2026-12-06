plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.fleaudie.finora.data"

    compileSdk {
        version =
            release(
                libs.versions.android.compile.sdk
                    .get()
                    .toInt(),
            )
    }

    defaultConfig {
        minSdk =
            libs.versions.android.min.sdk
                .get()
                .toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":domain"))

    testImplementation(libs.junit)
}
