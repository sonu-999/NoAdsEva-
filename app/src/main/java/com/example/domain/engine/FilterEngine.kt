package com.example.domain.engine

import com.example.domain.model.TrackerCategory
import java.io.BufferedReader

data class DomainRuleEntry(
    val category: TrackerCategory,
    val sourceName: String,
)

data class DomainEvaluation(
    val domain: String,
    val isBlocked: Boolean,
    val category: TrackerCategory,
    val matchedRule: String?,
    val sourceName: String,
)

class FilterEngine {

    private data class EngineSnapshot(
        val allowlist: Set<String> = emptySet(),
        val customBlocklist: Set<String> = emptySet(),
        val blockedDomains: Map<String, DomainRuleEntry> = emptyMap(),
    )

    @Volatile
    private var snapshot = EngineSnapshot()

    val activeRuleCount: Int
        get() = snapshot.blockedDomains.size + snapshot.customBlocklist.size

    fun updateSnapshot(
        allowlist: Set<String>,
        customBlocklist: Set<String>,
        blockedDomains: Map<String, DomainRuleEntry>,
    ) {
        snapshot = EngineSnapshot(
            allowlist = allowlist,
            customBlocklist = customBlocklist,
            blockedDomains = blockedDomains,
        )
    }

    fun evaluateDomain(rawDomain: String): DomainEvaluation {
        val domain = normalizeDomain(rawDomain) ?: return DomainEvaluation(
            domain = rawDomain,
            isBlocked = false,
            category = TrackerCategory.ALLOWED,
            matchedRule = null,
            sourceName = "Invalid Host",
        )
        val current = snapshot

        // 1. User allowlist always takes precedence (including parent domain matches)
        findMatchingDomain(domain, current.allowlist)?.let { matched ->
            return DomainEvaluation(
                domain = domain,
                isBlocked = false,
                category = TrackerCategory.ALLOWED,
                matchedRule = matched,
                sourceName = "User Allowlist",
            )
        }

        // 2. User custom blocklist
        findMatchingDomain(domain, current.customBlocklist)?.let { matched ->
            return DomainEvaluation(
                domain = domain,
                isBlocked = true,
                category = TrackerCategory.CUSTOM_BLOCK,
                matchedRule = matched,
                sourceName = "Custom Blocklist",
            )
        }

        // 3. AdAway & community filter sources
        var candidate: String? = domain
        while (candidate != null) {
            current.blockedDomains[candidate]?.let { entry ->
                return DomainEvaluation(
                    domain = domain,
                    isBlocked = true,
                    category = entry.category,
                    matchedRule = candidate,
                    sourceName = entry.sourceName,
                )
            }
            val dot = candidate.indexOf('.')
            candidate = if (dot > 0 && dot < candidate.length - 1) {
                candidate.substring(dot + 1)
            } else {
                null
            }
        }

        return DomainEvaluation(
            domain = domain,
            isBlocked = false,
            category = TrackerCategory.ALLOWED,
            matchedRule = null,
            sourceName = "Clean DNS",
        )
    }

    private fun findMatchingDomain(domain: String, set: Set<String>): String? {
        if (set.isEmpty()) return null
        var candidate: String? = domain
        while (candidate != null) {
            if (set.contains(candidate)) return candidate
            val dot = candidate.indexOf('.')
            candidate = if (dot > 0 && dot < candidate.length - 1) {
                candidate.substring(dot + 1)
            } else {
                null
            }
        }
        return null
    }

