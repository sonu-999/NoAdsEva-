<div align="center">
  <img src="public/noadseva-icon.png" alt="NoAdseva Icon" width="128" height="128" />
  <h1>NoAdseva — Ads Blocker, Trackers Blocker &amp; AdAway DNS Shield</h1>
  <p>
    <strong>React + TypeScript + Express DNS Filter Dashboard powered by AdAway Hosts Lists, Liquid Glass UI, and Real-Time Traffic Analysis</strong>
  </p>
</div>

---

**NoAdseva** is an open-source ads blocker and tracker blocker web application inspired by and compatible with **AdAway** blocklists. Built with **React**, **TypeScript**, **Tailwind CSS**, and **Express**, it features a live DNS filter engine, real-time **Analysis** charts, custom allow/block rule overrides, and a **Theme & Glass Studio** with 4 surface modes and 7 open-source color palettes.

## Key Features

- **AdAway-Compatible Blocklist Engine**: Supports bundled offline AdAway hosts (`adaway_expanded_hosts.txt`) plus remote syncing for `AdAway Official Hosts`, `StevenBlack Unified (Ads + Malware)`, `Perflyst Android Tracking`, `Peter Lowe's Ad & Tracker List`, `HaGeZi Multi Light`, `Dan Pollock (SomeoneWhoCares)`, and custom HTTPS hosts/ABP (`||domain^`) URLs via a built-in server proxy.
- **Live Domain Inspector & DoH Resolver**: Test any domain directly against the active filter engine and inspect upstream DNS-over-HTTPS resolution (`Cloudflare`, `Quad9`, `AdGuard DNS`, `Google DNS`).
- **Real-Time Analysis & Charts**:
  - Live blocked vs. allowed query counters with animated block-efficiency gauge
  - Interactive time-series blocking activity chart (`1H`, `24H`, `7D`, `All`)
  - Category breakdown (`Advertising`, `Analytics & Trackers`, `Social Pixels`, `Device Telemetry`, `Malware & Adware`, `Custom Rules`)
  - Top blocked domains leaderboard and live DNS query feed with one-tap allow/block actions
- **Liquid Glass & Theme Studio**:
  - 4 surface modes (`AMOLED #000000`, `Frost White`, `Deep Slate`, `Adaptive`)
  - 7 palettes (`App Accent`, `Material You`, `Catppuccin`, `Tokyo Night`, `Nord`, `Dracula`, `Gruvbox`)
  - Adjustable optical glass blur, tint opacity, AMOLED ambient glow, and reduced motion performance mode

## Development

```bash
npm install
npm run dev
```

Runs the Express + Vite server on `http://0.0.0.0:3000`.
