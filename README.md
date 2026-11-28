# BCF Report (Android)

Android Jetpack Compose rewrite of `BCF-TG-REPORT` (`raiful117/BCF-TG-REPORT`), preserving the session management, channel intel lookup, and report dispatch workflows in a native Material 3 interface.

## Features

- **Mixed / Multi-Channel Reporting**: Switch seamlessly between **Mixed (All)**, **Direct Web** (`telegram.org/support`), **Email Report**, and **Session API** (MTProto)—without requiring `api_id` or `api_hash` for Web or Email reports.
- **Direct Web Support (`telegram.org/support`)**: Opens the official Telegram Support form in an in-app WebView with a **Random Gmail** generator and one-tap form auto-fill.
- **Email Moderation Reports**: Automatically routes reports to Telegram moderation addresses (`abuse@telegram.org`, `stopca@telegram.org`, `dmca@telegram.org`, `support@telegram.org`) with a **Mix All Emails** option and native Email/Gmail composer launch.
- **Session Manager (`Sessions`)**: Store Telegram session profiles (`name`, `api_id`, `api_hash`, `phone`), walk through OTP and 2FA login verification steps, and manage saved sessions locally via Room.
- **Target Intel (`Report`)**: Resolve Telegram `@username` entities and `https://t.me/<channel>/<post_id>` post links, fetching live public channel/group/user/bot metadata (`Title`, `Username`, `Type`, `ID`, `Members`, `About`) from `t.me` with offline preview fallback.
- **Report Engine**: Select from all 10 Telegram TL report reason presets (`InputReportReason*`), configure 1–500 report counts, attach evidence comments, monitor real-time dispatch logs with `FloodWait` auto-backoff, interrupt runs cleanly, and review recent dispatch history.
- **Operator Guide (`Guide`)**: Direct links to `BLACK_CYBER_FORCE` and `@BcS_RaiFuL`, `my.telegram.org` API credential walkthrough, report path documentation, and troubleshooting notes.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3 (`WindowSizeClass` adaptive bottom bar / navigation rail)
- **Persistence**: Room (`sessions` and `report_runs`) with KSP
- **Navigation**: Navigation Compose with `@Serializable` type-safe routes
- **Build**: Gradle (Kotlin DSL), AGP 9.1.1, Compile/Target SDK 36, Min SDK 26

## Notes & Limitations

- Target Intel performs live HTTPS lookups against `https://t.me/<handle>`.
- Native MTProto TCP transport (`telethon`) is not available as a pure-Kotlin drop-in on Android; `DefaultTelegramGateway` currently implements the auth/report state machine in protocol simulation mode with a `TODO` hook for TDLib JNI integration.
