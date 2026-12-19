pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenLocal()
        maven("https://ecohub.wiki/maven/api/")
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "EcoPets"

// Core
include(":eco-core")
include(":eco-core:core-api")
include(":eco-core:core-plugin")
