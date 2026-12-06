# License and content review — RIDE 1

## Commercial game and brand

The game and its marks belong to their respective rights holders. A public repository must not contain game executables or dumps, game-derived recompilation/decompilation output, assets, audio, video, saves, extracted shaders, private keys, package secrets, or raw logs. The README tells each user to provide their own dump and states that the project is independent.

## Open project and dependencies

- [ReXGlue SDK](https://github.com/rexglue/rexglue-sdk): local checkout `v0.12.0-672-g880528c8`; its upstream license is a BSD 3-Clause-style license. That license does not automatically license the game-derived output or all port code.
- [Base/reference project](https://github.com/rexglue/rexglue-sdk): attribution is required; see the upstream license and notices before redistributing any copied or derived source.
- The full dependency inventory and license compatibility must be checked for each source file and packaged component before publication.

## Contents of this folder

This review packet contains audit documentation, the startup-support source patch, and a catalog of log metadata. Raw logs and game files were not copied. The project author selected GPL-2.0-or-later for original project-specific code. This does not relicense game-derived material or third-party code.

## Release gate

- Original project-specific code license: **GPL-2.0-or-later**, within the scope below.
- Commercial game content: **excluded**.
- This packet does not contain complete buildable source. Its LICENSE applies only to the original project-specific code, not game content or third-party files.
- A separate source and license audit is required before distributing any code.


## Selected license scope

ElfoMagico97 selected GNU GPL-2.0-or-later for original project-specific code. Existing third-party licenses and notices remain in force. Commercial game files, generated/recompiled game-derived code, and assets are excluded and are not licensed by this project. The APKs remain unreleased until their included native components are cleared.


## Android package scope

The license applies to the project-specific Android app package app/src/main/java/com/riderecomp/game/ in the local build tree, including the launcher dialog. The rest of the build tree, generated game-derived source, and bundled dependencies require their own license review.
