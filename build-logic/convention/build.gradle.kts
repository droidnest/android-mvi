plugins {
    `kotlin-dsl`
}

group = "io.droidnest.android_mvi.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("jvmLibrary") {
            id = "androidmvi.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
        register("androidLibrary") {
            id = "androidmvi.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "androidmvi.android.library.compose"
            implementationClass = "AndroidLibraryComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "androidmvi.android.hilt"
            implementationClass = "AndroidHiltConventionPlugin"
        }
        register("androidFeatureApi") {
            id = "androidmvi.android.feature.api"
            implementationClass = "AndroidFeatureApiConventionPlugin"
        }
        register("androidFeatureImpl") {
            id = "androidmvi.android.feature.impl"
            implementationClass = "AndroidFeatureImplConventionPlugin"
        }
        register("androidMviFlavors") {
            id = "androidmvi.android.mvi.flavors"
            implementationClass = "AndroidMviFlavorsConventionPlugin"
        }
    }
}
