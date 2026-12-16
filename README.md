<div align="center">
  <picture>
    <source srcset=".github/assets/noadseva-icon.png" type="image/png" />
    <img src=".github/assets/noadseva-icon.png" alt="NoAdseva shield app icon for Android DNS filtering" width="112" height="112" />
  </picture>
  <h1>NoAdseva — Android Ad, Tracker &amp; DNS Blocker</h1>
  <p><strong>An on-device, no-root DNS shield for blocking unwanted ads, trackers, and telemetry on Android.</strong></p>
  <p>Built with Kotlin and Jetpack Compose for Android 7.0 and newer.</p>
  <p>
    <a href="https://github.com/sonu-999/NoAdsEva-/releases/latest/download/app-release.apk"><strong>Download APK</strong></a>
    &nbsp;·&nbsp;
    <a href="https://github.com/sonu-999/NoAdsEva-/releases">All releases</a>
    &nbsp;·&nbsp;
    <a href="#faq">FAQ</a>
    &nbsp;·&nbsp;
    <a href="https://github.com/sonu-999/NoAdsEva-/issues">Report an issue</a>
  </p>
  <p>
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&amp;logoColor=white" alt="Supports Android 7.0 and newer" />
    <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&amp;logoColor=white" alt="Written in Kotlin 2" />
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&amp;logoColor=white" alt="Interface built with Jetpack Compose" />
    <a href="https://github.com/sonu-999/NoAdsEva-/actions/workflows/android.yml"><img src="https://github.com/sonu-999/NoAdsEva-/actions/workflows/android.yml/badge.svg" alt="Android CI build status" /></a>
  </p>
</div>

---

NoAdseva is an open-source Android ad blocker and tracker blocker that uses Android's local `VpnService` API to filter DNS requests. You can combine bundled and community host lists with custom allow and block rules, inspect DNS activity, and choose an upstream resolver. NoAdseva does **not** create a remote VPN connection or route all internet traffic through a third-party VPN server.

## Features

- **No-root DNS blocking:** Uses Android's system VPN permission for device-wide DNS filtering.
- **AdAway-compatible filter sources:** Start with bundled and community hosts lists, or add custom hosts and AdGuard-style rules.
- **Custom allow and block rules:** Override a domain, add personal exceptions, and inspect matches against the active filter engine.
- **Real-time analysis:** Review blocked and allowed requests, category breakdowns, trends, top domains, and recent DNS activity.
- **Configurable upstream DNS:** Choose Cloudflare, Quad9, AdGuard DNS, or Google DNS.
- **Material You and expressive themes:** Customize dynamic or preset palettes, surfaces, glass effects, AMOLED appearance, and motion.

## Download and install

