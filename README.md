# AutoWorker

Client-side Fabric mod project targeting Minecraft Java Edition 1.21.11.

## Current implementation

- Open the in-game settings screen with **O**.
- Select two corners with a wooden axe (left-click and right-click).
- Enter a block registry ID such as `minecraft:stone`.
- Toggle mining on and off in the GUI.
- Scan the selected area near the player and mine matching blocks that are already within normal reach.
- Select a suitable mining tool from the inventory.
- Optional player-hitbox avoidance when choosing a block target.
- Automatically use food from the inventory when the hunger bar is low.
- Pause mining when a hostile mob approaches; combat is not automated.

## Current limitations

This is an early development build, not a finished autonomous worker. It does not yet pathfind or walk across the whole selected region; it only mines matching blocks already within reach. Configuration is currently session-only. Multiplayer servers may reject or restrict automated client actions.

## Build

The GitHub Actions workflow in `.github/workflows/build.yml` is intended to compile the mod with Java 21 and publish a build artifact.

Build verification is still pending.

Latest source changes include fixes for the registry identifier and block lookup APIs. Build verification is being rerun.
