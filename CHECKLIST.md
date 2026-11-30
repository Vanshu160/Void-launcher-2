# Void Launcher development checklist

## Milestone 0.1.0 - Foundation (complete)
- [x] Gradle skeleton, CI APK build, theme, navigation, Home screen
- [x] License: GPL-3.0 (`LICENSE`) and third-party notices (`THIRD_PARTY.md`)

## Milestone 0.2.0 - Version manager (complete)
- [x] Mojang version manifest, offline cache, release and snapshot filters

## Milestone 0.3.0 - Landscape UI overhaul (complete)
- [x] Landscape layout, animated backdrop, top tabs, Settings tabs

## Milestone 0.4.0 - Mods (Fabric via Modrinth)
- [x] Search Modrinth for Fabric mods matching the selected version
- [x] Install with SHA-1 check and required dependencies (one level)
- [x] Per-version mods folder, installed list, remove
- [x] Selected version shared between Versions, Home and Mods
- [x] CI build passes
- [ ] Verified on a phone
- [ ] Fabric loader install (needs the engine milestone)

## Milestone 0.5.0 - Game files download (complete)
- [x] Version metadata, client jar, libraries and assets downloaded with SHA-1 checks
- [x] Existing valid files are skipped, so an interrupted download can resume
- [x] Downloads screen with progress, cancel and error messages
- [x] CI build passes
- [x] Verified on a phone (Minecraft 1.21.11 downloaded)

## Milestone 0.6.0 - Java runtime (complete)
- [x] Runtime chosen from the version's required Java major (8, 17, 21, 25)
- [x] Archives checked with RSA-4096 signatures before unpacking
- [x] Java 21 downloaded and ready on device
- [ ] Runtime license verified (blocks public release)
- [ ] unpack200 step and libawt dummy (needed before the game can run fully)

## Milestone 0.7.0 - Native engine (complete in code)
- [x] 0.7.0a: NDK 29 and CMake 3.22.1 build a native library in CI
- [x] 0.7.0b: mojoexec built from a pinned commit in CI
- [x] 0.7.0c: launcher hooks (mojort) built from the pinned PojavLauncher fork in CI
- [ ] 0.7.0d: GLFW (window)
- [ ] 0.7.0e: MojoSDL
- [ ] 0.7.0f: native LWJGL libraries extracted from the game's natives

## Milestone 0.8.0 - First launch attempt (in progress)
- [x] JNI bridge classes and a minimal launcher (GameLauncher) written
- [x] "Start game (first test)" button on the Downloads screen
- [ ] CI build passes
- [ ] First run on a phone: JVM starts (result to be recorded)
- [ ] Minecraft main menu appears (needs GLFW, natives and touch input)

## Later milestones
- [ ] Settings saved between launches
- [ ] Microsoft login
- [ ] Engine API contracts
- [ ] Touch controls
- [ ] Logs and diagnostics

## Milestone 0.7.0d - GLFW and MojoSDL build (in progress)
- [x] Pinned MojoLauncher GLFW (`7900e19`) and MojoSDL (`b81efe9`), with the fork's build options
- [x] mojoexec pin matched to the fork (`27790c5`)
- [ ] CI build passes (arm64 `libglfw.so` and `libSDL3.so` built, not linked yet)
- [ ] Java bridge classes (`git.artdeell.dnbootstrap.glfw`, `git.mojo.sdl`) added, next step

