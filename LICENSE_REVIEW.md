# License and content review — RIDE 1

## Commercial game and brand

The game and its marks belong to their respective rights holders. The Git repository excludes game executables or dumps, game-derived recompilation output, assets, audio, video, saves, extracted shaders, package secrets, and raw logs. The README tells each user to provide their own lawful dump and states that the project is independent. The separate private prerelease APK does include title-specific recompiled code; see [APK_REVIEW.md](APK_REVIEW.md).

## Open project and dependencies

- [ReXGlue SDK](https://github.com/rexglue/rexglue-sdk): local checkout `v0.12.0-672-g880528c8`; its upstream license is BSD 3-Clause. That license does not automatically license game-derived output or all port code.
- SDL Android support code and the SDL native library retain their upstream zlib license and notices; they are referenced but not included in this packet.
- The `rexhid` JNI library, custom SDL gyro bridge, AndroidX, and Material Components remain under their own upstream terms and are not bundled here.
- A full dependency inventory and compatibility review is still required before a complete source or app release.

## Contents of this packet

This packet contains selected active app Java files, README/audit documentation, a source patch, and log metadata. It excludes build files/resources, SDL source, native libraries, generated game-derived code, game data, APKs, and raw logs. The project author states that the selected app-layer code is original and chose GPL-2.0-or-later for it; this does not relicense dependencies or game-derived material. The APK and selected app-source ZIP are attached to the private release, not committed to the Git tree.

## License scope and release gate

- Original app-layer code in `app/src/main/java/com/riderecomp/game/`: **GPL-2.0-or-later**, as stated in [LICENSE](LICENSE).
- Commercial game content and generated/recompiled game code: **excluded and not covered** by this license.
- This repository is not a complete buildable source tree or playable release.
- The 1.0.1 APK is attached to a private test prerelease. It contains title-specific game-derived code in `libmain.so`; the app's GPL does not cover that code. Private visibility and a BYOG requirement do not establish rights or clear it for public redistribution. See [APK_REVIEW.md](APK_REVIEW.md).

## Attribution

Retain ReXGlue and SDL license notices for any SDK components later included. Trademarks and game copyrights belong to their respective owners. The donation request is voluntary and is not a license condition.