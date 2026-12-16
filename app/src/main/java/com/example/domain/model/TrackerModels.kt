package com.example.domain.model

enum class TrackerCategory(
    val displayName: String,
    val shortLabel: String,
) {
    ADVERTISING("Advertising", "Ads"),
    ANALYTICS_TRACKER("Analytics & Trackers", "Trackers"),
    SOCIAL_TRACKER("Social Pixels", "Social"),
    OEM_TELEMETRY("Device Telemetry", "Telemetry"),
    MALWARE_PHISHING("Malware & Adware", "Threats"),
    CUSTOM_BLOCK("Custom Rules", "Custom"),
    ALLOWED("Allowed Traffic", "Allowed");

    companion object {
        fun fromString(raw: String): TrackerCategory =
            entries.firstOrNull { it.name == raw } ?: ADVERTISING

        val blockedCategories: List<TrackerCategory> = listOf(
            ADVERTISING,
            ANALYTICS_TRACKER,
            SOCIAL_TRACKER,
            OEM_TELEMETRY,
            MALWARE_PHISHING,
            CUSTOM_BLOCK,
        )
    }
}

enum class AnalysisTimeRange(val label: String, val hours: Int) {
    HOUR_1("1H", 1),
    HOURS_24("24H", 24),
    DAYS_7("7D", 24 * 7),
    ALL_TIME("All", 24 * 365),
}

enum class UpstreamDnsProvider(
    val id: String,
    val label: String,
    val address: String,
    val subtitle: String,
) {
    CLOUDFLARE("cloudflare", "Cloudflare", "1.1.1.1", "Fast privacy-first resolver"),
    QUAD9("quad9", "Quad9", "9.9.9.9", "Threat & malware blocking DNS"),
    ADGUARD("adguard", "AdGuard DNS", "94.140.14.14", "Secondary DNS-level ad filtering"),
    GOOGLE("google", "Google DNS", "8.8.8.8", "Global low-latency resolver");

    companion object {
        fun fromAddress(address: String): UpstreamDnsProvider =
            entries.firstOrNull { it.address == address } ?: CLOUDFLARE
    }
}

enum class ThemeModePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class SurfaceMode(
    val label: String,
    val subtitle: String,
) {
    PURE_BLACK_AMOLED("AMOLED", "True #000000 pitch-black base"),
    FROST_WHITE("Frost White", "Clean bright optical glass"),
    DEEP_SLATE_DARK("Deep Slate", "Rich midnight slate dark"),
    SYSTEM_ADAPTIVE("Adaptive", "Follows system light or dark"),
}

enum class AppColorPalette(
    val label: String,
    val subtitle: String,
) {
    DYNAMIC_ACCENT("App Accent", "Adapts to shield protection state"),
    MATERIAL_YOU("Material You", "Dynamic wallpaper palette"),
    CATPPUCCIN("Catppuccin", "Mocha & Latte pastel harmony"),
    TOKYO_NIGHT("Tokyo Night", "Neon indigo, cyan & violet"),
    NORD("Nord", "Arctic frost blue & aurora"),
    DRACULA("Dracula", "Vibrant violet, pink & cyan"),
    GRUVBOX("Gruvbox", "Warm retro amber & sage"),
}
