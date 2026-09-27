import com.android.build.api.dsl.LibraryExtension
import io.droidnest.android_mvi.buildlogic.libs
import io.droidnest.android_mvi.buildlogic.library
import io.droidnest.android_mvi.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * A feature's `:impl` module: its `domain`, `data` and `presentation` layers as packages, with
 * Compose + Hilt + type-safe navigation on top of `:core`. It may depend on other features' `:api`
 * modules, never on another `:impl`.
 */
class AndroidFeatureImplConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("androidmvi-android-library-compose"))
        pluginManager.apply(libs.pluginId("androidmvi-android-hilt"))
        pluginManager.apply(libs.pluginId("kotlin-serialization"))
        pluginManager.apply(libs.pluginId("androidmvi-android-mvi-flavors"))

        extensions.configure<LibraryExtension> {
            testFixtures.enable = true
            // The Compose runtime traces through android.os.Trace; Molecule presenter tests run it on
            // the JVM, where the android.jar stubs would otherwise throw "Method … not mocked".
            testOptions.unitTests.isReturnDefaultValues = true
        }

        dependencies {
            add("api", project(":core:domain"))
            add("implementation", project(":core:data"))
            add("implementation", project(":core:presentation"))
            add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-compose"))
            add("implementation", libs.library("androidx-hilt-navigation-compose"))
            add("implementation", libs.library("androidx-navigation-compose"))
            add("implementation", libs.library("kotlinx-serialization-json"))
            add("implementation", libs.library("kotlinx-collections-immutable"))

            // The Compose compiler also runs on test fixtures, so they need the runtime on their classpath.
            add("testFixturesImplementation", platform(libs.library("androidx-compose-bom")))
            add("testFixturesImplementation", libs.library("androidx-compose-runtime"))
            add("testFixturesImplementation", libs.library("kotlinx-coroutines-core"))

            add("testImplementation", project(":core:testing"))
            add("testImplementation", testFixtures(project(":core:domain")))
        }
    }
}
