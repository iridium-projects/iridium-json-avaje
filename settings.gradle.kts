pluginManagement {
    plugins {
        id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
        id("iridium.dev") version "0.0.5"
    }

    if (settings.rootDir.name != "iridium") {
        val conventions = file("../iridium-conventions")
        if (conventions.resolve("settings.gradle.kts").isFile) {
            includeBuild(conventions)
        }
        val gradle = file("../iridium-gradle")
        if (gradle.resolve("settings.gradle.kts").isFile) {
            includeBuild(gradle)
        }
    }

    repositories {
        gradlePluginPortal()
    }
}

rootProject.name = "iridium-json-avaje"
