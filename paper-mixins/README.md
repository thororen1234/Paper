# Shared server mixins

Run `./gradlew buildAll` with JDK 25. The full build also needs JDKs 8, 16, 17 and 21 available to Gradle. Use a full Git clone with support for `git clone --revision`. Use `./gradlew createPaperclipJar<version>` to build a single release.

| Version | Single build | Output directory |
| --- | --- | --- |
| 26.4.1 | `./gradlew createPaperclipJar` | `paper-server/build/libs` |
| 26.3 | `./gradlew createPaperclipJar26.3` | `build/versions/26.3/paper-server/build/libs` |
| 1.21.4 | `./gradlew createPaperclipJar1.21.4` | `build/versions/1.21.4/paper-server/build/libs` |
| 1.21.3 | `./gradlew createPaperclipJar1.21.3` | `build/versions/1.21.3/build/libs` |
| 1.21.1 | `./gradlew createPaperclipJar1.21.1` | `build/versions/1.21.1/build/libs` |
| 1.20.6 | `./gradlew createPaperclipJar1.20.6` | `build/versions/1.20.6/build/libs` |
| 1.20.4 | `./gradlew createPaperclipJar1.20.4` | `build/versions/1.20.4/build/libs` |
| 1.19.4 | `./gradlew createPaperclipJar1.19.4` | `build/versions/1.19.4/build/libs` |
| 1.18.2 | `./gradlew createPaperclipJar1.18.2` | `build/versions/1.18.2/build/libs` |
| 1.17.1 | `./gradlew createPaperclipJar1.17.1` | `build/versions/1.17.1/build/libs` |
| 1.16.5 | `./gradlew createPaperclipJar1.16.5` | `build/versions/1.16.5/libs` |
| 1.15.2 | `./gradlew createPaperclipJar1.15.2` | `build/versions/1.15.2/libs` |
| 1.14.4 | `./gradlew createPaperclipJar1.14.4` | `build/versions/1.14.4/libs` |
| 1.13.2 | `./gradlew createPaperclipJar1.13.2` | `build/versions/1.13.2/libs` |
| 1.12.2 | `./gradlew createPaperclipJar1.12.2` | `build/versions/1.12.2/libs` |
| 1.11.2 | `./gradlew createPaperclipJar1.11.2` | `build/versions/1.11.2/libs` |
| 1.10.2 | `./gradlew createPaperclipJar1.10.2` | `build/versions/1.10.2/libs` |
| 1.9.4 | `./gradlew createPaperclipJar1.9.4` | `build/versions/1.9.4/libs` |
| 1.8.8 | `./gradlew createPaperclipJar1.8.8` | `build/versions/1.8.8/libs` |

The current build uses the working tree. Older builds keep their inputs and outputs under `build/versions/<version>`. Stonecutter 0.9.8 processes shared sources in `paper-mixins/src/main` and `paper-mixins/src/legacy`. For releases through 1.16.5, the launcher and server target Java 8.

## Archive builds

