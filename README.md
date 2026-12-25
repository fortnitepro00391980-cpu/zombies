# Blur Client — Fabric 1.21.11

This is a **source project**, not a prebuilt JAR. It targets Minecraft 1.21.11,
Fabric Loader 0.18.1+, and Java 21.

## Build
1. Install Java 21.
2. Install Gradle 9.x (or add a Gradle wrapper).
3. From this folder run `gradle build`.
4. The mod JAR will be in `build/libs/Blur-Client-1.0.0.jar`.
5. Put that JAR in your Minecraft `mods` folder with Fabric API installed.

Open the GUI with **Right Shift**.

## Included
The Combat tab lists all eleven requested module names. The module registry and
GUI toggles are implemented. `Fast Place` currently clears the vanilla item-use
cooldown while enabled.

## Important implementation status
The remaining combat automation modules are **not yet implemented** in this
baseline. Their names and toggles are present, but AutoCrystal, Crystal Aura,
Auto Hit Crystal, Anchor Macro, Auto Totem, Legit Retotem, Hover Totem,
Auto Double Hand, Hole ESP, and City ESP do not yet perform their advertised
game actions/overlays. This project is not represented as a finished,
fully-working PvP client. It needs additional implementation and in-game testing.
