# Spawner Shards - Development Guide

For what the mod is and how it plays, see [README.md](README.md).

## Installation

Install server-side alongside its declared dependencies (see `fabric.mod.json`); connecting clients need only Pandorical. Version targets live in `gradle.properties` (Minecraft, loader, Fabric API) and `fabric.mod.json` (Java).

## The spawner as a Pandorical interactive block

`MobHeadSpawner.claimSpawnerInteraction()` registers `minecraft:spawner` with Pandorical as interactive, so a Pandorical client leaves a right-click on a spawner to the server instead of predicting that the head in hand is placed on top. The claim is made once at startup, so every right-click on a spawner pays it, head in hand or not.

## Art

`generate_icon.py` and `generate_textures.py` cut the mod's icon and item sprite out of the vanilla jar. Both are deterministic; re-run either after a Minecraft version bump.
