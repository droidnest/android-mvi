plugins {
    alias(libs.plugins.androidmvi.android.library)
    alias(libs.plugins.androidmvi.android.hilt)
}

android {
    namespace = "io.droidnest.android_mvi.core.data"
}

dependencies {
    api(project(":core:domain"))
    api(libs.retrofit)

    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
}
