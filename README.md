# GBA_MULTI — Android Edition

Native Android project for a Game Boy Advance emulator with local and internet multiplayer goals.

## Current milestone: 0.1.0 foundation

- Native Kotlin Android app shell (not a WebView).
- Android Storage Access Framework ROM picker.
- Local Wi-Fi and internet multiplayer entry points.
- GitHub Actions workflow builds a debug APK.

**Important:** this milestone is a buildable app foundation, not a playable emulator yet. The ROM picker currently selects a file but does not execute it. The emulation core and real Link Cable transport are the next integration milestones.

## Multiplayer architecture

The project targets GBA Multi-Pak Link Cable emulation, not video streaming or generic button broadcasting. The upstream mGBA Wi-Fi Link work documents an experimental two-player LAN implementation based on a modified mGBA libretro core and RetroArch Netpacket. Its documented alpha does not provide internet relay/NAT traversal. We must integrate a compatible core/frontend path for local play and separately design a secure internet relay/signalling service. The UI must not claim either mode works until end-to-end device tests pass.

## Build

Push to main or run Actions -> Build Android APK. Download the GBA_MULTI-debug artifact from the completed workflow.

Requirements for local builds: JDK 17, Android SDK 35, Gradle 8.9.

## Legal

No ROMs or BIOS files are included. Users provide their own game files. This project is independent and is not affiliated with Nintendo.
