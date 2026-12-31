# Development status

Last updated 31 December 2026.

**Status:** Beta. The main features are in place, but the barrel can replace a chest that has items in it.

## Testing

- 3.0.0 loaded a world on 1.20.1
- The current code builds in Docker (checked 31 December 2026)
- "Loaded a world" means the game started with the mod and entered a world. Each feature was not retested one by one

## Next steps

1. Make `canReplace` in `DeathChestManager.java` skip blocks with a block entity and unbreakable blocks. This is needed before leaving beta
2. Check barrels every 10 to 20 ticks instead of every tick
3. Add a command to find barrels, experience storage and a config

## Building

You need JDK 17. To build without installing Java, use Docker:

```bash
docker run --rm -v "$PWD":/project -w /project eclipse-temurin:17-jdk sh gradlew build --no-daemon
```

The mod is written to `build/libs/`. Files ending in `-sources.jar` are not for the `mods` folder.

The Minecraft, loader, Fabric API and mod versions are set in `gradle.properties`. Keep `depends` in `src/main/resources/fabric.mod.json` in line with them.

Do not build from a very short path such as `/p`. Loom 1.2.7 fails there with `StringIndexOutOfBoundsException`.

The code for Minecraft 1.21.11 is in the commit "Load death chest in integrated server". No jar of it was kept.
