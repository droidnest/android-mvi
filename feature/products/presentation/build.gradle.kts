plugins {
    alias(libs.plugins.androidmvi.android.presentation)
}

android {
    namespace = "io.droidnest.android_mvi.feature.products.presentation"
}

dependencies {
    implementation(project(":feature:products:domain"))
    implementation(project(":feature:history:domain"))

    testImplementation(testFixtures(project(":feature:products:domain")))
    testImplementation(testFixtures(project(":feature:history:domain")))
    testImplementation(testFixtures(project(":core:domain")))
}
