plugins {
    id("java-library")
    id("dev.kikugie.loom-back-compat")
}

fun prop(name: String): String = property(name) as String

val mcVersion = stonecutter.current.version
val javaVersion = prop("java_version").toInt()
// 26.1+ ships unobfuscated: Loom has no remapping, no mod* configurations and no mappings layer there.
val obfuscated = mcVersion.substringBefore('.').toInt() < 26

group = prop("mod.group")
version = "${prop("mod.version")}+$mcVersion"
base.archivesName = "${prop("mod.archive")}-fabric"

java.toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)

// Loom's configurations are referenced by name: Kotlin DSL emits no type-safe accessors for a build script that
// Stonecutter assigns under a non-default file name.
dependencies {
    "minecraft"("com.mojang:minecraft:${prop("deps.minecraft")}")
    val cfg = if (obfuscated) "modImplementation" else "implementation"
    if (obfuscated) "mappings"(loom.officialMojangMappings())
    cfg("net.fabricmc:fabric-loader:${prop("deps.fabric_loader")}")
    // Not compiled against, but required at runtime: Fabric Loader alone does not load a mod's data folder.
    cfg("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric_api")}")
}

tasks.processResources {
    val props = mapOf(
        "mod_id" to prop("mod.id"),
        "mod_name" to prop("mod.name"),
        "mod_version" to prop("mod.version"),
        "mod_author" to prop("mod.author"),
        "mod_license" to prop("mod.license"),
        "mod_description" to prop("mod.description"),
        "mod_homepage" to prop("mod.homepage"),
        "mod_sources" to prop("mod.sources"),
        "mod_issues" to prop("mod.issues"),
        "minecraft_range" to prop("deps.minecraft_range"),
        "java_version" to javaVersion.toString(),
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
    exclude("META-INF/mods.toml", "META-INF/neoforge.mods.toml", "pack.mcmeta")
    dependsOn(tasks.named("stonecutterGenerate"))
}

tasks.withType<JavaCompile>().configureEach {
    options.release = javaVersion
    options.encoding = "UTF-8"
}

apply(from = rootProject.file("gradle/mod/data-format.gradle.kts"))
apply(from = rootProject.file("gradle/mod/publish.gradle.kts"))
apply(from = rootProject.file("gradle/golem/harness-runtime.gradle.kts"))
