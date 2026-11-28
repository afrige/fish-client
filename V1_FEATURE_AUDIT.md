# Fish Client V1 Feature Audit

## Scope
- Audited source: `fish-client-source.zip` extracted to `fish-client-v1/fish-client`
- Audit date: 2026-11-27
- Target: upgrade to Fish Client 2.0.0 (Fabric 1.21.11, Java 21)

## Build / Metadata
- **Minecraft**: 1.21.11 (`gradle.properties`)
- **Fabric Loader**: 0.20.1
- **Loom**: 1.19-SNAPSHOT (`net.fabricmc.fabric-loom-remap`)
- **Mappings**: official Mojang mappings
- **Java**: 21 compile target/release
- **Fabric API**: 0.141.6+1.21.11
- **Mod ID**: `fishclient`
- **Version**: 1.0.0
- **Entrypoint**: `fish.client.core.FishClient`
- **Mixin config**: `fishclient.mixins.json`, 12 client mixins, `JAVA_21`, `defaultRequire: 1`
- **Tests**: JUnit 5 tests exist for settings, config IO, event manager, frame stats, utils.

## Architecture (V1)
- Packages: `core`, `module` (actually modules under `modules/*`), `settings`, `gui`, `hud`, `render` utilities in `gui/render` and `utils`, `config`, `notifications`, `performance`, `utils`, `mixin`.
- **Module system**: `Module` base class with enable state, settings, keybind, event listeners subscribed only while enabled. `ModuleManager` handles registration, lookup, search, serialization by config file, keybind persistence. `ModuleRegistry` central registration.
- **Settings**: Boolean/Number/Mode/Color/Keybind/Text settings; JSON serialization; visibility/onChange; dirty flag via `SettingManager`.
- **Config**: `ConfigManager` sections, atomic writes on background IO thread, autosave every 5s, corrupt file backup, bundle/profile support. Files: `config.json`, `modules.json`, `hud.json`, `keybinds.json`, `themes.json`, `performance.json`.
- **Events**: simple synchronous copy-on-write event bus; events for Tick, HudRender, WorldRender, BlockOutline, MouseClick.
- **GUI**: custom `FishScreen` base with scaled virtual coordinates and open animation. ClickGUI with sidebar categories, search, module cards, expandable settings, footer buttons for HUD Editor/Fish Boost/Profiles. Components for boolean/number/mode/color/keybind/text.
- **HUD**: `HudModule` base with anchor, offset, scale, background opacity, text color/shadow. `HudManager` renders enabled HUD elements and editor mode. `HudEditorScreen` supports drag, snap, scroll resize, right-click hide, element list, reset.
- **Performance**: `PerformanceMonitor` samples FPS/frame time/memory/CPU/GPU; `FrameStats` ring buffer; `OptimizationManager` applies vanilla option presets/recommendations with undo snapshot; `ModCompat` detects known optimization mods.
- **Notifications**: toast manager with enable/position/duration/module toggle settings.

## Existing Modules (from registry/code inspection)
### Combat
- `Custom Crosshair` - replaces vanilla crosshair via `GuiMixin`; styles, color, target highlight, size/gap/thickness, outline, cooldown bar. **Working/implemented**.
- `Target Highlight` - registered; needs confirmation in implementation, but present in registry.
- `Attack Range` - registered; visual/informational intent per README, implementation should be inspected for safety.
- `Entity Distance` - registered; informational.

### Movement
- `Toggle Sprint` - registered.
- `Toggle Sneak` - registered.
- `Movement Info` - registered.

### Render
- `Custom FOV` - mixin in GameRenderer; implemented.
- `Fullbright` - registered (LightTextureMixin exists).
- `Hitboxes` - world-render boxes/eye/look line; visual only.
- `ESP` - outline/box modes, entity filter, range; glow via EntityRendererMixin.
- `Nametags` - decorates/forces nametags via EntityRendererMixin.
- `Block Outlines` - registered (BlockOutline event/mixin support exists).
- `Trajectory` - registered.
- `Particle Controls` - ParticleEngineMixin exists.

