plugins {
    alias(libs.plugins.androidmvi.android.presentation)
}

android {
    namespace = "io.droidnest.android_mvi.feature.history.presentation"
}

dependencies {
    implementation(project(":feature:history:domain"))

    testImplementation(testFixtures(project(":feature:history:domain")))
}
