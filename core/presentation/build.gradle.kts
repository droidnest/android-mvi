plugins {
    alias(libs.plugins.androidmvi.android.library.compose)
    alias(libs.plugins.androidmvi.android.hilt)
}

android {
    namespace = "io.droidnest.android_mvi.core.presentation"
}

dependencies {
    api(project(":core:domain"))

    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