1. Open the **[latest GitHub release](https://github.com/sonu-999/NoAdsEva-/releases/latest)**.
2. Download `app-release.apk` and install it.
3. Android may ask you to allow installation from your browser or file manager.
4. Open NoAdseva, enable the shield, and approve Android's local VPN connection prompt.
5. In **Filters**, review the enabled lists and sync sources. In **Analysis**, inspect DNS activity.

The VPN permission is required by Android to run the local DNS filter. It does not mean NoAdseva runs a remote VPN service.

## How NoAdseva works

1. Android sends DNS packets to NoAdseva's local VPN interface.
2. The on-device filter engine evaluates the domain against the user allowlist, custom blocklist, and enabled host sources.
3. Your allowlist takes precedence. A blocked match receives a local blocked DNS response.
4. Allowed requests are forwarded to the selected upstream resolver over UDP.
5. Query outcomes are written locally to Room and displayed in the app's analysis screens.

### Privacy and limitations

- DNS decisions and query history are handled on-device; history is stored in the app's local Room database.
- Allowed DNS requests use plaintext UDP, so a selected public resolver can see queried domains. Review the resolver's privacy policy before use.
- DNS filtering cannot remove ads loaded from the same domain as the main content. Apps that use their own DNS resolver may bypass system DNS filtering.
- Filter lists can block legitimate domains. Use allow rules or disable the responsible source to resolve false positives.
- This app does not inspect web page content, and it does not guarantee malware detection or complete tracker removal.

## Included filter sources

| Source | Purpose | Default |
| --- | --- | :---: |
| Bundled offline hosts | Ad, mobile SDK, telemetry, and tracker domains | On |
| [AdAway Official Hosts](https://github.com/AdAway/adaway.github.io) | Community-maintained mobile ad and tracker hosts | On |
| [StevenBlack Unified Hosts](https://github.com/StevenBlack/hosts) | Consolidated adware and malware hosts | On |
| [Android Tracking & Telemetry](https://github.com/Perflyst/PiHoleBlocklist) | Android SDK analytics and device telemetry | On |
| [Peter Lowe's Ad & Tracker List](https://pgl.yoyo.org/adservers/) | Ad servers and tracking pixels | On |
| [HaGeZi Multi Light](https://github.com/hagezi/dns-blocklists) | Expanded ads, trackers, and telemetry | Optional |
| [Dan Pollock's Hosts](https://someonewhocares.org/hosts/) | Adware and behavioral tracking | Optional |

Custom sources accept standard hosts lines, raw domain lists, and AdGuard-style rules such as `||example.com^`.

## Configure custom filter sources

1. Open **Filters** in the app.
2. Choose **Add Hosts URL**.
3. Enter a descriptive name and a direct HTTPS URL to the list.
4. Choose **Add & Sync**.
5. Confirm the list appears in the source list and is enabled.

Example supported entries:

```text
0.0.0.0 ads.example.com
127.0.0.1 tracker.example.com
||social-pixels.example^
```

Use only filter-list URLs you trust. Downloaded text is stored locally and parsed as domain rules, not executable code.

## Build from source

**Requirements:** JDK 17, Android SDK 35, Android SDK Build Tools 35.0.0, and Android Studio or the command-line Android SDK.

```bash
git clone https://github.com/sonu-999/NoAdsEva-.git
cd NoAdsEva-
chmod +x gradlew
./gradlew :app:testDebugUnitTest
./gradlew assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

For a release build:

```bash
./gradlew assembleRelease
```

The project uses Kotlin, Jetpack Compose, Room, OkHttp, Gradle, Android `VpnService`, and Android DataStore.

## Architecture

```text
app/src/main/java/com/example/
├── data/
│   ├── local/         Room database and DAOs
│   ├── preferences/   DataStore settings
│   └── repository/    Filter sources and DNS activity
├── domain/
│   ├── engine/        Domain normalization and rule matching
│   └── model/         Filter, DNS, and theme models
├── ui/
│   ├── screens/       Shield, analysis, filters, rules, and theme UI
│   └── theme/         Compose and palette configuration
└── vpn/
    ├── DnsPacketCodec.kt
    └── ShieldVpnService.kt
```

## FAQ

### Does NoAdseva require root?

No. It uses Android's local `VpnService` API and does not require a rooted device.

### Does NoAdseva work as a remote VPN?

No. The app creates a local DNS filtering tunnel. It does not provide a remote VPN server or change your public IP address.

### Why does Android show a VPN connection warning?

Android uses the VPN permission for local packet interception and DNS filtering. Approving it enables NoAdseva to inspect and block DNS packets on-device.

### Why is an app or website still showing ads?

The domain may be first-party, loaded through an app's own DNS-over-HTTPS resolver, or served from a domain not present in an enabled filter list. Check **Analysis** for allowed requests and update or expand the filter sources.

### Why is a site or app broken?

A host list may contain a false positive. Open **Rules**, add the domain to the allowlist, or disable the source that introduced the match.

### Which DNS provider should I use?

Cloudflare and Google are general-purpose resolvers. Quad9 and AdGuard provide additional DNS-level threat or filtering behavior. Compare each provider's privacy and availability policies before selecting it.

### Is DNS over HTTPS or DNS over TLS supported?

No. The current upstream resolver flow sends standard plaintext DNS over UDP. See the privacy and limitations section for the security implications.

## Troubleshooting

- If the shield cannot start, confirm Android has granted the VPN permission and that no other VPN app is blocking a second local tunnel.
- If a list does not download, confirm the URL is publicly accessible over HTTPS and ends in a text hosts or domain list.
- If a new rule is not applied, use the app's refresh or sync action and restart the shield if prompted.
- If a build fails, verify JDK 17 and Android SDK platform/build tools 35 are installed.
- For source or build issues, run `./gradlew :app:testDebugUnitTest --stacktrace`.

## Contributing

Bug reports, feature proposals, and pull requests are welcome. For larger changes, open an issue first to discuss compatibility and scope.

Include the Android version, app version, steps to reproduce, and redacted relevant logs. Do not include device identifiers, queried personal domains, API credentials, or private host-list URLs.

## Security

For vulnerability reporting guidance and supported reporting channels, see [SECURITY.md](./SECURITY.md). Do not publish private security findings in a public issue.

## License

This repository currently has no license file. Until a license is added, the existing source is not granted a reuse or redistribution license. Adding a license is required before projects, vendors, or packagers can safely use the code.

---

<div align="center">
  <sub>Built with Kotlin and Jetpack Compose · <a href="https://github.com/sonu-999/NoAdsEva-/stargazers">Star NoAdseva on GitHub</a></sub>
</div>
