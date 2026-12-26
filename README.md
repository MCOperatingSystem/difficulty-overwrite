# Difficulty Overwrite

A Fabric mod that lets hardcore worlds use any difficulty: Peaceful, Easy, Normal or Hard. You still only get one life.

Minecraft 1.21.11 to 26.4. No other mods needed, nothing to set up.

## Changing the difficulty

- **New world:** pick Hardcore, then click the Difficulty button. It starts on Hard, as in vanilla.
- **World you already have:** use the Difficulty button in the options (World Options on 26.x). It stays as it is until you change it.
- **Server:** set `difficulty` in `server.properties`, or use `/difficulty`. Only the server needs the mod.

Vanilla hardcore servers ignore `difficulty` in `server.properties` and always run on Hard. With the mod it counts, and its default is `easy`: set it to `hard` if you want to stay on Hard.

## Building

`./gradlew build` builds one jar per Minecraft version into `versions/*/build/libs/` (needs Java 25). Versions are set up in `stonecutter.properties.toml`. Every merge to `main` publishes a release with all jars and `builds.json` for the MC OS launcher.

`./smoketest.sh 26.3 1.21.11` starts the game headless and checks the buttons, a singleplayer world and a dedicated server (src/gametest).

## License

GPL-3.0-or-later
