plugins {
    alias(libs.plugins.androidmvi.android.library)
    alias(libs.plugins.androidmvi.android.hilt)
    alias(libs.plugins.room)
}

android {
    namespace = "io.droidnest.android_mvi.feature.notes.data"
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":feature:notes:domain"))
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(testFixtures(project(":feature:notes:domain")))

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.bundles.unit.test)
}
