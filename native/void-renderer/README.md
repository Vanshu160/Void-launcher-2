# Void Renderer (Rust)

Experimental, isolated Android ARM64 Vulkan backend foundation.

## Current milestone

- Builds as an Android `aarch64-linux-android` shared library.
- Dynamically loads the device-provided Vulkan loader.
- Creates and destroys a Vulkan instance.
- Enumerates physical devices and reports their name, type, and Vulkan API version.
- Exposes a minimal C ABI for a future JNI bridge.

## Explicit non-goals at this stage

This is not yet an OpenGL implementation, Minecraft renderer, or GL4ES replacement.
It does not modify the Java launch pipeline, existing renderer selection, GL4ES, or
NG-GL4ES. Device enumeration does not prove that a Minecraft-compatible rendering
backend exists; surface, swapchain, shader, and OpenGL compatibility work remains.

## Build

The GitHub Actions workflow `.github/workflows/void-renderer-rust.yml` builds the
ARM64 library independently and uploads it as a separate artifact. It is not added
to the launcher APK or exposed as a selectable renderer until device-side validation
and the compatibility design are complete.
