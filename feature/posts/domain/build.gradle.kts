plugins {
    alias(libs.plugins.androidmvi.jvm.library)
    `java-test-fixtures`
}

dependencies {
    api(project(":core:domain"))
    api(libs.kotlinx.coroutines.core)
    implementation(libs.javax.inject)

    testFixturesImplementation(libs.kotlinx.coroutines.core)
    testImplementation(testFixtures(project(":core:domain")))
}
