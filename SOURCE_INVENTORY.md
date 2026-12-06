# Source inventory — RIDE 1

## Local review copy

`source-review/` contains only the active host-side C++ entry files, CMake file, and project manifest copied for private review. It is ignored by this documentation repository and must not be pushed as-is.

The active C++ sources refer to generated output produced from a commercial game's executable. Those generated files and the executable are not copied. The local original has 637 files in its generated-output tree; they are excluded from the public package because their rights have not been established.

No root project license was found for these port-specific files. Confirm authorship and redistribution rights before selecting a license or publishing any source. The ReXGlue SDK is an external dependency under its own upstream license: https://github.com/rexglue/rexglue-sdk.

## Content intentionally excluded

- Game executable/dump and extracted assets.
- Generated/recompiled game code and generated metadata.
- APKs, shared libraries, shader dumps, saves, build products, and raw logs.
- Backup source files and machine-local paths/configuration.

## Git history

The original project folder had no `.git`; these files' modification times are not a reliable substitute for historical source commits. The Git history here records documentation commits only.
