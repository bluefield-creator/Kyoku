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

rootProject.name = "Kyoku"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")
include(":lib:http")
include(":booru:api")
include(":booru:danbooru")
include(":booru:gelbooru")
include(":lib:store")
