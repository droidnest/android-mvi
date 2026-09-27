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
}
