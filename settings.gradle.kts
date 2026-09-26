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

include(":feature:posts:domain")
include(":feature:posts:data")
include(":feature:posts:presentation")

include(":feature:notes:domain")
include(":feature:notes:data")
include(":feature:notes:presentation")
 