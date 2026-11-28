# Fish Client

**Fish Client** is a fully custom, client-side Fabric mod for **Minecraft Java Edition 1.21.11** (Java 21).  
It focuses on a polished liquid-glass UI, useful HUD elements, visual/QoL modules, cosmetics, and safe performance tooling.

> Not affiliated with Mojang or Microsoft.

## Highlights

- **Fully custom UI** - revamped main menu, loading screen, ClickGUI, HUD editor, and liquid-glass HUD styling.
- **Discord Rich Presence** - automatic, optional, non-blocking JS/Node RPC bridge (default app ID `1575962689144881403`).
- **Lots of modules** - render, HUD, movement, player, world, misc, and visual PvP info modules.
- **3D cosmetics** - visual-only cosmetic rendering.
- **Fish Boost** - real vanilla-option performance dashboard/presets (no JVM arg edits, no third-party mod file edits).
- **Safe by design** - no packet manipulation, no combat automation, no server bypass, no anti-cheat evasion.

## Current Version

- **Mod version:** `2.4.1`
- **Minecraft:** `1.21.11`
- **Fabric Loader:** `>=0.20.1`
- **Java:** `21+`

## Features

### HUD / Visual
- Liquid-glass HUD panels, draggable HUD editor, scalable elements.
- HUDs: FPS/FPS text/max/frame time, CPS, combo/reach, coordinates/chunk/nether, facing/rotation/yaw/pitch, biome/dimension/light, time/day/session/real time, health/hunger/saturation/armor/XP, inventory/held/offhand/durability, player/server/entity info, target HUDs, keystrokes, Spotify, compass, CPU/GC/memory/Java/OS/connection/uptime, and more.

### Combat / PvP (informational/visual only)
- Custom Crosshair, Target Highlight, Attack Range ring, Entity Distance.
- Target Info, Target Info HUD, Combo Counter, Hit Sound, Hit Color (visual hook).
- **No** kill aura, aim assist, auto clicker, reach/velocity modification, packet combat, or bypasses.

### Player / Movement / World / Misc
- Zoom, No Hurt Cam, Auto Respawn, Auto Tool, Auto Walk, Auto Eat, Auto Dismount, Edge Sneak, Fast Place (client-side delay), Auto Swing (visual).
- Auto Jump, Toggle Sprint/Sneak, Safe Walk (currently safe no-op pending 1.21.11 mapping), Movement Info.
- Weather/cloud/time controls, No Weather/Fog/Pumpkin/Fire/Portal/Boss/Scoreboard/Vignette hooks (some mapping-sensitive hooks are safe no-ops), No Background.
- Auto GG, chat utilities, coords copy/send, quick message/command, copy FPS/seed, screenshot/death coords helpers, pack reload, window title, panic, Auto Quit safety.

### Discord RPC
- Configurable in **ClickGUI > MISC > Discord RPC**.
- Uses app ID `1575962689144881403` by default.
- Runs through a Node.js bridge script extracted to `config/fishclient/discord-rpc.js`.
- If Node.js or Discord IPC is unavailable, it fails gracefully and does not affect gameplay.

## Install

1. Install **Minecraft 1.21.11** with **Fabric Loader 0.20.1+**.
2. Install **Fabric API**.
3. Put `fish-client-2.4.1.jar` in your mods folder.
4. Launch Minecraft.
5. Open ClickGUI with **Right Shift** (default).

## Build from Source

### Requirements
- JDK 21+ (JDK 25 works with current Gradle/Loom setup in this repo)
- Internet access for first Gradle dependency download

### Build
```powershell
.\gradlew.bat build
```

### Output
- `build/libs/fish-client-2.4.1.jar`
- `build/libs/fish-client-2.4.1-sources.jar`

## Development Notes

- Main mod source: `src/main/java/fish/client`
- Mixins: `src/main/resources/fishclient.mixins.json`
- Discord RPC JS bridge: `src/main/resources/assets/fishclient/discord-rpc.js`
- Do not commit `build/`, `.gradle/`, IDE files, or run artifacts (see `.gitignore`).

## Safety / Scope

Fish Client is intended for **legit client-side features**: UI, HUD, visuals, cosmetics, and convenience.  
It intentionally does **not** include cheats that manipulate packets, automate combat, bypass servers, or evade anti-cheats.

## License

MIT (see [LICENSE](LICENSE)).
