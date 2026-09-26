plugins {
    alias(libs.plugins.androidmvi.android.presentation)
}

android {
    namespace = "io.droidnest.android_mvi.feature.notes.presentation"
}

dependencies {
    implementation(project(":feature:notes:domain"))

    testImplementation(testFixtures(project(":feature:notes:domain")))
    testImplementation(testFixtures(project(":core:domain")))
}
