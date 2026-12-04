# GBA_MULTI — Android

GBA_MULTI is an Android GBA emulator project with a goal of adding real local Link Cable and internet multiplayer.

## Current build

The Android APK workflow now builds a real mGBA Android frontend from the pinned Gitsnup Android port and SDL 2.30.9 source. The upstream Android frontend provides:

- Native mGBA emulation (not a browser mock or placeholder core)
- ARM64 Android build
- Touch D-pad, A/B, L/R, Start and Select overlay
- Aspect-correct game rendering
- Cartridge battery saves, save states and emulator configuration in app storage

The APK is branded as **GBA_MULTI**. The emulator frontend is currently the upstream SDL-based Android interface; the old Kotlin screen in `app/src/main` is a prototype and is not the runtime used by this native mGBA APK.

## Multiplayer status — important

- **LAN Link Cable:** not yet integrated into this Android SDL frontend. The experimental mGBA Wi-Fi Link fork currently targets RetroArch's Netpacket interface; it is not automatically compatible with this Android frontend.
- **Internet rooms:** `server/` contains an experimental two-player WebSocket room/signalling and packet-relay service. It is not deployed and is not yet connected to the emulator's serial Link Cable API. A relay server alone does not make GBA multiplayer work.
- No multiplayer mode should be considered functional until two physical Android devices complete a real in-game Link Cable test.

## Build

Push to `main` or run **Actions → Build GBA_MULTI Android APK**. Download the artifact named `GBA_MULTI-mGBA-arm64-debug` from a completed workflow.

The workflow checks out pinned source revisions of:
- `Gitsnup/mgba-android` (mGBA source + Android SDL frontend)
- `libsdl-org/SDL` 2.30.9

Build prerequisites: JDK 17, Android SDK 34, NDK 26.3.11579264, CMake 3.22.1, Gradle 8.9.

## Data and files

The mGBA frontend stores configuration, cartridge saves and save states in its app-private storage. ROMs and BIOS files are not included. Select your own legally obtained game files in the emulator.

## License and attribution

mGBA and the Android port are MPL-2.0. SDL is zlib-licensed. Keep upstream license notices and source modifications available when distributing builds. GBA_MULTI is an independent community project and is not affiliated with Nintendo.
