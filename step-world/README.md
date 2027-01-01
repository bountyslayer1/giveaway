# Step World

Fabric mod for Minecraft 26.3. Type `/stepworld start` in a singleplayer Overworld to begin.

## Behaviour

- Removes terrain in chunks within two chunks of the player, processing at most one chunk per server tick.
- Saves each non-air, non-bedrock, non-block-entity block in a column to the world save folder before clearing that column.
- Restores the current column and a short lead-ahead column as the player walks. Restoration is top-to-bottom.
- Restoration only places blocks into air, so blocks placed by the player are not replaced.
- Bedrock and block entities (including chests) are left in place.
- Creative-mode flight does not trigger restoration.
- Column files and completion markers are stored in the world's `stepworld/` directory and are retained across restarts.

## Build

Requires Java 25 and Gradle 9.9.4.

```sh
gradle build
```

The mod JAR is written to `build/libs/`.
