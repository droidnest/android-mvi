pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "android-mvi"
include(":app")

include(":core:domain")
include(":core:data")
include(":core:presentation")
include(":core:testing")

include(":feature:products:domain")
include(":feature:products:data")
include(":feature:products:presentation")

include(":feature:history:domain")
include(":feature:history:data")
include(":feature:history:presentation")
 