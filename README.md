# GBA_MULTI

A mobile-friendly HTML5 frontend for playing Game Boy Advance games in the browser.

## Version 0.1

- Local `.gba`, `.bin`, and `.zip` file picker
- EmulatorJS GBA core (WebAssembly)
- Responsive layout for Android and desktop
- Fullscreen game area
- Netplay integration plan using EmulatorJS WebRTC Netplay

## Run

Serve this folder over HTTPS or from a local web server. For example, in Termux:

```sh
cd GBA_MULTI
python -m http.server 8080
```

Open `http://127.0.0.1:8080` in Chrome and select a game file you are allowed to use.

## Multiplayer

The page currently provides the multiplayer entry point and explanatory UI, but **online rooms are not active yet**. EmulatorJS Netplay requires a separate, running Netplay server and ICE/STUN/TURN configuration. GitHub Pages is static hosting and cannot run that server itself. Once a server is provisioned, the frontend must be configured with its Netplay server URL and ICE servers, then tested with the GBA core.

Netplay synchronizes player inputs for shared play; it is not guaranteed to reproduce original GBA Link Cable behavior for every title.

## Legal / assets

No games, ROMs, or BIOS files are included. Users select their own game files. GBA_MULTI is an independent project and is not affiliated with or endorsed by Nintendo.

## Engine

The emulator runtime is loaded from the official EmulatorJS stable CDN at runtime. See https://emulatorjs.org/ for project documentation and licensing details.