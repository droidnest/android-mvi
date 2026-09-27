plugins {
    alias(libs.plugins.androidmvi.android.feature.impl)
}

android {
    namespace = "io.droidnest.android_mvi.feature.products"
}

dependencies {
    implementation(project(":feature:products:api"))
    implementation(project(":feature:history:api"))
    implementation(libs.retrofit)

    "orbitImplementation"(libs.orbit.viewmodel)
    "orbitImplementation"(libs.orbit.compose)
    "testOrbitImplementation"(libs.orbit.test)
    "moleculeImplementation"(libs.molecule.runtime)
}
