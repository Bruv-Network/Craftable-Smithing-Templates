plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.4-neoforge" /* [SC] DO NOT EDIT */

tasks.register("chiseledBuild") {
    group = "build"
    description = "Builds every registered version/loader node."
    dependsOn(stonecutter.tasks.named("build"))
}

// Add -Ppublish.dryRun=true to build and log the uploads without making them, and -Ppublish.nodes=26.4-*,1.21.11-fabric
// to upload only those nodes.
tasks.register("publishAllMods") {
    group = "publishing"
    description = "Publishes every version/loader node to Modrinth and CurseForge."
    dependsOn(stonecutter.tasks.named("publishMods"))
    // publish.nodes picks nodes by name (`*` matches any text); a pattern that matches no node is a typo, not "none".
    val patterns = providers.gradleProperty("publish.nodes").orNull.orEmpty()
        .split(',').map(String::trim).filter(String::isNotEmpty)
    val nodes = stonecutter.versions.map { it.project }
    val unmatched = patterns.filter { pattern ->
        val regex = Regex(pattern.split('*').joinToString(".*", transform = Regex::escape))
        nodes.none(regex::matches)
    }
    if (unmatched.isNotEmpty()) {
        throw GradleException("publish.nodes: no node matches ${unmatched.joinToString()}; " +
            "nodes are ${nodes.joinToString()}")
    }
}

stonecutter parameters {
    val loader = node.metadata.project.substringAfterLast('-')

    // Loader constants, used as `//? if fabric {`.
    constants["fabric"] = loader == "fabric"
    constants["neoforge"] = loader == "neoforge"
    constants["forge"] = loader == "forge"
}
