# Cairn

Base-hunting utility client for **Minecraft 1.21.11** (Fabric, Java 21).

![GUI](docs/gui.png)

## Modules
| Module | What it does |
|---|---|
| SusChunk | Boxes chunks that look player-built |
| StashScan | Storage ESP that only shows dense stashes |
| NewChunks | Marks freshly generated chunks (liquid heuristic) |
| Fullbright | Full brightness |
| Nametags | Always-on player names |
| Freecam (F7) | Detached flying camera |
| FreeLook (F8) | Look around without turning |
| TrailLog | Logs your position to `cairn-trail.csv` |

**Right Shift** opens the menu. Click = toggle, right-click = settings, middle-click = bind a key.
Settings, binds and on/off state are saved to `config/cairn.json`.

## Get the jar (GitHub does the build)
1. Create a new repo on GitHub and push this folder to `main`.
2. Open the **Actions** tab. The `build` workflow runs on every push; download the `cairn-client` artifact.
3. For a proper release: `git tag v0.1.0 && git push --tags` — the jar is attached to a GitHub Release.

If the Actions run fails, open the failed step: the compiler error shows the exact line. Minecraft's internals change
between builds, so the first run may need small fixes (see "Version-fragile spots").

## Install
Fabric Loader 0.18.4+, Fabric API for 1.21.11, then drop `cairn-client-*.jar` into `.minecraft/mods`.

## Build locally
Install Gradle 9.2+ and JDK 21, then:
```
gradle build
```
The jar lands in `build/libs/`. (Or run `gradle wrapper` once to create `./gradlew`.)

## Add a module
Extend `cairn.core.Module`, add settings with `add(Setting.num(...))`, register it in `ModuleManager.init()`
and add a `key.cairn.<name>` line to `lang/en_us.json`.

## Version-fragile spots
- `util/Esp.java` — through-walls render layer, camera position getter
- `gui/ClickGui.java` — mouse/key event signatures
- `mixin/KeyboardInputMixin`, `CameraMixin`, `EntityRendererMixin`

## Use
Cairn is a client-side utility for servers that allow it (anarchy servers such as 2b2t do). On servers with rules against modified clients, don't use it.
