plugins {
    alias(libs.plugins.androidmvi.android.library.compose)
    alias(libs.plugins.androidmvi.android.hilt)
}

android {
    namespace = "io.droidnest.android_mvi.core.presentation"
}

dependencies {
    api(project(":core:domain"))
    api(libs.coil.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    runtimeOnly(libs.coil.network.okhttp)
}
