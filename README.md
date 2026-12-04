# GBA_MULTI — Android Edition

Native Android project for a Game Boy Advance emulator with local and internet multiplayer goals.

## Current milestone: 0.2.0 interface + persistence foundation

- Native Kotlin Android app shell.
- Android Storage Access Framework ROM picker; selected URI is remembered across launches.
- Touch gamepad layout (D-pad, A/B, L/R, Start/Select) with press/release tracking.
- Basic settings stored locally: vibration preference, gamepad visibility preference, button opacity.
- App-specific save-data directory prepared for future mGBA SRAM and state files.
- GitHub Actions debug APK build.

**Important status:** this is still not a playable emulator. The touch controls currently track presses in the UI but do not yet send them to an emulator core. ROM files are selected but not executed. The save directory exists, but game saves are not yet produced. LAN and online buttons are status screens, not working multiplayer.

## Core and Link Cable integration plan

The target core is mGBA/libretro for Android ARM64. The upstream mGBA project does not provide an official Android port, and the stock libretro mGBA core documents no Netplay support. The independent mGBA Wi-Fi Link fork is an experimental two-player Multi-Pak implementation using RetroArch Netpacket; its published Android ARM64 build targets RetroArch and does not include internet relay/NAT traversal. We must choose and implement a compatible frontend bridge before calling it integrated.

- Core: build/pin an ARM64 mGBA native library with NDK and connect its frame/input/audio/save APIs through JNI.
- Touch input: map pointer down/up to the GBA key mask passed to the core each frame.
- Saves: route cartridge SRAM and emulator save states to app-private storage.
- LAN: implement/bridge the two-player Multi-Pak Link Cable transport and test with two physical Android devices.
- Internet: add room signalling and a relay/transport path; do not assume LAN packets will traverse NAT.
- Validation: run ROM compatibility tests, verify save persistence, then test two-player games on real devices.

## Build

Push to main or run Actions -> Build Android APK. Download the GBA_MULTI-debug artifact from a completed workflow.

Requirements for local builds: JDK 17, Android SDK 35, Gradle 8.9.

## Legal

No ROMs or BIOS files are included. Users provide their own game files. This project is independent and is not affiliated with Nintendo. mGBA is MPL-2.0; retain upstream notices and source-offer requirements when integrating it.
