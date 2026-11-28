# Build Instructions - Fish Client 2.4.1

## Requirements
- Windows PowerShell / Command Prompt
- JDK 25 for Gradle/Fabric Loom 1.19 (project compiles for Java 21 target)
- Internet access for Gradle dependencies on first build

## Build
```powershell
cd "C:\Users\Lenovo\Documents\Default Project\fish-client-2.4.1"
.\gradlew.bat build
```

## Output
- `build\libs\fish-client-2.4.1.jar`
- `build\libs\fish-client-2.4.1-sources.jar`

## Tests
```powershell
.\gradlew.bat test
```

## Notes
- V1 source was preserved in `fish-client-v1/` and not overwritten.
- Discord RPC connects automatically; change Application ID or text in ClickGUI > Misc > Discord RPC.
- Fish Boost never edits JVM args or third-party mod files.


