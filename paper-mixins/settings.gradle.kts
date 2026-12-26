pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.kikugie.dev/releases")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.8"
}

rootProject.name = "paper-mixins"

stonecutter {
    kotlinController = true
    centralScript = "build.gradle.kts"
    create(rootProject) {
        versions("1.20.6", "1.21.1", "1.21.3", "1.21.4", "26.3", "26.4.1")
        vcsVersion = "26.4.1"
    }
}
