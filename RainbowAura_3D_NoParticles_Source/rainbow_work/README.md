# Rainbow Aura - Forge 1.20.1

This source project replaces the old server-side dust-particle aura with client-side 3D line rendering. It does not spawn Minecraft particles.

## Controls
- `R`: Toggle the aura.
- `G`: Trigger Aura Burst (100-tick cooldown).

## Multiplayer
The server broadcasts aura state to players tracking the player, and sends the current state when another player starts tracking them. Each client renders the visible aura locally. All players who want to see the effect need the mod installed.

## Visual
The aura is drawn as blue/cyan 3D geometry: layered rotating rings, radial rune-like marks, and tilted rings around the player's torso. Burst adds expanding rings. These are line-rendered geometry, not particles.

## Build
Use Java 17 and Gradle with ForgeGradle. Run `gradle build`; the mod jar will be in `build/libs/`.
