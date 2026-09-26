plugins {
    alias(libs.plugins.androidmvi.android.presentation)
}

android {
    namespace = "io.droidnest.android_mvi.feature.posts.presentation"
}

dependencies {
    implementation(project(":feature:posts:domain"))

    testImplementation(testFixtures(project(":feature:posts:domain")))
}
