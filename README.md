# GodBridge (Minecraft 1.8.9, Forge)

Client-side automation of the classic **straight** godbridge: walk backwards with S + D (or S + A) at a 45° stance, place on the front face of the last block, never sneak while bridging, jump every 7–8 placed blocks.

For single-player and servers that **permit** automation. Most public servers ban it. No anti-cheat evasion is included.

## Features
- Straight bridge in all four directions; yaw derived from the movement vector
- DRAG, TIMED and HOLD click scheduling; every placement is ray-traced first
- Pre-start lane alignment (sneaks sideways; this is the only planned sneak)
- Jump cycle counted from placed blocks only
- Stops on drift, server rejection, empty inventory, fall, death, menus, disconnect
- HUD, keybinds, config file and in-game `/gb` command

## Usage
1. Hold full blocks and stand on the last block, near its edge but not past it, with no sideways momentum.
2. Look where you want the bridge to go and press **G**.

## Controls (rebindable in Options → Controls)
| Key | Action |
|---|---|
| G | Toggle |
| H | Click mode |
| J | Direction: AUTO / NORTH / EAST / SOUTH / WEST |
| K | Automatic camera |
| L | HUD |

## Configuration
`config/godbridge.cfg`, or in game: `/gb` (list), `/gb movement SA`, `/gb jumpInterval 7`, `/gb reload`.

Defaults: mode TIMED, movement SD, pitch 75, autoPitch true (65–82), timedCps 6 (4–10), dragCps 15 (8–25), jumpInterval 8, autoCamera true, driftDetection true, autoHotbar false, verifyTicks 20.

The 45° movement angle is not a setting: any other value makes the bridge drift.

## Build
**GitHub Actions (nothing to install):** upload the project to a repository, open *Actions*, wait for *Run Gradle Build*, download the `mod-jar` artifact.

**Local:** JDK 17 to run Gradle (Java 8 toolchain is fetched), then `./gradlew build`. The jar is in `build/libs/`.

## Installation
Install Forge 1.8.9 (11.15.1.2318), put `godbridge-1.0.0.jar` into `.minecraft/mods`.

## Compatibility
Minecraft 1.8.9, Forge 11.15.1.2318, MCP stable_22, Java 8. Based on nea89o/Forge1.8.9Template (Gradle Kotlin DSL, so the build files are `*.gradle.kts`).

## Known limitations
- A fixed 75° pitch is not enough: the hit window (about 0.19 blocks) is narrower than one tick of walking (about 0.22). `autoPitch` corrects the pitch when needed. With it off, expect falls.
- HOLD does not physically hold right click. Vanilla's 4-tick retry wastes cooldown on misses and falls within a few blocks, so the mod applies the same 4-tick cooldown only to valid clicks.
- CPS is an upper limit. Packets are sent only for valid placements (about 4–5 per second), so the server sees similar traffic in all modes. Below 5 CPS the bridge cannot keep up.
- DRAG does not reproduce physical drag clicking.
- Drift is detected, not corrected, while bridging.
- 1.8.9 has no placement acknowledgement; rejection is detected when a block reverts to air.
- High latency, knockback or server anti-cheat can stop or drop the player.

## Testing status
Checked outside the game: movement vectors, click scheduler, jump counter, and a simplified physics model of the placement loop. **Not yet tested in Minecraft.**