    companion object {
        private val IGNORED_HOSTS = setOf(
            "localhost",
            "localhost.localdomain",
            "local",
            "broadcasthost",
            "ip6-localhost",
            "ip6-loopback",
            "ip6-localnet",
            "ip6-mcastprefix",
            "ip6-allnodes",
            "ip6-allrouters",
            "ip6-allhosts",
            "0.0.0.0",
        )

        fun normalizeDomain(input: String): String? {
            val cleaned = input.trim().lowercase().trimEnd('.')
            if (cleaned.isEmpty() || cleaned.length > 253) return null
            if (cleaned in IGNORED_HOSTS) return null
            if (!cleaned.contains('.')) return null
            if (cleaned.any { it.isWhitespace() || it == '/' || it == ':' }) return null
            return cleaned
        }

        /**
         * Parses standard hosts lines (`0.0.0.0 example.com`, `127.0.0.1 example.com`),
         * AdGuard/ABP rules (`||example.com^`), and raw domain lines.
         */
        fun parseHostsLines(reader: BufferedReader): List<String> {
            val result = ArrayList<String>(4096)
            reader.forEachLine { rawLine ->
                val commentIdx = rawLine.indexOf('#')
                val noComment = if (commentIdx >= 0) rawLine.substring(0, commentIdx) else rawLine
                val trimmed = noComment.trim()
                if (trimmed.isEmpty() || trimmed.startsWith("!") || trimmed.startsWith("[")) {
                    return@forEachLine
                }

                val extracted = when {
                    trimmed.startsWith("||") -> {
                        val end = trimmed.indexOfAny(charArrayOf('^', '$', '/'), startIndex = 2)
                        if (end > 2) trimmed.substring(2, end) else trimmed.substring(2)
                    }
                    trimmed.startsWith("@@") -> return@forEachLine // exception rule
                    else -> {
                        val parts = trimmed.split(Regex("\\s+"))
                        when {
                            parts.size >= 2 && (
                                parts[0] == "0.0.0.0" ||
                                    parts[0] == "127.0.0.1" ||
                                    parts[0] == "::" ||
                                    parts[0] == "::1"
                                ) -> parts[1]
                            parts.size == 1 -> parts[0]
                            else -> null
                        }
                    }
                }

                extracted?.let { candidate ->
                    normalizeDomain(candidate)?.let { normalized ->
                        result.add(normalized)
                    }
                }
            }
            return result
        }

        fun categorizeDomain(domain: String, sourceCategoryTag: String): TrackerCategory {
            return when {
                domain.contains("facebook") ||
                    domain.contains("fbcdn") ||
                    domain.contains("instagram") ||
                    domain.contains("tiktok") ||
                    domain.contains("snapchat") ||
                    domain.contains("twitter") ||
                    domain.contains("ads-twitter") ||
                    domain.contains("linkedin") ||
                    domain.contains("licdn") ||
                    domain.contains("pinterest") ||
                    domain.contains("reddit") -> TrackerCategory.SOCIAL_TRACKER

                domain.contains("samsung") ||
                    domain.contains("miui") ||
                    domain.contains("xiaomi") ||
                    domain.contains("hicloud") ||
                    domain.contains("oneplus") ||
                    domain.contains("oppomobile") ||
                    domain.contains("diagmon") ||
                    domain.contains("nvidia") ||
                    domain.contains("device-metrics") -> TrackerCategory.OEM_TELEMETRY

                domain.contains("coinhive") ||
                    domain.contains("coin-hive") ||
                    domain.contains("authedmine") ||
                    domain.contains("crypto-loot") ||
                    domain.contains("webmine") ||
                    domain.contains("popads") ||
                    domain.contains("popcash") ||
                    domain.contains("exoclick") ||
                    domain.contains("trafficjunky") ||
                    sourceCategoryTag.contains("Malware", ignoreCase = true) -> {
                    if (domain.contains("ad") && !domain.contains("popad")) {
                        TrackerCategory.ADVERTISING
                    } else {
                        TrackerCategory.MALWARE_PHISHING
                    }
                }

                domain.contains("analytics") ||
                    domain.contains("telemetry") ||
                    domain.contains("metrics") ||
                    domain.contains("adjust.") ||
                    domain.contains("appsflyer") ||
                    domain.contains("branch.io") ||
                    domain.contains("app.link") ||
                    domain.contains("flurry") ||
                    domain.contains("mixpanel") ||
                    domain.contains("amplitude") ||
                    domain.contains("segment.") ||
                    domain.contains("sentry") ||
                    domain.contains("datadog") ||
                    domain.contains("bugsnag") ||
                    domain.contains("hotjar") ||
                    domain.contains("fullstory") ||
                    domain.contains("scorecardresearch") ||
                    domain.contains("moatads") ||
                    domain.contains("quantserve") ||
                    domain.contains("omtrdc") ||
                    domain.contains("demdex") ||
                    domain.contains("bluekai") ||
                    domain.contains("krxd") ||
                    domain.contains("liveramp") ||
                    domain.contains("clarity.ms") ||
                    domain.contains("app-measurement") ||
                    domain.contains("tagmanager") ||
                    domain.contains("kochava") ||
                    domain.contains("braze") ||
                    domain.contains("clevertap") ||
                    sourceCategoryTag.contains("Tracker", ignoreCase = true) -> TrackerCategory.ANALYTICS_TRACKER

                else -> TrackerCategory.ADVERTISING
            }
        }
    }
}
