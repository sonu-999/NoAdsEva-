<div align="center">
  <img src=".github/assets/noadseva-icon.png" alt="NoAdseva app icon" width="112" height="112" />
  <h1>NoAdseva</h1>
  <p><strong>An on-device DNS shield for Android.</strong></p>
  <p>Block unwanted ad, tracking, and telemetry domains across your device — no root required.</p>
  <p>
    <a href="https://github.com/sonu-999/NoAdsEva-/releases/latest/download/app-release.apk">Download latest APK</a>
    ·
    <a href="https://github.com/sonu-999/NoAdsEva-/releases">All releases</a>
    ·
    <a href="https://github.com/sonu-999/NoAdsEva-/issues">Report an issue</a>
  </p>
  <p>
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0 and newer" />
    <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white" alt="Built with Kotlin" />
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose UI" />
    <a href="https://github.com/sonu-999/NoAdsEva-/actions/workflows/android.yml"><img src="https://github.com/sonu-999/NoAdsEva-/actions/workflows/android.yml/badge.svg" alt="Android CI status" /></a>
  </p>
</div>

---

NoAdseva filters DNS requests on your Android device using Android's local `VpnService` API. It checks requests against on-device host lists and your own rules, then lets you review activity in the app. It does **not** route all of your internet traffic through a VPN server.

## What you can do

- **Filter without root.** Use Android's system VPN permission to apply DNS filtering across apps and browsers.
- **Choose your sources.** Start with a bundled list, sync community-maintained lists, or add a custom hosts or AdGuard-style filter URL.
- **See what happened.** Explore blocked and allowed requests, recent activity, categories, trends, and frequently blocked domains.
- **Set your own rules.** Allow or block domains, inspect a domain against the active rules, and manage exceptions.
- **Choose an upstream DNS provider.** Select Cloudflare, Quad9, AdGuard DNS, or Google DNS.
- **Make it yours.** Customize light and dark surfaces, palettes, glass effects, and motion settings.

## Get started

1. **[Download the latest APK](https://github.com/sonu-999/NoAdsEva-/releases/latest/download/app-release.apk)** from GitHub Releases.
2. Install the APK. Android may ask you to allow installs from your browser or file manager.
3. Open NoAdseva and enable the shield. Android will show a system prompt to approve its local VPN connection.
4. Visit **Filters** to review enabled lists, then **Analysis** to explore DNS activity.

The VPN prompt is required by Android for local DNS filtering. NoAdseva does not provide a remote VPN endpoint.

## How DNS filtering works

1. Android sends DNS requests to NoAdseva's local VPN interface.
2. The on-device filter checks your allowlist, custom blocklist, and enabled filter sources. Your allowlist takes precedence.
3. A matching blocked domain receives a blocked DNS response. Other requests are forwarded to your selected upstream resolver.
4. Query outcomes are recorded locally and shown in the app's analysis screens.

### Privacy and limits

- DNS decisions and query history are handled on-device. Query history is stored in the app's local database.
- **Allowed DNS requests are sent over UDP to the resolver you select.** This version does not use encrypted DNS transport, so that resolver can see the domains you look up. Review the resolver's privacy policy before choosing one.
- This is DNS-level filtering: it cannot reliably remove ads served from the same domain as the content, and it does not inspect page content or other network traffic. Apps that use their own DNS resolver may bypass system DNS filtering.
- Filter lists can occasionally block a domain you need. Add an allow rule or disable the responsible list if something stops working.

## Included filter sources

| Source | Focus | Default |
| --- | --- | :---: |
| Bundled offline hosts | Ad, mobile SDK, telemetry, and tracker domains | On |
| [AdAway Official Hosts](https://github.com/AdAway/adaway.github.io) | Community-maintained mobile ads and trackers | On |
| [StevenBlack Unified](https://github.com/StevenBlack/hosts) | Consolidated adware and malware hosts | On |
| [Android Tracking & Telemetry](https://github.com/Perflyst/PiHoleBlocklist) | Android SDK analytics and device telemetry | On |
| [Peter Lowe's Ad & Tracker List](https://pgl.yoyo.org/adservers/) | Ad servers and tracking pixels | On |
| [HaGeZi Multi Light](https://github.com/hagezi/dns-blocklists) | Ads, trackers, and telemetry | Optional |
| [Dan Pollock's Hosts](https://someonewhocares.org/hosts/) | Adware and behavioral tracking | Optional |

Custom sources accept standard hosts files, raw domain lists, and AdGuard-style domain rules such as `||example.com^`.

## Build from source

**Requirements:** Android Studio or a compatible Android SDK installation, JDK 17, and the Android SDK platform/build tools configured for this project (API 35).

```bash
git clone https://github.com/sonu-999/NoAdsEva-.git
cd NoAdsEva-
chmod +x gradlew
./gradlew :app:testDebugUnitTest
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The project uses Kotlin, Jetpack Compose, Room, and Gradle.

## Project structure

```text
app/src/main/java/com/example/
├── data/          # Room database, preferences, and repository
├── domain/        # DNS filter engine and app models
├── ui/            # Compose screens, components, and theme
└── vpn/           # Android VPN service and DNS packet handling
```

## Contributing

Bug reports, thoughtful feature requests, and pull requests are welcome. For larger changes, open an issue first so the approach can be discussed. Please include the Android version, steps to reproduce, and relevant logs when reporting a bug; redact personal information and queried domains.

## License

This repository currently has no license file. Until a license is added, do not assume that the code may be reused, modified, or redistributed.

---

<div align="center">
  <sub>Built with Kotlin and Jetpack Compose · <a href="https://github.com/sonu-999/NoAdsEva-/stargazers">Star the project</a> if you find it useful</sub>
</div>
