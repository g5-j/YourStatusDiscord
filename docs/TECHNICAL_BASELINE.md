# Technical Baseline

Last reviewed: 2026-12-27

This document records decisions verified against official documentation. It deliberately separates confirmed capabilities from implementation work that has not yet been completed.

## 1. Discord Rich Presence

### Confirmed

Discord's official Social SDK documentation states:

- Rich Presence RPC without authentication is supported on Android starting with Social SDK 1.10.
- The Discord Android app must be installed and signed in.
- The integrating application must be registered and have a valid Application ID.
- The direct RPC flow sets the Application ID and calls `Client::UpdateRichPresence`; it does not require the OAuth `Client::Connect` flow.
- `Activity::SetName` can override the displayed activity name.
- The activity type should be `ActivityTypes::Playing`.

Official references:
- https://docs.discord.com/developers/discord-social-sdk/development-guides/setting-rich-presence
- https://discord.com/developers/docs/social-sdk/release_notes.html

### Important distinction

The Social SDK's default presence OAuth scopes (`openid` and `sdk.social_layer_presence`) apply to authenticated Social SDK features. They are not required for the documented unauthenticated Android Rich Presence RPC path.

### Target activity payload

- Type: Playing
- Name: foreground application's user-visible label
- Details: unset
- State: unset
- Timestamps: unset
- Assets: unset
- Party: unset
- Buttons: unset

The implementation must verify the actual Android SDK package and RPC transport APIs. Do not invent Java/Kotlin bindings for a C++ API. If the SDK exposes the relevant client only through native C++, use a small, isolated JNI bridge and keep native SDK code out of UI and monitoring modules.

### SDK distribution gate

Before writing integration code:

1. Confirm the currently available official Social SDK package/version.
2. Confirm its Android package layout, ABI support, headers, libraries, and licensing/distribution terms.
3. Confirm the Android RPC initialization and lifecycle requirements.
4. Confirm whether the SDK supplies a supported Android Java/Kotlin wrapper or requires JNI.
5. Do not commit proprietary SDK binaries unless the official license explicitly permits redistribution.

If the SDK package cannot be obtained from the repository environment, keep the integration behind an interface and document the exact external setup required. Do not substitute a reverse-engineered Discord protocol.

## 2. Miuix UI

The official Compose Miuix getting-started guide documents Android Compose artifacts using Maven Central coordinates:

- `top.yukonga.miuix.kmp:miuix-ui-android:<version>`
- `top.yukonga.miuix.kmp:miuix-preference-android:<version>`
- `top.yukonga.miuix.kmp:miuix-icons-symbol-android:<version>`

The guide describes Miuix as experimental and warns that APIs may change.

Official guide:
https://compose-miuix-ui.github.io/miuix/guide/getting-started

Implementation requirements:
- Verify the latest compatible published version at implementation time.
- Use Miuix components and theme APIs from the selected version.
- Do not confuse Compose Miuix with legacy Xiaomi MIUI Android View libraries.
- Do not silently replace Miuix with Material 3 if integration fails; report the exact compatibility blocker first.

## 3. Foreground application detection

Use Android's public `UsageStatsManager` APIs and request Usage Access through system settings.

Requirements:
- Check access before querying usage events.
- Resolve the package's user-visible label through `PackageManager`.
- Ignore YourStatusDiscord itself.
- Handle screen-off, home/launcher, lock-screen, and missing package-label cases.
- Use bounded event processing or a measured polling interval; avoid tight loops.
- Do not collect or upload the installed-app inventory.

Android API reference:
https://developer.android.com/reference/android/app/usage/UsageStatsManager

## 4. Background execution

Use a foreground service only while monitoring is enabled and show a persistent notification with a stop action.

Before implementation, verify current target-SDK requirements for foreground service types, permissions, notification behavior, and boot restrictions.

The app must not claim uninterrupted monitoring is guaranteed. Android, OEM battery management, force-stop behavior, and user restrictions can stop background work.

## 5. Proposed module boundaries

The project should remain modular without creating modules that add no real value:

- `:app` — application entry point, navigation host, dependency wiring.
- `:core:common` — shared models and small utilities.
- `:core:design` — Miuix theme and reusable UI elements.
- `:core:preferences` — persistent user settings and language preference.
- `:core:monitoring` — Usage Access checks and foreground-app detection.
- `:core:discord` — isolated Discord Social SDK/JNI integration.
- `:feature:home` — dashboard.
- `:feature:settings` — settings screens.
- `:feature:onboarding` — first-run setup.
- `:feature:about` — app and license information.

Use MVVM, Kotlin Coroutines, and Flow where appropriate. Keep platform services and native SDK code behind interfaces.

## 6. Initial release acceptance gates

1. App installs and launches on a physical Android device.
2. Miuix theme and components render correctly.
3. Home and Settings navigation work.
4. English/Arabic switching works and Arabic is RTL.
5. Usage Access onboarding and permission-state detection work.
6. Foreground app changes are detected without tight polling.
7. Discord RPC connects through the official Android Social SDK path.
8. Discord shows only the foreground app name as the Playing activity name.
9. Switching apps updates the name; stopping monitoring clears it when configured.
10. Service and notification behavior comply with the target Android version.
11. Tests pass and an installable APK is produced.
12. Actual Rich Presence is verified against a signed-in Discord Android client.

## 7. Current repository state

The repository was confirmed accessible and empty at initial inspection. The first implementation commits now add a multi-module Android project, Kotlin/Compose build configuration, Miuix theme integration, initial Home and Settings screens, and GitHub Actions build automation.

The first CI run is in progress. No Gradle wrapper JAR, Discord SDK binaries, or APK are committed. CI installs Gradle 8.13 directly; local wrapper generation is deferred until the first CI build confirms the selected toolchain. Discord SDK integration remains gated on obtaining and verifying the official Android SDK package.
