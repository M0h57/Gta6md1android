# GTA VI Live Mods — Android port (initial build)

An Android Studio project that connects directly to a jailbroken PS5 running `ps5debug` and applies the supported memory patches from the supplied GTA6-Live-Mods definitions.

## Current scope

Implemented:
- Direct TCP connection to the PS5 `ps5debug` service on port **744**.
- ps5debug version query and `eboot.bin` process discovery.
- Exact two-signature verification for **PPSA38500 / 01.002.001** before enabling writes.
- Generic memory read/write for the simple `checkbox` and `list` definitions that do not require a native-call hook.
- Read-back verification after every memory write.
- Mobile-first dark interface.

Available in this initial Android build:
- Clock speed
- Freeze time
- No vignette
- No depth of field
- No lens flare

Shown as not yet implemented:
- Frame-rate patch and FPS overlay (requires executable overlay injection and native hooks)
- Cash / home stash (inventory discovery uses a temporary debugger breakpoint and reverse connection on TCP 755)
- Set time, health, invincibility, stamina, wanted level, enemies hold fire, vehicle mods, weather (native calls through the game's thread mailbox)

The app deliberately does not expose these unported operations as working controls. The original Windows implementation remains the reference for them.

## Build an APK

This environment did not include the Android SDK / Android Gradle build tools, so an APK could not be compiled here. To build:

1. Install **Android Studio** on Windows, Linux or macOS.
2. Open this folder (`GTA6-Live-Mods-Android`) as an existing project.
3. Let Android Studio install the requested Android SDK Platform 35 and Gradle 8.9 if prompted.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. Android Studio will create the APK under `app/build/outputs/apk/debug/`.

Requirements: JDK 17 or newer; Android Gradle Plugin 8.7.3; Gradle 8.9; Android SDK 35.

## Use

1. Install the generated APK on your Android phone.
2. Put the phone and PS5 on the same LAN.
3. Start GTA VI Story Mode on the PS5 and load `ps5debug`.
4. Enter the PS5's LAN IP address and tap **CONNECT**.
5. Wait for the app to report that the exact game build is verified.
6. Use the available cards. Each operation reads back the changed bytes to verify the write.

Connection requires TCP port 744 reachable from the phone. This initial port does not use the debugger reverse channel on port 755 because inventory/breakpoint features are not yet implemented.

## Safety / limitations

- Story Mode only; use at your own risk and save often.
- Memory changes are temporary and reset when the game restarts.
- Only the exact game build listed above is accepted by the verifier.
- This is an initial port, not feature-complete parity with the Windows tool.
- Android may block LAN access if the phone is on an isolated guest Wi-Fi network.

## Credits and license

This Android port is based on the supplied **GTA VI Live Mods** source and definitions by **0x6162 / 0xOthmanGTA**. It retains the upstream license and attribution requirements. It also acknowledges:

- XeMo — [basic-menu-src](https://github.com/OnlyMoisties/basic-menu-src) and the [GTA VI native DB](https://github.com/OnlyMoisties/gta6-native-db)
- ZiZc3 — [VI-Patch](https://github.com/ZiZc3/VI-Patch)
- ps4debug / ps5debug authors

This project must remain open source and must not be sold or paywalled. See `LICENSE`.
