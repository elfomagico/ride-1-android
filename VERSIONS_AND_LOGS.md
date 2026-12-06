# Versions and logs — RIDE 1

## Detected versions

| Item | Value | Notes |
|---|---|---|
| Project | RIDE 1 | Project name supplied by the user; exact game build must be confirmed. |
| Game version | Not confirmed in publishable material. | This is not the port or SDK version. |
| Tool/base | ReXGlue v0.12.0.672-dev.g880528c8; SDK 0.12.0; checkout 880528c898c3b2ba5feb6d8869a5f53112fd1f95 | Detected in local manifests, logs, or repository metadata. |
| Active source dates | 29 Nov–1 Dec 2026 (observed active source-file mtimes). | File modification dates, not source-control history. |
| Original history | No .git directory was present in the original checkout; there is no original commit history to recover. | No invented or backdated code commits. |

## Local log catalog

Only file metadata is cataloged. Raw logs remain in their private original locations and are not included here. Timestamps are local file modification times and do not prove the exact time of a test.

| Date/time | Filename | Size (bytes) |
|---|---|---:|
| 2026-11-29 23:07 | codegen.log | 1.944 |
| 2026-11-30 13:58 | android_config.log | 20.088 |
| 2026-12-01 15:40 | android_build.log | 63 |
| 2026-12-01 21:54 | ride_full.log | 44.271.016 |
| 2026-12-01 22:02 | ride_novo.log | 4.147.464 |

Total cataloged: **5 log file(s)**.


## Current app update

- Review build: Android app version 1.0.1 (versionCode 2), ARM64 debug APK built on 2026-12-06.
- Build passed; archive was statically inspected. No device install/play test.
- APK remains in local release-review/ and is not included in the GitHub repository.
- The APK includes title-specific recompiled game code in libmain.so; see APK_REVIEW.md. It is not approved as a public release.

