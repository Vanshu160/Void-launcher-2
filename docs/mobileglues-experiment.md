# MobileGlues arm64 build experiment

Branch: `experiment/mobileglues` (from `void-launcher-game-screen` at `690e153`).
Workflow: `.github/workflows/mobileglues-arm64.yml`.

This experiment builds `libmobileglues.so` for arm64-v8a only. It does not change the app, the NG-GL4ES build, or the
launch path. Nothing here is connected to Minecraft.

## Pinned upstream

| Item | Value |
|---|---|
| Repo | https://github.com/MobileGL-Dev/MobileGlues |
| Commit | `97558a69157b033b890958b1e49258c5b51a80c6` |
| Licence | LGPL-2.1 (`LICENSE` in the upstream repo) |
| Submodules fetched | glslang `f5f664d`, SPIRV-Cross `a0fba56`, xxhash `c2866db`, ska `21c1cec` |
| Not fetched | perfetto (used only when `PROFILING` is on; it is off upstream) |

## Build environment

- Runner: `ubuntu-24.04`, CMake 3.31 (runner default), Ninja from apt
- NDK `27.3.13750724`, `android-26`, ABI `arm64-v8a`, Release
- Upstream's own Gradle file targets `minSdk 21` and NDK `27.3.13750724`. The app targets `minSdk 26` and NDK `29.0.14206865`. The experiment uses NDK 27 to match upstream.

## Result

CI run [46249063749](https://github.com/Vanshu160/Void-launcher-2/actions/runs/46249063749) on `experiment/mobileglues` at `8dccf1e`
plus the logging commit: **success**.

| Check | Result |
|---|---|
| Configure | Success. One CMake deprecation warning from the NDK toolchain file (`cmake_minimum_required` below 3.10 compatibility). Harmless for this build. |
| Compile and link | Success. 102 of 102 steps, `libmobileglues.so` linked. Upstream builds with `-w`, so compiler warnings are suppressed and not listed. |
| Architecture | `AArch64` (arm64). Checked by `llvm-readelf`. |
| Size, unstripped | 57,497,480 bytes |
| Size, stripped (`llvm-strip --strip-unneeded`) | 6,319,368 bytes |
| Needed libraries | `libandroid.so liblog.so libm.so libdl.so libc.so` |
| SHA-256, unstripped | `d192c49c63ba54a8a071eeb88cf1c4f4667f45b028a552ca4df9c05e2e8a4462` |
| SHA-256, stripped | `fa4a986979156efefdc8125f1ec6df0901e9dc0bac8688f69a9e8c3893740a89` |
| Licence notices | Collected into the artifact: MobileGlues LGPL-2.1, glslang, SPIRV-Cross, xxhash, ska. No missing-licence warnings. |
| Artifact | `libmobileglues-arm64-v8a` (not downloaded from the build sandbox; the sandbox proxy blocks the artifact host. Download it from the run page.) |

The hashes are for the build in run 46249063749. Another build may give different bytes.

Only `libandroid`, `liblog`, `libm`, `libdl` and `libc` are listed as needed libraries. No `libEGL` or `libGLESv3` appears, so
GLES is probably loaded at runtime. That has not been checked.

## Not verified

- Runtime behaviour. Nothing has been loaded on a device.
- Minecraft rendering through MobileGlues. Not run, so no compatibility is claimed.
- Whether it works with our GLFW/LWJGL path, the touch input, or the NG-GL4ES launch path.
- Which host GLES version a device needs (upstream says 3.0 minimum, 3.2 best).
- LGPL distribution obligations for an APK (notices, source offer, and the right to replace the library). Needs a
  proper review before any release.
- Build on the app's own NDK 29.

## Next steps (not started)

1. Load the library in an isolated test harness (no launch-path change) and check its exported symbols.
2. Decide the NDK version and `minSdk` before any integration.
3. Only after a Minecraft render is observed on a phone, record it here.
