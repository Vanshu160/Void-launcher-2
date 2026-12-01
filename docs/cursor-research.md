# Cursor handling: how other mobile Minecraft launchers do it

Read on 2026-12-01 from shallow clones of these public repositories. Only the approach was studied. No code was copied.

| Project | Commit | Licence |
|---|---|---|
| PojavLauncherTeam/PojavLauncher | `b12ad04` | LGPL |
| ZalithLauncher/ZalithLauncher2 | `96d726a` | GPL-3.0 |

Licence note: ZalithLauncher2 is GPL-3.0. Its approach is described here, but its code must not be copied into this
project without a licence decision.

## What each one does

**Touch to cursor, in menus (PojavLauncher, `customcontrols/mouse/InGUIEventProcessor.java`)**
- Finger down: the cursor moves to the finger. No button is pressed.
- A drag past a 5 dp still threshold presses the left button, so sliders and lists drag.
- A tap clicks on release, at the cursor.
- Long press does not right-click in menus.

**Coordinates (both projects)**
- Both convert touch to the game's pixels by the ratio between the game surface and the view. Neither adds an offset.
- PojavLauncher multiplies the touch position by `PREF_SCALE_FACTOR`. That factor is the chosen render scale, which is not
  exactly the window size, because the window size is rounded to a "display friendly" resolution with
  `Tools.getDisplayFriendlyRes`. So PojavLauncher's mapping can be slightly off whenever that rounding changes the size.
- ZalithLauncher2 maps with `GameDisplayLayout.mapToGame`: `(touch − offset) × renderSize / displaySize`. The `offset`
  covers letterboxing, where the game is shown inside black bars. It chooses a render size with the screen's own
  aspect ratio, so the bars are normally zero.

**Window size (PojavLauncher, `MinecraftGLSurface.java`, `CallbackBridge.sendUpdateWindowSize`)**
- The window size is sent to the native side explicitly, through `nativeSendScreenSize`, when the surface changes.
- This Void Launcher does not do that. Its native side takes the size from the surface on the next event-poll
  (`updateNativeWindowDimensions` in `android_window.c`, run only when `surfaceUpdated` is set). So for a short time after a
  size change, Java and the native side can disagree.

**Minecraft's GUI scale (PojavLauncher, `MCOptionUtils`)**
- PojavLauncher writes the window size into Minecraft's options (`overrideWidth`, `overrideHeight`), so Minecraft's GUI
  scale matches the surface. Void Launcher does not do this. It is a possible source of GUI-size differences, but it does
  not change where a click lands.

**Zalith's simple mouse layer (`JVMScreen.kt`)** multiplies by 0.8 before sending the position. That is a hard-coded
factor, which this project does not want. It was not copied.

## What this project already does the same way

- Touch and cursor both use one linear mapping (`GameCoordinates`): view to window, with no offset, and the cursor is drawn
  in view pixels.
- Our mapping uses the real window size, not a rounded one, so it avoids the PojavLauncher rounding error.

## What this project changed to match the references

- Menu touch-down moves the cursor and does not press (was: pressed on down).
- A menu drag presses after 16 px (was: no press on drag, so sliders did not drag).
- A menu tap clicks on release at the cursor.
- Long press right-click is removed from menus (it fired in menus before).

## Still open

- **Explicit window-size update to the native side.** PojavLauncher's approach avoids the race described above. It needs a
  change in the GLFW fork's JNI (`android_window.c`). That is a native change, so it needs a decision before it is made.
- **Verification on a device.** None of these changes has been measured on a phone.
