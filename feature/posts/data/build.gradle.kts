plugins {
    alias(libs.plugins.androidmvi.android.library)
    alias(libs.plugins.androidmvi.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.droidnest.android_mvi.feature.posts.data"
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":feature:posts:domain"))
    implementation(libs.retrofit)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(testFixtures(project(":feature:posts:domain")))
}
