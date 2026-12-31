# AutoWorker

Client-side Fabric mod for Minecraft Java Edition **1.21.11**.

## Features in this development build

- Open the GUI with **O**.
- Mark two opposite corners using a wooden axe: left-click for the first corner and right-click for the second.
- Enter a block registry ID, for example `minecraft:stone`.
- Toggle automatic mining and optional player-hitbox avoidance in the GUI.
- Search for matching blocks inside the selected cuboid and steer toward targets that are outside normal mining reach.
- Select a suitable tool from the inventory based on block destroy speed and correct-tool status.
- When a hostile monster comes close, pause mining and attempt a basic close-range response.
- Automatically use food from the inventory when the hunger level is below 18.
- Save the block ID and GUI toggles in `.minecraft/config/autoworker.properties`.

## Important limitations

This is an experimental client-side mod, not a fully reliable autonomous pathfinding bot. Movement toward a target currently uses direct steering and a simple jump-on-collision behavior; it is **not** a full A* pathfinder and can get stuck behind terrain, fail to cross gaps, or approach unsafe areas. Player avoidance currently rejects targets whose straight corridor intersects another player's hitbox; it does not calculate a safe route around players. Combat is basic and may not reliably defeat mobs. Test in a single-player world first.

Some multiplayer servers prohibit automation or may reject client actions. Use only where permitted.

## Build

The GitHub Actions workflow builds the mod with Java 21 and uploads the JAR as the `AutoWorker-build` artifact.
