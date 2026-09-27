plugins {
    alias(libs.plugins.androidmvi.android.feature)
    alias(libs.plugins.room)
}

android {
    namespace = "io.droidnest.android_mvi.feature.history"
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.bundles.unit.test)
}
