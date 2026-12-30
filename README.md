# Kill Effects

**100 client-side elimination animations for Minecraft 1.7.10.** Preview a lightning strike, a portal or a rising phoenix, then equip one to play at the last known position of a player you eliminate. Only you see the effect. No server plugin or installation is required.

[Installation](#installation) · [Effect gallery](#effect-gallery) · [Controls](#controls) · [Kill detection](#kill-detection) · [Build from source](#build-from-source)

![The Kill Effects browser showing the Legendary and Cinematic collection and an Eternal Phoenix preview](docs/browser.png)

## Installation

| Requirement | Version |
| --- | --- |
| Minecraft Java Edition | 1.7.10 |
| Forge | 10.13.4.1614 |
| Java runtime | 8 |
| Graphics | Legacy OpenGL with support for 4096 × 4096 textures |

1. Get `KillEffects-1.1.0.jar` from [GitHub Releases](https://github.com/Frostyrr/killeffects-mod/releases) if available, or [build it locally](#build-from-source).
2. Close Minecraft and place the JAR in your Forge profile’s `mods` folder. For the default Windows profile, use `%APPDATA%\.minecraft\mods`. Remove any older copy of Kill Effects first.
3. Launch Forge 1.7.10, enter a world and press <kbd>K</kbd>.
4. Click a card to preview the animation, then click **Equip**. You can try every effect without a kill.

## Effect gallery

The gallery follows the in-game catalog from left to right, ten effects per row. [Open the full-size gallery](docs/effects.png) to inspect individual frames.

<details>
<summary>Show all 100 effects</summary>

![One rendered frame from each of the 100 animations, ordered from Smoke to Absolute Zero](docs/effects.png)

</details>

| Category | Count | Highlights |
| --- | ---: | --- |
| Standard | 8 | Lightning, Firework, Soul |
| Elemental | 12 | Frostbite, Tornado, Meteor Shower |
| Arcane | 12 | Mystic Portal, Enchanted Chains, Ancient Summoning |
| Dark & Void | 12 | Black Hole, Crimson Eclipse, Nether Rift |
| Combat & Anime | 12 | Dragon Slash, Thousand Blades, Divine Katana |
| Celestial & Divine | 12 | Celestial Wings, Supernova, Moonlight Ritual |
| Nature & Spirit | 10 | Cherry Blossom, Butterfly Release, Ancient Tree |
| Technology & Glitch | 10 | Data Extraction, Neon Pulse, System Error |
| Legendary & Cinematic | 12 | Time Freeze, Eternal Phoenix, Absolute Zero |

## Controls

| Action | How |
| --- | --- |
| Open the browser | Press <kbd>K</kbd> in a world. Change the binding under **Controls → Cosmetics**. |
| Find an effect | Search within a category or choose **Overview** to search all 100. Use the mouse wheel or arrows to change pages. |
| Preview | Click a card. The preview loops automatically. **Replay** starts over and **Stop** clears it. |
| Change the active effect | Click **Equip**. Choose **None** to clear your selection. |
| Temporarily disable effects | Use the **On/Off** switch to keep your selection for later. |
| Adjust a setting | Left-click to cycle forward or right-click to cycle backward. |

Settings are saved in `config/killeffects.cfg`. You can adjust duration, scale, quality, intensity, sound and the number of simultaneous effects. The preview has its own scale and three backgrounds.

**For slower hardware**, turn on **Performance mode**. It sets quality to Low and caps simultaneous effects at two. The 4096 × 4096 texture atlas still uses approximately 64 MiB of uncompressed graphics memory.

## Kill detection

Version 1.1.0 works with chat disabled. It listens for your local Forge melee attack, then watches the exact player entity you attacked most recently. It never reads the kill feed or sends custom packets.

- **With a personal kill score**, the mod looks for an increase in your existing score on a `playerKillCount`, `playerKills` or `kills` objective within 2.5 seconds of a swing. The target must also show damage or death. The scoreboard must expose an actual score under your player name.
- **Without a recognized score**, the target must reach zero health or begin its death animation within 550 ms of a swing. The mod skips this inference if it sees a third player swinging within five blocks of the target.

A player disappearing, teleporting or taking damage alone never triggers playback. Switching targets replaces the previous candidate. The mod suppresses repeated playback on the same entity for 1.8 seconds and clears combat state when the world or local player changes.

> [!NOTE]
> Minecraft 1.7.10 does not reliably identify the killer in remote death updates. This method estimates melee kills. Assists or environmental deaths can be misattributed. Ranged kills, delayed void deaths and servers that replace death with a teleport or respawn may produce no effect.

If **K** opens the browser and previews work, check that an effect is equipped and the switch is **On**. Test a direct melee elimination in a duel. A server that hides both the death signal and kill score cannot reliably support this detector.

## Build from source

The tested Windows build uses **PowerShell 7** and **JDK 25** with `--release 8`. The resulting mod runs on Java 8. Make sure `java`, `javac` and `jar` are on your PATH and that Minecraft 1.7.10 is installed locally.

From the repository root, run the following command.

```powershell
./build.ps1
```

The first build runs [prepare.ps1](prepare.ps1) automatically for a default installation. If your client JAR is elsewhere, specify its location before building.

```powershell
./prepare.ps1 -Client 'D:\Minecraft\versions\1.7.10\1.7.10.jar'
./build.ps1
```

The output is `KillEffects-1.1.0.jar` in the repository root. Preparation downloads Forge, SpecialSource and LWJGL 2, then maps the local compile dependencies to Forge’s production SRG names. Only the mod classes and resources go into the release JAR. Keep the mapped Minecraft client and build dependencies local.

<details>
<summary>Alternative Gradle build and asset generation</summary>

After running `prepare.ps1`, use Gradle 4.10.3 with JDK 8 and run `gradle clean jar`. The Gradle output goes to `build/libs/`.

The repository includes the generated PNG atlas and OGG sounds. To regenerate them, run [atlas.py](atlas.py) and [effects.py](effects.py) with Python, NumPy, Pillow and an FFmpeg build with libvorbis on PATH.

</details>

## Tests

After building, run the Windows test suite with JDK 25 and an OpenGL-capable desktop.

```powershell
./tests/run.ps1
```

- [Logic](tests/Logic.java) checks catalog counts, navigation, search, saved settings, attribution, duplicate suppression and animation cleanup.
- [Frames](tests/Frames.java) renders 19 timestamps per effect in LWJGL, checks for visible and distinct output and OpenGL errors, and writes `Frames.png`.
- [Probe](tests/Probe.java) is a separate Forge integration test. It opens the GUI, creates a local test world, simulates both a direct melee death and a personal score increase without chat and shuts down the client. Run it only in a disposable game profile. It is excluded from the release JAR and the standalone test runner.

The standalone suite and a local Forge test passed on an RTX 5050 Laptop GPU. Public PvP servers, shader combinations and low-end hardware remain untested.

## Source guide

| Area | Files |
| --- | --- |
| Forge initialization and events | [KillEffects](src/main/java/com/killeffects/KillEffects.java), [Client](src/main/java/com/killeffects/Client.java) |
| Combat detection and active animations | [Attribution](src/main/java/com/killeffects/Attribution.java), [Pool](src/main/java/com/killeffects/Pool.java) |
| Effect definitions and timelines | [Catalog](src/main/java/com/killeffects/Catalog.java), [Scenes](src/main/java/com/killeffects/Scenes.java) |
| Geometry, sprites and animated models | [Canvas](src/main/java/com/killeffects/Canvas.java), [Motifs](src/main/java/com/killeffects/Motifs.java) |
| Interface and preferences | [Browser](src/main/java/com/killeffects/Browser.java), [Library](src/main/java/com/killeffects/Library.java), [Settings](src/main/java/com/killeffects/Settings.java) |
