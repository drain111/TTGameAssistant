rootProject.name = "ttgameassistant"

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        mavenCentral()
    }
}

include(
    ":services:gateway",
    ":services:identity",
    ":services:asset",
    ":services:game",
    ":services:session",
    ":services:ai",
    ":libs:common"
)
