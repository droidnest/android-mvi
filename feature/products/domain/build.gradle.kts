plugins {
    alias(libs.plugins.androidmvi.jvm.library)
    `java-test-fixtures`
}

dependencies {
    api(project(":core:domain"))

    testFixturesImplementation(libs.kotlinx.coroutines.core)
}
