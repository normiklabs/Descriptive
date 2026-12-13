pluginManagement {
    val loomVersion = providers.gradleProperty("loom_version").get()
    val moddevVersion = providers.gradleProperty("moddev_version").get()

    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://repo.papermc.io/repository/maven-public/")
        gradlePluginPortal()
        mavenCentral()
    }

    plugins {
        id("net.fabricmc.fabric-loom") version loomVersion
        id("net.neoforged.moddev") version moddevVersion
        id("io.github.goooler.shadow") version "8.1.8"
        id("xyz.jpenilla.run-paper") version "3.1.0"
    }
}

rootProject.name = "descriptive"
include("common", "fabric", "neoforge", "paper")
