# Fish Client Changelog

## 2.4.1 - 2026-11-28
- Bumped version to 2.4.1 and refreshed build artifacts.
- Remade Discord RPC module section around Application ID 1575962689144881403 with clearer labels and 2.4.1 branding.
- Kept Discord RPC automatic, non-blocking, and client-side only.


## 2.0.0
- Bumped mod version/branding to Fish Client 2.0.0 for Minecraft Fabric 1.21.11.
- Audited V1 codebase and preserved existing module/config/HUD architecture.
- Added automatic Discord Rich Presence module (enabled by default) with configurable Application ID, images, details/state, elapsed time, a Visit website button, and safe background IPC handling.
- Improved Fish Boost dashboard with current preset/action visibility and preserved optimization reporting/undo.
- Hardened config persistence with automatic `.bak` backups before atomic writes and existing corrupt-file recovery.
- Updated title/loading branding to Fish Client 2.0.0.
- Improved ClickGUI branding/footer and retained existing module/settings/keybind/HUD/profile systems.
- Added documentation: V1 feature audit, changelog, build instructions.

## Notes
- Discord RPC is automatic and enabled by default, but still best-effort; if Discord/local IPC is unavailable, the game continues normally.
- Fish Boost changes real vanilla options only and never modifies JVM arguments or third-party mod files.
## 2.3.1
- Fixed startup crash: removed duplicate `Speed` module registration.
- Revamped Discord RPC: robust Windows/Unix IPC framing, handshake/error handling, status feedback, app ID `1575962689144881403`.
- Removed emote wheel/keybind.
- Added liquid-glass HUD panel style and new HUD elements: Player Info, Server Info, Potions, Speed.
- Removed unused/duplicate texture assets to reduce jar size.
## 2.4.0
- Added 40+ real client features/modules and HUD elements.
- New HUD: Session Time, Chunk Coords, Light Level, Dimension, Health, Hunger, XP, Player Count, Held Item, Offhand, Max FPS, Rotation, Real Time, Java Memory, Facing, Day Counter, Entity Count, Inventory, Hand Durability, Server IP, Nether Coords, World Time, Saturation, Armor Points, Yaw, Pitch, Simple FPS.
- New modules: Auto Jump, Safe Walk, Auto Respawn, Auto Tool, Auto Walk, Anti AFK, No Weather, No Fog, No Pumpkin, No Fire Overlay, No Portal Overlay, No Boss Bar, No Scoreboard, No Vignette, Auto Reconnect setting module, No Menu Background, Auto GG, Chat Timestamps, Copy Coords, Send Coords, Low Fire, Ping Alert, Low Health Warn, Death Screenshot.
- Discord RPC kept (app ID 1575962689144881403) with robust IPC; liquid glass HUD and no-emote-wheel changes retained.