The [1.21.4 archive](https://github.com/PaperMC/Paper-archive/tree/bb4cc9bd03d959f97706da7fdf9738ba30a046ff) stores Paper changes as patches. This port uses the corresponding API sources from `4ea25cd504` and the December 23 server migration from `d0d0efee02`. It builds a Mojang-mapped server. Later 1.21.4 fixes are outside this snapshot.

The 1.21.3 through 1.17.1 builds use the [archive](https://github.com/PaperMC/Paper-archive) commits pinned in [matrix.gradle.kts](matrix.gradle.kts). They clone the archive for the root Gradle scripts, wrapper, mappings and Spigot submodule revisions. Git downloads the Paper patches but leaves them out of the working tree. The first build needs access to GitHub and the Spigot repositories. Paperweight prepares CraftBukkit and Spigot from their upstream patches and remaps the sources.

The build starts with API and server files from `4ea25cd504`. It applies the directories under `versions/<version>/project` in order from 1.21.3 through the requested release. Each module's `exclude.txt` removes files from the previous snapshot. A file in the module's `src` replaces the inherited copy. After those layers, the selected `legacy/api` and `legacy/server` files override the Java sources for that release. List each shared override in every release that uses it.

Each archive version's `shared.txt` selects files from `src/main`. Entries starting with `legacy/` select files from `src/legacy`. The `**/*` entry in 26.3 includes all of `src/main`. The 1.21.4 through 1.17.1 builds use the bubble column and coral mixins. Their APIs predate `EntityEffectTickEvent`.

When several releases share an older implementation, put it under `src/legacy` and list it in each release's `shared.txt`. Use `api`, `mojangapi`, `server` or `transforms` to match the source type. If a different implementation already occupies the same path, add a directory named for the earliest release using the variant. For example, 1.9.4 selects `legacy/1.8.8/transforms/net/minecraft/server/BlockCake.java`. Stonecutter drops the version directory when generating sources. Only releases that list the file use it.

## 1.16.5 through 1.8.8

Each version's `classic.json` records the Paper archive revision, upstream commits, Minecraft server hash, dependencies and package relocations. The [classic build](classic/build.gradle) fetches BuildData, Bukkit and CraftBukkit directly from Spigot. It remaps and decompiles the Mojang jar, then applies the version's Java transformations. Version-specific overrides live under `project/Paper-API/src/main` and `project/Paper-Server/src/main`, with the same `legacy/api` and `legacy/server` roots as the newer archive builds. These builds use the shared [server brand mixin](src/legacy/java/io/papermc/paper/mixin/ServerBrandMixin.java).

The build compiles [Paperclip](https://github.com/PaperMC/Paperclip/tree/1192bbc44f93d1d1ab0232303ff605985e6d1682) and generates a binary delta for the launcher. It does not read Paper source patches.

## Version guards

Keep 26.4.1 active in Git. Use Stonecutter guards for small differences in server classes, mixins and structural transformations. When only the target changes, guard the selector arguments as in [SimpleContainer](src/legacy/transforms/net/minecraft/world/SimpleContainer.java). Keep directives outside Java text blocks and block comments. For example, [WireNode](src/main/server/alternate/current/wire/WireNode.java) selects the clamp method at build time.

```java
//? if >= 26.4.1 {
return Math.clamp(virtualPower, Redstone.SIGNAL_MIN, Redstone.SIGNAL_MAX);
//?} else {
/*return Mth.clamp(virtualPower, Redstone.SIGNAL_MIN, Redstone.SIGNAL_MAX);
*///?}
```

Run `./gradlew -p paper-mixins stonecutterSwitchTo26.3` to edit the older branch of a guard. Run `./gradlew -p paper-mixins stonecutterSwitchTo26.4.1` before committing. These tasks rewrite shared files in place. Normal builds leave them alone and write each version's sources under `paper-mixins/versions/<version>/build/generated/stonecutter/main`.

## Choosing where to edit

- Put ordinary Java classes in `src/main/server` or `versions/<version>/src/main/server`.
- Use Sponge Mixin for runtime hooks. Add the class under `src/main/java`, register it in `src/main/resources/paper.mixins.json` and list its target classes in `targets.txt`. The transformer runs during the build. The server bundles the support classes for void callbacks.
- Use `src/main/transforms` or `versions/<version>/src/main/transforms` for edits that must be visible to the compiler. The path mirrors the target's package and filename. Each target has one transformation class per build.
- Edit `resources.gradle.kts` for resource changes. Edit `build-data/paper.at` for current-version access rules and `build-data/dev-imports.txt` for library sources.

## Structural transformations

Run `./gradlew :paper-server:generateMinecraftSources` to inspect the result under `paper-server/build/generated/minecraft`. Paperweight prepares the Minecraft sources and packages the server. No Paper file or feature patches are applied.

For edits shared by several transformations, use a static method in [structural/shared](src/structural/java/io/papermc/paper/structural/shared). Pass the selector from each caller when it varies by version, as in [HopperBlockEntityEdits](src/structural/java/io/papermc/paper/structural/shared/HopperBlockEntityEdits.java). These methods compile directly, so keep Stonecutter conditions in the calling transformation.

The generator parses each target with javac. Selectors refer to declarations or expressions in the original syntax tree. For example, `before Entity/getId()/return` selects the start of the line containing the return statement. A suffix like `[2/3]` selects the second of exactly three matching locations. Missing or ambiguous selectors and overlapping edits fail the build.

Insertions and replacements operate on whole source lines. Review selectors when Minecraft changes formatting, overloads, or the order of repeated expressions. The compiler can catch invalid Java but cannot detect every change in behavior.

## Source history

The original Paper changes are in the 26.3 tag and commit `2f41c8a75997fae4a1195aed684acedab2a017c4`. These include Spottedleaf's [DataConverter](https://github.com/PaperMC/DataConverter) and [Moonrise](https://github.com/Tuinity/Moonrise), theosib's Eigencraft redstone implementation and Space Walker's [Alternate Current](https://github.com/SpaceWalkerRS/alternate-current). Both redstone implementations were contributed under the [MIT license](../licenses/MIT.md).
