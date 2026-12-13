plugins {
    id("java-library")
    id("net.neoforged.moddev") version "2.0.150"
}

fun prop(name: String): String = property(name) as String

val mcVersion = stonecutter.current.version
val javaVersion = prop("java_version").toInt()

group = prop("mod.group")
version = "${prop("mod.version")}+$mcVersion"
base.archivesName = "${prop("mod.archive")}-neoforge"

java.toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)

neoForge {
    enable {
        version = prop("deps.neoforge")
        // Only the @Mod annotation is compiled against, so skip recompiling Minecraft: it takes minutes.
        isDisableRecompilation = true
    }
    runs {
        configureEach { ideName = "NeoForge ${name.replaceFirstChar { it.uppercase() }} ($mcVersion)" }
        register("client") {
            client()
            gameDirectory = file("runs/client")
        }
        register("server") {
            server()
            gameDirectory = file("runs/server")
        }
    }
    mods {
        register(prop("mod.id")) { sourceSet(sourceSets["main"]) }
    }
}

tasks.processResources {
    val props = mapOf(
        "mod_id" to prop("mod.id"),
        "mod_name" to prop("mod.name"),
        "mod_version" to prop("mod.version"),
        "mod_author" to prop("mod.author"),
        "mod_license" to prop("mod.license"),
        "mod_description" to prop("mod.description"),
        "mod_issues" to prop("mod.issues"),
        "minecraft_range" to prop("deps.minecraft_range"),
        "neoforge_range" to prop("deps.neoforge_range"),
        // 26.x deprecates logoFile, and NeoForge 26.4.0.0-beta crashes on any loading warning (neoforged/NeoForge#3800).
        "icon_key" to if (mcVersion.substringBefore('.').toInt() >= 26) "iconFile" else "logoFile",
    )
    inputs.properties(props)
    filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
    exclude("fabric.mod.json", "META-INF/mods.toml", "pack.mcmeta")
    dependsOn(tasks.named("stonecutterGenerate"))
}

tasks.withType<JavaCompile>().configureEach {
    options.release = javaVersion
    options.encoding = "UTF-8"
}

apply(from = rootProject.file("gradle/mod/data-format.gradle.kts"))
apply(from = rootProject.file("gradle/mod/publish.gradle.kts"))
apply(from = rootProject.file("gradle/golem/harness-runtime.gradle.kts"))
