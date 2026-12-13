# Changelog

## Unreleased

- Supports Minecraft 26.4: the 26.x jars cover 26.1 through 26.4 (NeoForge, Fabric).

## 1.3

- Supports Minecraft 1.20.1 (Forge, Fabric) and 1.21 through 26.3 (NeoForge, Fabric).
- Fixed the recipes failing to load on 1.21 and 1.21.1.
- Fabric builds now declare Fabric API as required. Without it the recipes never loaded.
- 1.20.1 now has the advancement that unlocks the recipes in the recipe book.
- Host trim now uses plain terracotta everywhere. Some older builds accepted any terracotta.
