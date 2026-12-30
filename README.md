# Giveaway Manager (Fabric 26.3)

A client-side Minecraft giveaway organizer with a configurable keybind and a layered, voxel-inspired menu.

## Features

- Open the menu with **Right Shift** by default. Rebind it under **Options → Controls → Key Binds → Giveaway Manager**.
- Edit giveaway title, prize, description, and host.
- Add entrants by Minecraft username; duplicate names are ignored.
- Remove the most recently added entrant or clear the entrant list.
- Randomly select a winner from the locally recorded entrants.
- Copy a formatted giveaway announcement to your clipboard.
- Automatically save details and entrants to `.minecraft/config/giveaway-manager.json`.

## Build

Requirements: Java 25 and Gradle 9.6+.

From the repository folder:

```sh
gradle build
```

The mod JAR will be in `build/libs/`.

Install the JAR together with Fabric Loader 0.19.5+ and Fabric API 0.161.0+26.3 in a Minecraft 26.3 client.

## DonutSMP compatibility and limits

This is a **client-side organizer**, not a server plugin or a DonutSMP integration. It does not send commands, create server-side giveaways, read the server's full player list, or verify who entered. Add entrants that you have independently confirmed, then use the copied announcement in chat if appropriate. The winner draw is local to your client and is not an official server result.

The menu uses layered voxel-style panels for a 3D-inspired appearance; it does not add a new 3D world object.
