# Zombie Client for Minecraft 1.21.11 (Fabric)

This is source code. It has NOT been compiled or tested yet.

## Build it free on GitHub (no installs)
1. Make a new repository on github.com.
2. Upload everything in this folder (Add file > Upload files, then drag it in).
3. Check that `.github/workflows/build.yml` got uploaded. Folders starting with a dot are often skipped.
   If it is missing: Add file > Create new file, type `.github/workflows/build.yml` as the name, paste the contents.
4. Open the Actions tab, wait for "build", and download the `zombie-client` artifact.
5. Use the jar WITHOUT "sources" in its name.

If the build turns red, open it, copy the error lines and send them to Claude.

## Install
Fabric Loader 0.18.1 or newer for 1.21.11, plus Fabric API for 1.21.11. Put both jars in `mods`.

## Keys
Z menu, C zoom, B save waypoint (Shift+B removes the last), V snap look.

## Colors and see-through
Open the menu > Customize: "UI color", "Menu background", "See-through".
