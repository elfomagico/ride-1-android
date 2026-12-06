# APK candidate review — RIDE 1

**Status:** The `v1.0.1-test.1` prerelease is published in the private GitHub repository. The APK and selected app-source ZIP are attached as private release assets. This is not clearance for public redistribution. No Android device install or play test was performed.

## Build

- Android package: `com.riderecomp.game`
- Candidate app version: `1.0.1` (`versionCode 2`)
- Build type: ARM64 debug APK; Gradle `assembleDebug` succeeded on 2026-12-06.
- APK asset: [`RIDE-1-Android-v1.0.1-debug.apk`](https://github.com/elfomagico/ride-1-android/releases/download/v1.0.1-test.1/RIDE-1-Android-v1.0.1-debug.apk)
- APK size: 110,722,020 bytes (about 106 MiB)
- APK SHA-256: `f7d28605b6c7df537aaed0dcf7d9f0dc5fa39d1252659238b01e69241aa36543`
- App-layer source snapshot asset: [`RIDE-1-Android-Source-v1.0.1.zip`](https://github.com/elfomagico/ride-1-android/releases/download/v1.0.1-test.1/RIDE-1-Android-Source-v1.0.1.zip) (SHA-256 `0e4a3844743fc7d373ee9919da93e3ab17b7a6f00b02b5b5bc3487bcfc302bf5`).
- Archive inspection: 907 ZIP entries; 303,597,000 uncompressed bytes; the APK contains no raw `.xex`, `.pak`, `.obb`, `.ipk`, or game-data asset directory.
- No Android device install or play test was performed.

## Rights and content finding

The APK includes `lib/arm64-v8a/libmain.so`, a title-specific native library built from this project's generated ReXGlue sources. The native project's CMake configuration invokes the ReXGlue project generator with `OUTPUT_DIR generated/default`; its local build consumed a locally supplied `assets/default.xex`, and the generated source tree has 637 files. Therefore the APK omits the original executable and game assets, but it does contain compiled, game-specific recompiled code. The app's GPL-2.0-or-later notice does not grant rights to that game-derived code.

This BYOG release model is used by some public recompilation projects, including projects whose APK contains recompiled program code but excludes game assets. Other projects instead require users to build game-specific code locally and explicitly prohibit sharing it. Those examples show that the workflows differ; they do not establish rights for this particular binary. The author selected the BYOG model. The repository and this release are private; private testing does not establish third-party rights or clear this binary for public release. Do not redistribute this APK publicly unless the rights scope is confirmed.

## What was checked

- Static APK archive listing and entry count.
- Presence of title-specific `libmain.so` and ReXGlue runtime libraries.
- Absence of raw game dump extensions and an APK `assets/` game-data tree.
- Version values in the Gradle app config and Android manifest.

This is a content inventory, not a legal opinion or a runtime test.