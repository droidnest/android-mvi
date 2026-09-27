import io.droidnest.android_mvi.buildlogic.libs
import io.droidnest.android_mvi.buildlogic.library
import io.droidnest.android_mvi.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * A feature's `:api` module: the routes, `navigateTo…` functions and contracts other modules may
 * use. No Compose, no Hilt, no screens — depending on it never pulls in the feature's implementation.
 */
class AndroidFeatureApiConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("androidmvi-android-library"))
        pluginManager.apply(libs.pluginId("kotlin-serialization"))

        dependencies {
            add("api", project(":core:domain"))
            add("api", libs.library("androidx-navigation-compose"))
            add("implementation", libs.library("kotlinx-serialization-json"))
        }
    }
}
