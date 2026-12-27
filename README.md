# YourStatusDiscord

An Android application that detects the foreground app and publishes its display name as Discord Rich Presence through Discord's official Social SDK.

> **Project status:** Android multi-module scaffold and initial Miuix UI are committed. GitHub Actions is validating the first debug build. Foreground monitoring and Discord RPC are not implemented yet.

## Product goal

When monitoring is enabled, YourStatusDiscord detects the app currently in the foreground and updates Discord to show only:

- Activity type: **Playing**
- Activity name: **The foreground app's display name**

No details, state, timestamps, party data, buttons, or custom artwork are part of the initial release.

## Official Discord integration

The implementation will use the official Discord Social SDK Android Rich Presence RPC transport (SDK 1.10+), which supports publishing Rich Presence without an OAuth authentication flow when the Discord Android app is installed and signed in.

The app must use a registered Discord Application ID. It must never request or handle Discord user tokens.

Official documentation:
- [Setting Rich Presence](https://docs.discord.com/developers/discord-social-sdk/development-guides/setting-rich-presence)
- [Social SDK release notes](https://discord.com/developers/docs/social-sdk/release_notes.html)
- [OAuth2 scopes](https://docs.discord.com/developers/discord-social-sdk/core-concepts/oauth2-scopes)

## UI

The interface will use **Miuix for Android Compose** (the Compose Miuix project), not legacy Xiaomi MIUI Android Views.

Official setup guide: https://compose-miuix-ui.github.io/miuix/guide/getting-started

Miuix is currently documented as experimental; dependency versions and APIs must be verified before implementation and builds.

## Planned screens

- **Home:** Discord connection, monitoring state, current foreground app, permission status, and quick actions.
- **Settings:** Language, theme, monitoring behavior, exclusions, Discord configuration, notifications, privacy, and diagnostics.
- **Onboarding:** Explain and guide the user through required setup.
- **About:** Version, licenses, and repository information.

Initial languages: English and Arabic, including full RTL support.

## Android permissions and behavior

- Usage Access is required to identify the foreground application.
- A foreground service and persistent notification will be used for ongoing monitoring where permitted by Android.
- Boot startup is optional and must follow Android platform restrictions.
- No Root, Shizuku, Accessibility Service, hidden APIs, or external backend is required.

## Development status

See [Technical baseline](docs/TECHNICAL_BASELINE.md) for verified integration decisions, constraints, and implementation gates.

The repository currently contains the Android Gradle project, modular feature/core boundaries, the initial Home and Settings UI, Arabic/English session language switching, theme selection, and Android CI. Foreground monitoring and Discord RPC remain upcoming phases. A successful source build will not be treated as proof of Discord integration; actual Rich Presence must be verified on a physical Android device.
