pluginManagement {
    repositories {
        // Plain google() avoids missing AGP/other plugin artifacts rejected by coarse include rules.
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Kashta-Kala"
include(":app")
