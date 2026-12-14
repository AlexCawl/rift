pluginManagement {
    repositories {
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

rootProject.name = "Rift Dataset"
include(":core", ":domain", ":ui", ":mutator:annotations", ":mutator:engine", ":mutator:processor", ":generator", ":app")
