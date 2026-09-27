plugins {
    alias(libs.plugins.androidmvi.android.library)
    alias(libs.plugins.androidmvi.android.hilt)
    alias(libs.plugins.room)
}

android {
    namespace = "io.droidnest.android_mvi.feature.history.data"
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(project(":feature:history:domain"))
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(testFixtures(project(":feature:history:domain")))

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.bundles.unit.test)
}
