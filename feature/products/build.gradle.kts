plugins {
    alias(libs.plugins.androidmvi.android.feature)
}

android {
    namespace = "io.droidnest.android_mvi.feature.products"
}

dependencies {
    implementation(project(":feature:history"))
    implementation(libs.retrofit)

    testImplementation(testFixtures(project(":feature:history")))
}
