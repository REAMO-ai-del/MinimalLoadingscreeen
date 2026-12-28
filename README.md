# MinimalLoadingScreen (Fabric, Minecraft 1.21.11, client only)

**Status: not yet compiled or run in Minecraft.** Build it and run the test below before relying on it.

## Get the jar without installing anything (GitHub)
1. Create a new repository on github.com.
2. Upload the **contents** of this folder, including the hidden `.github` folder.
   If the web upload skips it, use "Add file > Create new file", name it
   `.github/workflows/build.yml` and paste that file in.
3. Open the **Actions** tab and wait for "Build and test".
4. Download **MinimalLoadingScreen-jar** and **test-screenshots-and-logs** from the run page.

A red run means something needs fixing. Copy the error from the log.

## Or build on your computer
Install JDK 21, then run `./gradlew build -x runClientGameTest` (Windows: `gradlew.bat ...`).
The jar is `build/libs/minimalloadingscreen-1.0.0.jar` (not the `-sources` one).
`./gradlew runClientGameTest` starts the game and runs the automated test.

## Install
1. Install Fabric Loader for 1.21.11 (https://fabricmc.net/use).
2. Put Fabric API for 1.21.11 and the mod jar in your `.minecraft/mods` folder.

## Config: `config/minimalloadingscreen.properties`
`enabled`, `progressBar`, `backgroundInteraction`, `barHeight`, `startColor`, `endColor`, `trackColor`.
Restart after editing.

## Behaviour and limits
| Situation | Background | Bar |
|---|---|---|
| First startup | Black: no menu exists yet | Real reload progress |
| Resource reload (F3+T, resource packs) | Live screen or world | Real reload progress |
| World loading | Still picture of the previous screen | Real chunk progress when exposed, otherwise a sliding segment |
| Saving, disconnecting, connecting, reconfiguring | Still picture of the previous screen | Sliding segment (no percentage exists) |

* Clicks pass through only during an in-game reload with no world open, on the title
  screen and a few options screens. Keyboard input is left as vanilla.
* World and server loading never accept clicks on the old screen. Cancel and Disconnect still work.
* Loading text and the chunk map are hidden, and so is the narrator's loading percentage.
* Toasts, the server resource pack prompt and error screens are unchanged.

## Manual checks still needed
Join and leave a multiplayer server, cancel a connection, accept a server resource pack,
use a nether portal, click title buttons during a resource pack reload, and try other
mods that change loading screens.
