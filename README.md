# Craftable Smithing Templates

Adds crafting recipes for every armor trim smithing template and the netherite upgrade template. Finding a diamond
unlocks them all in the recipe book.

Available on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/craftable-smithing-templates-armor-trims) and
[Modrinth](https://modrinth.com/mod/craftable-smithing-templates). The Fabric builds need Fabric API, which loads the
mod's data.

## Supported versions

| Jar | Minecraft | Loaders |
| --- | --- | --- |
| `1.20.1` | 1.20.1 | Forge, Fabric |
| `1.21.1` | 1.21 - 1.21.1 | NeoForge, Fabric |
| `1.21.11` | 1.21.2 - 1.21.11 | NeoForge, Fabric |
| `26.4` | 26.1 - 26.4 | NeoForge, Fabric |

## How the project is laid out

The mod is almost entirely data, built with [Stonecutter](https://stonecutter.kikugie.dev/). Each jar is one node in
`versions/<node>/gradle.properties`.

- `src/main/resources/data/craftabletrims` holds the recipes in the newest format.
  `gradle/mod/data-format.gradle.kts` converts them for older nodes, using the `data.*` settings. Change recipes in
  `src/`, once, and never per version.
- `src/main/java/net/craftabletrims/CraftableTrims.java` is an empty entry point for the loaders.

## Building

Gradle runs on Java 25 (`gradle/gradle-daemon-jvm.properties`): Fabric Loom 1.19, the first that reads 26.4, needs
it. Each node compiles with its own Java (17, 21 or 25), which Gradle finds or downloads.

```bash
./gradlew chiseledBuild
```

Jars land in `versions/<node>/build/libs`.

## Releasing

Pushes to `main` that change a build input publish a GitHub pre-release of the jars. Nothing goes to CurseForge or
Modrinth from those.

To release, set `mod.version` in `gradle.properties`, add a `## <version>` section to `CHANGELOG.md`, then push a
matching tag:

```bash
git tag -a v1.3 -m "Release 1.3"
```

```bash
git push origin v1.3
```

A tag containing `beta` or `alpha` publishes as that type. The Release workflow can also be run from the Actions tab,
with a dry-run option.

To publish only some nodes, fill the workflow's Nodes field, or run locally with `-Ppublish.nodes`: comma
separated node names, `*` matching any text (`26.4-*`, `*-fabric`). A pattern that matches no node fails the run.

```bash
./gradlew publishAllMods -Ppublish.nodes=26.4-fabric,26.4-neoforge -Ppublish.dryRun=true
```

The repository needs two secrets, `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN`.

## In-game tests

Golem Core's harness drives real dev clients. Its `-dev` jar (release named by `deps.golemcore`) and, on Fabric,
Fabric API join the dev run only, through `gradle/golem/harness-runtime.gradle.kts`; the mod's jars never contain or
require Golem Core.

```
./harness/harness up --nodes 26.4-fabric,26.4-neoforge
./harness/harness run TemplateRecipes.java
./harness/harness down
```

The harness runs Gradle offline: after changing `deps.golemcore` or `deps.fabric_api`, run
`./gradlew :<node>:runClient -Pharness.spec=<any file>` once online so the new jars are cached.

`TemplateRecipes` reads the recipe list from `src/` (minus the node's `data.exclude`), then in a world expects each
recipe to unlock once and lock once, and granting `craftabletrims:unlocks/unlock_all_trims` to unlock every one of
them again. Results come back through `tellraw` lines in the log; the log must hold no errors.

## License

All Rights Reserved.
