pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("dev.kikugie.stonecutter") version "0.9.8"
    // Picks the Fabric Loom variant per node: fabric-loom-remap below 26, fabric-loom (unobfuscated) from 26.1.
    id("dev.kikugie.loom-back-compat") version "0.4.3"
}

stonecutter {
    create(rootProject) {
        // One node per data-format era and loader. The node name carries the loader, so the logical version
        // used by `//? if >=...` conditions is given separately. Each jar covers the whole era it is named
        // after the newest (or only) build target of: see deps.minecraft_range and publish.minecraftVersions
        // in versions/<node>/gradle.properties.
        fun match(version: String, vararg loaders: String) = loaders.forEach {
            version("$version-$it", version).buildscript = "build.$it.gradle.kts"
        }

        match("26.4", "fabric", "neoforge")    // 26.1 - 26.4
        match("1.21.11", "fabric", "neoforge") // 1.21.2 - 1.21.11
        match("1.21.1", "fabric", "neoforge")  // 1.21 - 1.21.1
        match("1.20.1", "fabric", "forge")     // 1.20.1

        vcsVersion = "26.4-neoforge"
    }
}

rootProject.name = "Craftable-Smithing-Templates"