## Root-cause fixes for the first launch crash (in progress)
- [x] Identified: LWJGL finds only Mojang's x64 natives jar on the classpath; no arm64 LWJGL 3.3.3 natives exist anywhere yet
- [x] Identified: JNA's bundled libjnidispatch.so needs glibc (`libc.so.6`), which Android does not have
- [x] JNA fix (corrected): the static jniLibs/arm64-v8a/libjnidispatch.so copy was confirmed insufficient (PojavLauncher itself treats it as a fallback only). Real fix: download JNA's own official Android .aar from Maven Central for the exact version the game requests, and extract a matching libjnidispatch.so per game version (JnaNatives.kt), same pattern as the LWJGL natives.
- [x] New CI workflow added: builds real LWJGL 3.3.3 arm64 natives from PojavLauncherTeam/lwjgl3 (wip/rebase_3.3.3), publishes them as a release in this repo
- [ ] That workflow run has succeeded (must be checked in GitHub Actions; this build is non-trivial and may need iteration)
- [ ] GameLauncher downloads and wires in the built LWJGL natives (code written; depends on the workflow succeeding)
- [ ] Tested on a phone: LWJGL loads without the platform-mismatch warning
- [ ] Tested on a phone: JNA/oshi initialize without the libc.so.6 error
- [ ] Tested on a phone: GLFW opens an on-screen window

## Touch controls - Mojo-style layout (in progress)
- [x] MojoLauncher source studied (LGPL-3.0): layout model, joystick, editor, serialization. No code copied; behaviour reimplemented (docs/touch-controls.md)
- [x] Layout model: key, mouse, scroll and joystick buttons, up to 4 bindings each
- [x] Mojo-style default layout, with the movement keys replaced by a joystick on the left
- [x] JSON save, load, import and export, with validation and clamping
- [x] Old per-control saves are migrated on first load
- [x] Editor: select, drag, size, opacity, corners, colours, add, delete, bindings, toggle, slide-over, joystick options, import, export
- [x] In-game editor opened from the game menu (gear): select, drag, add button or joystick, clone, delete, properties, save, save and exit, discard confirmation
- [x] Named layouts: Default Control Layout (built in, restorable), new from active, import, export, use, delete
- [x] Routing is suspended while an editor is open, and held inputs are released when it opens
- [ ] Not yet built: Size W x H, per-button stroke width, button snapping, select default from the list, search, long-press to set default, drawers, mouse passthrough, gyro
- [x] Per-finger routing with multi-touch, toggles, slide-over and absolute joystick
- [x] Forward lock holds sprint (Ctrl) while the stick is pulled past its edge
- [x] Held inputs released on pause, exit, screen switch and context change
- [x] Unit tests for geometry, JSON codec and layout model (run in CI)
- [ ] CI build and unit tests pass for this commit
- [ ] Tested on a phone: joystick feel, multi-touch, slide-over, toggles
- [ ] Tested on a phone: Minecraft accepts synthetic key and button events from each binding
- [ ] Tested on a phone: layouts survive an app restart and screen rotation
- [ ] Not yet built: keyboard (IME) button, GUI toggle, mouse passthrough
- [x] Visible cursor in menus, turned on and off by the Cursor on/off button, which sits at the top right (with the game menu gear)
- [x] Menu touches are absolute: the cursor moves under the finger, the left button is held while the finger is down, so sliders drag; a tap clicks where the finger is
- [x] Floating cursor pad: drag moves the cursor by the same distance, a tap clicks at the cursor; place, size and opacity are saved; size, opacity and reset in the layout editor's Cursor pad dialog (unit tests in CursorPadTest)
- [x] Coordinates: one mapping (GameCoordinates, unit tests in GameCoordinatesTest) for touches, GLFW and the drawn arrow; the arrow is drawn in view pixels (it was in window pixels, which drew it wrong below 100% render scale)
- [x] Logging: menu touches and clicks record view and window coordinates and both sizes
- [x] Extra one-click (Click) button removed; left click by tap is unchanged
- [ ] Tested on a phone: cursor follows the finger at all four corners and the centre, taps activate Minecraft buttons, sliders and dropdowns respond, the cursor pad drags and persists
- [x] Control layout can be edited from Void's Settings without launching the game
- [x] Resolution scale is applied: the render buffer is scaled, and touch coordinates convert from view to window pixels (unit tests in GameSurfaceSizeTest)
- [x] Launch log records the view size, render buffer size and scale
- [x] Benchmark protocol written (docs/benchmark-protocol.md); no results recorded yet
- [ ] Tested on a phone: taps land where the cursor is at 100% and at a lower resolution scale
- [ ] Benchmark baseline run, following docs/benchmark-protocol.md
