# RIDE 1 — private review packet

> **Private repository with selected Android app source and a private test prerelease.** The repository does not include game files or complete build source.

## About

- **Target platform:** Xbox 360 / ReXGlue.
- **Game edition/version:** Not confirmed in publishable material.
- **Detected tool/base:** ReXGlue v0.12.0.672-dev.g880528c8; SDK 0.12.0; checkout 880528c898c3b2ba5feb6d8869a5f53112fd1f95
- **Public reference:** [ReXGlue SDK](https://github.com/rexglue/rexglue-sdk)

This packet contains selected active Java files under `app/src/main/java/com/riderecomp/game/`: `GameOptions.java`, `LauncherActivity.java`, `Menu.java`, `RideGameActivity.java`, `SegmentedControl.java`, and `TouchControlsView.java`, plus the startup support patch. It does not include SDL Android source, build files/resources, native libraries, generated/recompiled game code, or game data, so it cannot build a working release by itself. The original source checkout had no recoverable Git history.

## Game files and installation

The [private v1.0.1-test.1 prerelease](https://github.com/elfomagico/ride-1-android/releases/tag/v1.0.1-test.1) contains an ARM64 debug APK and a selected app-source ZIP. It is available only to people with access to this private repository. It does not include the original executable, dump, assets, audio, video, or other game data. Each tester must provide their own lawful game copy and prepare any required files locally.

The reviewed Android launcher has a file picker for an optional Turnip GPU-driver ZIP, not a game-folder picker. The exact native game-data path and expected folder layout could not be confirmed from the available source subset, so this README does not guess a location or claim that the current app can import game files. The APK contains title-specific recompiled code; the private test release does not clear it for public redistribution. See [APK_REVIEW.md](APK_REVIEW.md).

## Status

Detected versions and the local log catalog are in [VERSIONS_AND_LOGS.md](VERSIONS_AND_LOGS.md). The APK build passed and its archive was statically inspected. No Android device install or play test was performed. This packet makes no unverified playability or performance claims.

## Startup support prompt

The Android app shows this message on launch: “Este aplicativo independente é desenvolvido por ElfoMagico97. Se quiser apoiar o desenvolvimento, faça uma doação pelo LivePix.” **Doar pelo LivePix** opens the confirmed support page; **Continuar** dismisses the message. Supporting the project is voluntary.

## Support

[LivePix](https://livepix.gg/elfomagico) · [Twitch](https://www.twitch.tv/elfomagico97)

## License and attribution

The original project-specific app code is licensed under GNU GPL-2.0-or-later. See [LICENSE](LICENSE) and [LICENSE_REVIEW.md](LICENSE_REVIEW.md) for exact scope. The license does not cover game files, generated game-derived code, game assets, marks, or third-party components. Trademarks and game copyrights belong to their respective owners; this independent project is not affiliated with or endorsed by them. The donation request is not a license condition.