<div align="center">
  <img src=".github/assets/noadseva-icon.png" alt="NoAdseva App Icon" width="128" height="128" />
  <h1>NoAdseva — Android Ads Blocker, Trackers Blocker & AdAway DNS Shield</h1>
  <p>
    <strong>No-Root Android Ad Blocker & Tracker Blocker powered by AdAway Hosts Lists, Material 3 Expressive UI, and Real-Time Traffic Analysis</strong>
  </p>
  <p>
    <a href="../../actions/workflows/build-apk.yml"><img src="https://img.shields.io/badge/Build%20APK-GitHub%20Actions-0D2B24?style=for-the-badge&logo=githubactions&logoColor=white" alt="Build APK with GitHub Actions" /></a>
    <img src="https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 7.0+" />
    <img src="https://img.shields.io/badge/UI-Material%203%20Expressive-5ADBBC?style=for-the-badge&logo=materialdesign&logoColor=0D2B24" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Engine-AdAway%20%2B%20Local%20DNS%20VPN-1E293B?style=for-the-badge" alt="AdAway DNS Engine" />
  </p>
</div>

---

**NoAdseva** is a modern, open-source **Android ads blocker** and **trackers blocker** built with **Jetpack Compose** and **Material 3 Expressive**. Inspired by and compatible with **AdAway** blocklists, NoAdseva uses a zero-root local Android `VpnService` DNS filter to stop mobile ads, behavioral trackers, social pixels, OEM device telemetry, and adware across all apps and browsers—complete with a real-time **Analysis** tab and wallpaper-adaptive Material You theming.

## Why NoAdseva?

Looking for a modern **AdAway alternative**, **no-root Android ad blocker**, or **app tracker blocker** with real-time visibility? NoAdseva combines AdAway's trusted community hosts lists with a fast on-device DNS firewall and interactive analytics:

- **AdAway-Compatible Blocklist Engine**: Built-in support for `AdAway Official Hosts`, `StevenBlack Unified (Ads + Malware)`, `Perflyst Android Tracking`, `Peter Lowe's Ad & Tracker List`, `HaGeZi Multi Light`, `Dan Pollock (SomeoneWhoCares)`, plus custom GitHub raw hosts and AdGuard/ABP (`||domain^`) filter URLs.
- **No-Root Device-Wide Protection**: Uses Android's local `VpnService` DNS tunnel (`10.111.222.1`) to intercept and block ad/tracker DNS queries system-wide without root access or draining battery.
- **Real-Time Analysis Tab & Charts**:
  - Live blocked vs. allowed query counters with animated block-efficiency gauge
  - Interactive time-series blocking activity charts (`1H`, `24H`, `7D`, `All`)
  - Category breakdown (`Advertising`, `Analytics & Trackers`, `Social Pixels`, `Device Telemetry`, `Malware & Adware`, `Custom Rules`)
  - Top blocked domains leaderboard and live DNS query feed with one-tap allow/block actions
- **Material 3 Expressive Design**:
  - Wallpaper-driven **Material You Dynamic Color** (with Light, Dark, and System theme modes)
  - Spring-physics motion transitions, expressive shield orb animations, morphing loading indicator, split buttons, and adaptive `NavigationBar` / `NavigationRail` layouts
- **Live Domain Inspector & Custom Rules**: Test any domain directly against the filter engine and manage personal Allowlist / Blocklist overrides.

---

## Included AdAway & Tracker Blocking Lists

| Filter Source | Focus | Format |
| --- | --- | --- |
| **AdAway Core + Mobile Shield** | Bundled offline mobile ad networks, SDK trackers & OEM telemetry | Hosts (Offline) |
| **AdAway Official Hosts** | Primary AdAway community mobile ad & tracker hosts (`AdAway/adaway.github.io`) | Hosts |
| **StevenBlack Unified Hosts** | Consolidated adware, ad servers, and malware domains | Hosts |
| **Android Tracking & Telemetry** | Mobile attribution, app analytics, and Android SDK trackers | Domain / Hosts |
| **Peter Lowe's Ad & Tracker List** | Low false-positive ad server and pixel blocking | Hosts |
| **HaGeZi Multi Light** | Expanded DNS blocklist for ads, trackers, and native OS telemetry | Hosts |
| **Dan Pollock's Hosts** | Privacy protection against adware and behavioral tracking | Hosts |

---

## Download or Compile APK via GitHub Actions

No local Android Studio setup required—every push to `main`/`master` or manual workflow run compiles the APK automatically in GitHub Actions:

1. Open the **Actions** tab in this GitHub repository.
2. Select the **Build NoAdseva APK** workflow (or click **Run workflow**).
3. Download **`NoAdseva-debug-apk`** (`NoAdseva-debug.apk`) from the workflow run **Artifacts** section.
4. For tagged releases (`v*`), GitHub Releases automatically attaches the compiled APKs.

### Build Locally

```bash
chmod +x gradlew
./gradlew :app:testDebugUnitTest
./gradlew assembleDebug
```

The compiled APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Upstream DNS Providers Supported

- **Cloudflare (`1.1.1.1`)** — Fast privacy-first DNS resolver
- **Quad9 (`9.9.9.9`)** — Threat & malware-blocking resolver
- **AdGuard DNS (`94.140.14.14`)** — Secondary DNS-level ad filtering
- **Google DNS (`8.8.8.8`)** — Low-latency global resolver

---

## Recommended GitHub Repository Topics (for Search Discoverability)

`adaway` `ad-blocker` `ads-blocker` `tracker-blocker` `trackers-blocker` `android-adblocker` `dns-blocker` `hosts-blocker` `privacy` `material-3-expressive` `jetpack-compose` `android` `kotlin` `vpnservice` `no-root`
