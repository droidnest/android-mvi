import com.android.build.api.dsl.LibraryExtension
import io.droidnest.android_mvi.buildlogic.BuildConfig
import io.droidnest.android_mvi.buildlogic.libs
import io.droidnest.android_mvi.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Android library with the project's SDK levels, Java target and unit-test stack. Kotlin is built into AGP 9. */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-library"))

        extensions.configure<LibraryExtension> {
            compileSdk = BuildConfig.COMPILE_SDK
            defaultConfig {
                minSdk = BuildConfig.MIN_SDK
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = BuildConfig.JAVA_VERSION
                targetCompatibility = BuildConfig.JAVA_VERSION
            }
        }

        dependencies {
            add("testImplementation", libs.findBundle("unit-test").get())
        }
    }
}