### Player
- `Zoom` - hold key, FOV multiplier in GameRendererMixin.
- `No Hurt Cam` - GameRendererMixin hook.

### World
- `Hide Weather` / `WeatherVisibility` - WeatherEffectRendererMixin exists.
- `Hide Clouds` / `CloudVisibility` - CloudRendererMixin exists.
- `Time Changer` - ClientLevelDataMixin exists; client-side only.

### Misc
- `Theme` - settings-only module applying ThemeManager; persisted in themes config.
- `Notifications` - module exists.

### Performance
- `Fish Boost` - settings-only module, opens dashboard from ClickGUI footer; preserve render distance option.
- `Background FPS Limit` - FramerateLimitTrackerMixin exists.

### HUD Elements
- Watermark, FPS, Ping, Memory, Coordinates, Direction, Biome, Clock, Speed, Active Modules, Keystrokes, CPS, Armor, Durability, Status Effects, Target HUD. All registered.

## Mixins (V1)
- `ClientLevelDataMixin` - time changer support.
- `CloudRendererMixin` - cloud visibility.
- `EntityRendererMixin` - ESP glow outline + nametag decoration/force show.
- `FramerateLimitTrackerMixin` - background FPS limit.
- `GameRendererMixin` - frame sampling, FOV/custom FOV/zoom, hurt cam.
- `GuiMixin` - custom crosshair render replacement.
- `LightTextureMixin` - fullbright.
- `LoadingOverlayMixin` - custom loading screen branding/progress bar.
- `MouseHandlerMixin` - likely zoom/mouse/CPS hooks; needs inspection.
- `ParticleEngineMixin` - particle controls.
- `TitleScreenMixin` - custom background/logo and Fish Client button; preserves vanilla buttons.
- `WeatherEffectRendererMixin` - hide weather.

## Key Observations / Risks
1. **Version target mismatch in request**: prompt asks for Fabric 1.21.11; V1 already targets 1.21.11. Keep compatible.
2. **Architecture mostly good**: modular, but packages/naming can be normalized and docs/changelog added; avoid disruptive moves that break imports unnecessarily.
3. **ClickGUI/HUD**: functional but can be polished for 2.0 visual identity (electric cyan/ocean blue, clearer module cards, keybind display, responsive behavior). Need to preserve usability.
4. **Fish Boost**: already strong; add explicit "Current preset" display, enabled optimization options summary, and avoid overclaiming.
5. **Discord RPC**: not present in V1. Must be optional, non-blocking, configurable, graceful when unavailable. Needs careful dependency choice compatible with Java 21/Fabric; avoid bundling secrets.
6. **Config/profiles**: profiles/export/import exist; need backup support and stronger invalid-config recovery where missing.
7. **Main menu/loading**: present but can be refined with Fish Client 2.0 branding/version.
8. **Commands**: prompt says "only implement commands that are genuinely useful and supported"; V1 has no obvious command system; can add minimal `/fishclient` or skip if not justified.
9. **Potential duplicate/unnecessary work**: do not replace working systems wholesale. Improve incrementally.
10. **Testing limitation**: local environment may not have JDK 25/Gradle setup matching Loom 1.19; still must attempt compile/tests and report accurately.

## Planned Upgrade Strategy
- Keep V1 backup untouched (`fish-client-v1`).
- Work in `fish-client-2.0.0` copy.
- Bump version to 2.0.0 and update branding/metadata/docs.
- Audit/refine modules and settings for safety (no packet/combat automation).
- Improve ClickGUI/HUD visuals and responsiveness.
- Extend Fish Boost dashboard and preset reporting.
- Add optional Discord RPC manager with safe background thread and settings.
- Harden config save/load/backup/profile flows.
- Refine title/loading screens.
- Add/update tests and build/changelog/docs.
