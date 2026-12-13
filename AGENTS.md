# AGENTS.md

Fork of [Lemuroid](https://github.com/Swordfish90/Lemuroid), an Android Libretro emulator frontend.
The root project is named `Void`, but the app, namespace, and app ID are still Lemuroid
(`com.swordfish.lemuroid`). Do not rebrand unless explicitly asked.

## Environment and build

- JDK 17, Android SDK 35 (`compileSdk` 35, `buildTools` 34), Gradle wrapper 8.10.2.
- `local.properties` must point to the SDK (`sdk.dir=...`); it is gitignored.
- The `lemuroid-cores` git submodule provides prebuilt core `.so` files:
  `git submodule update --init --recursive` before building.
- Dependency versions are centralized in `buildSrc/src/main/java/deps.kt`; add/update deps there.

## Variants are the main trap

Two flavor dimensions:

- `opensource`: `free` (F-Droid/GitHub) vs `play` (Play feature delivery, Drive save sync)
- `cores`: `bundle` (cores inside APK) vs `dynamic` (cores delivered/downloaded at runtime)

Tasks: `assembleFreeBundleDebug`, `assembleFreeDynamicDebug`, `assemblePlayBundleDebug`,
`assemblePlayDynamicDebug` (plus `Release`). `assembleFreeDebug` is ambiguous; `assembleDebug`
builds all four debug variants.

Only an explicitly named `*PlayDynamic*` task includes the `:lemuroid_core_*` dynamic-feature
modules. `settings.gradle.kts` and `lemuroid-app/build.gradle.kts` inspect the requested task name
for both "Play" and "Dynamic" and include those projects conditionally. A plain `assembleDebug`
therefore builds `playDynamic` without the core feature modules. Use the explicit task when
touching core modules.

`lemuroid-cores/update_cores.ipy` refreshes core binaries and creates the symlinks under
`lemuroid-cores/bundled-cores/src/main/jniLibs/`. Prefer bumping the submodule or using that
script; do not hand-edit the `.so` files.

## Modules

- `lemuroid-app` — the app: mobile UI (`app/mobile`, Compose + some XML), shared UI/game logic
  (`app/shared`), Dagger wiring, settings.
- `retrograde-app-shared` — core library (`com.swordfish.lemuroid.lib`): Room database, game
  system/core definitions, storage/SAF, saves, core updates.
- `lemuroid-touchinput` — Compose touch controller (`com.swordfish.touchinput.controller`,
  uses `-Xcontext-receivers`).
- `lemuroid-metadata-libretro-db` — libretro-db metadata provider.
- `retrograde-util` — shared utilities.
- `lemuroid-app-ext-free`, `lemuroid-app-ext-play` — flavor-specific core updater, review, and
  save-sync implementations. Both use namespace `com.swordfish.lemuroid.ext`; only one is on the
  classpath per flavor, so do not reference both.
- `baselineprofile` — baseline profile generator and startup macrobenchmarks (instrumentation).
- `lemuroid-cores` submodule / `bundled-cores` — prebuilt libretro cores.

## Architecture constraints

- Dagger 2 + kapt, not Hilt. `LemuroidApplication` extends `DaggerApplication`; bind activities and
  services through `LemuroidApplicationModule` with `@ContributesAndroidInjector`.
- Games run in a separate `:game` process. `LemuroidApplication` chooses `MainProcessInitializer`
  or `GameProcessInitializer` based on `isMainProcess()`. WorkManager/UI-only work must not run in
  the game process.
- Adding a system/core usually touches `SystemID`/`CoreID`, `GameSystem.SYSTEMS`, string
  resources, a `lemuroid_core_<name>` dynamic feature, the `bundled-cores` symlink, and possibly
  core selection/update logic.
- Room DB is `RetrogradeDatabase` v10 with `fallbackToDestructiveMigration()`. Add migrations in
  `retrograde-app-shared/.../db/dao/Migrations.kt` and keep exported schemas under
  `retrograde-app-shared/schemas/`.
- Translations are Crowdin-managed (`crowdin.yml`). Do not hand-edit `values-*` translation files.
- Release builds use `release.jks` (gitignored); debug uses the committed `debug.keystore`.

## Verification

There are no JVM/unit test source sets. Do not claim tests pass.

- CI (`.github/workflows/checkstyle.yml`): `./gradlew assembleDebug ktlintCheck` on JDK 17.
- Formatting: 4 spaces, 120 columns, final newline, `ktlint`. Run `./gradlew ktlintFormat`.
- `./gradlew ktlintCheck assembleDebug` builds all four debug variants. A transient
  `packagePlayBundleDebug` failure was seen once; retry before debugging packaging.
- A full build is the real compile check: preferably `./gradlew assembleFreeBundleDebug` (or the
  variant matching your change), not just `compile*`.

## Release

Pushing a tag runs `.github/workflows/publish.yml` and builds `assembleFreeDynamic`, which requires
the release keystore secrets. Bump `versionCode`/`versionName` in `lemuroid-app/build.gradle.kts`
and keep the `lemuroid-cores` submodule tag aligned with `versionName` (see the comment there).
