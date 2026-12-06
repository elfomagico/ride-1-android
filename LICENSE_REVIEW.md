# License and content review — RIDE 1

## Commercial game and brand

The game and its marks belong to their respective rights holders. This repository excludes game executables or dumps, game-derived recompilation output, assets, audio, video, saves, extracted shaders, package secrets, and raw logs. The README tells each user to provide their own lawful dump and states that the project is independent.

## Open project and dependencies

- [ReXGlue SDK](https://github.com/rexglue/rexglue-sdk): local checkout `v0.12.0-672-g880528c8`; its upstream license is BSD 3-Clause. That license does not automatically license game-derived output or all port code.
- SDL Android support code and the SDL native library retain their upstream zlib license and notices; they are referenced but not included in this packet.
- The `rexhid` JNI library, custom SDL gyro bridge, AndroidX, and Material Components remain under their own upstream terms and are not bundled here.
- A full dependency inventory and compatibility review is still required before a complete source or app release.

## Contents of this packet

This packet contains selected active app Java files, README/audit documentation, a source patch, and log metadata. It excludes build files/resources, SDL source, native libraries, generated game-derived code, game data, APKs, and raw logs. The project author states that the selected app-layer code is original and chose GPL-2.0-or-later for it; this does not relicense dependencies or game-derived material.

## License scope and release gate

- Original app-layer code in `app/src/main/java/com/riderecomp/game/`: **GPL-2.0-or-later**, as stated in [LICENSE](LICENSE).
- Commercial game content and generated/recompiled game code: **excluded and not covered**.
- This repository is not a complete buildable source tree or playable release.
- The 1.0.1 review APK is not in the repository. The build was confirmed, but its libmain.so contains title-specific game-derived code. The app's GPL does not cover that code; see APK_REVIEW.md. Do not publish it as a public release until the rights scope is confirmed.

## Attribution

Retain ReXGlue and SDL license notices for any SDK components later included. Trademarks and game copyrights belong to their respective owners. The donation request is voluntary and is not a license condition.
