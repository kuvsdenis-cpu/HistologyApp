pluginManagement {
    plugins {
        id("com.google.devtools.ksp") version "2.3.14"
    }

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
}
}
rootProject.name = "HistologyApp"
include(":app")
include(":runner")
