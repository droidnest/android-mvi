plugins {
    alias(libs.plugins.androidmvi.android.feature.impl)
    alias(libs.plugins.room)
}

android {
    namespace = "io.droidnest.android_mvi.feature.history"
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(project(":feature:history:api"))
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.bundles.unit.test)

    "orbitImplementation"(libs.orbit.viewmodel)
    "orbitImplementation"(libs.orbit.compose)
    "testOrbitImplementation"(libs.orbit.test)
    "moleculeImplementation"(libs.molecule.runtime)
}
