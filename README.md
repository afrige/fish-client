# 🐟 Fish Client

### Swim Faster. Play Better.

**Fish Client** is a custom Minecraft client built for Fabric 1.21.11, focused on performance, customization, visual enhancements, and a beautifully designed user interface.

Featuring a custom ClickGUI, configurable HUD, visual modules, and the Fish Boost performance engine.

---

## 🌊 Features

### 🎨 Custom Interface
- Custom Fish Client main menu.
- Animated loading screen.
- Modern dark ocean-inspired theme.
- Custom ClickGUI.
- Smooth animations and transitions.
- Configurable interface colors.

### ⚙️ ClickGUI
- Right Shift to open and close.
- Organized module categories.
- Search functionality.
- Customizable module settings.
- Configurable keybinds.
- Persistent configurations.

### 📊 HUD & Overlays
- FPS counter.
- CPS counter.
- Ping display.
- Coordinates.
- Keystrokes.
- Armor HUD.
- Active module list.
- Customizable HUD positioning.

### 👁️ Visual Modules
- Custom nametags.
- Hitbox visualization.
- Entity ESP.
- Custom crosshair.
- Target HUD.
- Distance display.
- Custom rendering colors.

### 🚀 Fish Boost

A dedicated performance optimization system.

- Performance presets.
- FPS monitoring.
- Frame-time monitoring.
- Memory monitoring.
- Particle controls.
- Rendering optimizations.
- Configurable visual effects.
- Performance dashboard.

Available presets:

| Preset | Description |
|---|---|
| Quality | Prioritizes visual quality |
| Balanced | Balances quality and performance |
| Performance | Reduces expensive visual effects |
| Max FPS | Prioritizes performance |

### 💾 Configuration
- Automatic configuration saving.
- Multiple configuration profiles.
- Custom themes.
- Persistent module settings.
- HUD layout saving.

---

## 🖥️ Compatibility

| Component | Version |
|---|---|
| Minecraft | 1.21.11 |
| Mod Loader | Fabric |
| Language | Java |
| Build System | Gradle |

---

## 📥 Installation

1. Download the latest Fish Client release.
2. Make sure Minecraft 1.21.11 and Fabric are installed.
3. Place the Fish Client `.jar` file inside your Minecraft `mods` folder.
4. Launch Minecraft using your Fabric installation.
5. Press **Right Shift** to open the ClickGUI.

**Important:** Install any required Fabric API dependencies listed in the release notes.

---

## 🛠️ Building From Source

Clone the repository:

```bash
git clone https://github.com/YOUR_USERNAME/FishClient.git
```

Enter the project directory:

```bash
cd FishClient
```

Build using Gradle:

**Windows:**
```powershell
.\gradlew.bat build
```

**Linux/macOS:**
```bash
./gradlew build
```

The compiled JAR will be generated in:

```text
build/libs/
```

---

## 📂 Project Structure

```text
FishClient/
├── src/
│   └── main/
│       ├── java/
│       │   └── fish/client/
│       │       ├── core/
│       │       ├── modules/
│       │       ├── gui/
│       │       ├── hud/
│       │       ├── rendering/
│       │       ├── performance/
│       │       ├── config/
│       │       └── notifications/
│       └── resources/
│           ├── fabric.mod.json
│           └── assets/
│               └── fishclient/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── README.md
```

---

## 🗺️ Roadmap

- [x] Initial project creation
- [ ] Custom Fish Client branding
- [ ] Custom loading screen
- [ ] Custom main menu
- [ ] ClickGUI
- [ ] Module system
- [ ] HUD editor
- [ ] FPS and CPS overlays
- [ ] Custom nametags
- [ ] Hitbox renderer
- [ ] Fish Boost performance engine
- [ ] Discord Rich Presence
- [ ] Configuration profiles
- [ ] Performance testing
- [ ] Stable release

---

## 🎮 Controls

| Key | Action |
|---|---|
| Right Shift | Open / Close ClickGUI |

Additional keybinds can be configured through the ClickGUI.

---

## 🐟 Fish Client Philosophy

Fish Client is built around three principles:

**Performance.** Keep gameplay responsive and minimize unnecessary overhead.

**Customization.** Give players control over their interface and visual experience.

**Design.** Deliver a consistent, polished Minecraft client experience.

---

## 📜 Disclaimer

Fish Client is an independent Minecraft modification.

It is not affiliated with, endorsed by, or associated with Mojang Studios or Microsoft.

Use responsibly and respect individual server rules.

---

<div align="center">

# 🐟 FISH CLIENT

**SWIM FASTER. PLAY BETTER.**

Made with dedication.

</div>
