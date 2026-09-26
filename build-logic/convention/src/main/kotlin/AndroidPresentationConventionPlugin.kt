import io.droidnest.android_mvi.buildlogic.libs
import io.droidnest.android_mvi.buildlogic.library
import io.droidnest.android_mvi.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/** A feature's `:presentation` module: Compose + Hilt ViewModels + type-safe navigation on top of `:core:presentation`. */
class AndroidPresentationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("androidmvi-android-library-compose"))
        pluginManager.apply(libs.pluginId("androidmvi-android-hilt"))
        pluginManager.apply(libs.pluginId("kotlin-serialization"))

        dependencies {
            add("implementation", project(":core:presentation"))
            add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-compose"))
            add("implementation", libs.library("androidx-hilt-navigation-compose"))
            add("implementation", libs.library("androidx-navigation-compose"))
            add("implementation", libs.library("kotlinx-serialization-json"))
            add("implementation", libs.library("kotlinx-collections-immutable"))

            add("testImplementation", project(":core:testing"))
        }
    }
}
