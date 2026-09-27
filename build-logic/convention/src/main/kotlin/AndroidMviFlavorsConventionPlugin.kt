import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import io.droidnest.android_mvi.buildlogic.MviFlavor
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * The `mvi` flavor dimension: one flavor per MVI style. Applied to the app and to every module
 * whose presentation code differs per style; flavorless modules are shared by all flavors.
 */
class AndroidMviFlavorsConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.withPlugin("com.android.application") {
            extensions.configure<ApplicationExtension> {
                flavorDimensions += MviFlavor.DIMENSION
                productFlavors {
                    MviFlavor.entries.forEach { flavor ->
                        create(flavor.flavorName) {
                            dimension = MviFlavor.DIMENSION
                            isDefault = flavor.isDefault
                            // Distinct ids let every style be installed side by side.
                            if (!flavor.isDefault) applicationIdSuffix = ".${flavor.flavorName}"
                        }
                    }
                }
            }
        }
        pluginManager.withPlugin("com.android.library") {
            extensions.configure<LibraryExtension> {
                flavorDimensions += MviFlavor.DIMENSION
                productFlavors {
                    MviFlavor.entries.forEach { flavor ->
                        create(flavor.flavorName) {
                            dimension = MviFlavor.DIMENSION
                            isDefault = flavor.isDefault
                        }
                    }
                }
            }
        }
    }
}
