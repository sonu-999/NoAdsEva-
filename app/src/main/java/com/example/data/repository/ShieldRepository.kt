package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.local.CategoryCountRow
import com.example.data.local.DnsQueryLogEntity
import com.example.data.local.DomainCountRow
import com.example.data.local.FilterSourceEntity
import com.example.data.local.ShieldDao
import com.example.data.local.UserRuleEntity
import com.example.domain.engine.DomainEvaluation
import com.example.domain.engine.DomainRuleEntry
import com.example.domain.engine.FilterEngine
import com.example.domain.model.TrackerCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.UUID
import java.util.concurrent.TimeUnit

class ShieldRepository(
    private val context: Context,
    private val dao: ShieldDao,
    val filterEngine: FilterEngine,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val cacheDir: File by lazy {
        File(context.filesDir, "filter_cache").apply { mkdirs() }
    }

    private val logChannel = Channel<DnsQueryLogEntity>(capacity = 256)

    private val _activeRuleCount = MutableStateFlow(0)
    val activeRuleCount: StateFlow<Int> = _activeRuleCount.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    init {
        scope.launch {
            val batch = ArrayList<DnsQueryLogEntity>(16)
            for (item in logChannel) {
                batch.add(item)
                while (batch.size < 16) {
                    val next = logChannel.tryReceive().getOrNull() ?: break
                    batch.add(next)
                }
                dao.insertLogs(batch.toList())
                batch.clear()
            }
        }
    }

    suspend fun initialize() = withContext(Dispatchers.IO) {
        val bundledDomains = readBundledHosts()
        val defaults = listOf(
            FilterSourceEntity(
                id = BUNDLED_SOURCE_ID,
                name = "AdAway Core + Mobile Shield",
                description = "Pre-bundled offline protection covering AdAway core ad servers, mobile ad SDKs, OEM telemetry, and cross-app trackers.",
                url = "https://raw.githubusercontent.com/AdAway/adaway.github.io/master/hosts.txt",
                categoryTag = "Core Offline",
                isBuiltIn = true,
                isEnabled = true,
                domainCount = bundledDomains.size,
                lastSyncedAt = System.currentTimeMillis(),
                lastSyncStatus = "Bundled",
            ),
            FilterSourceEntity(
                id = "adaway_official",
                name = "AdAway Official Hosts",
                description = "Primary community-curated mobile ad & tracker hosts list from the AdAway GitHub project.",
                url = "https://raw.githubusercontent.com/AdAway/adaway.github.io/master/hosts.txt",
                categoryTag = "AdAway Official",
                isBuiltIn = true,
                isEnabled = true,
                domainCount = cachedDomainCount("adaway_official"),
                lastSyncedAt = 0L,
                lastSyncStatus = if (cacheFile("adaway_official").exists()) "Cached" else "Ready to sync",
            ),
            FilterSourceEntity(
                id = "stevenblack_unified",
                name = "StevenBlack Unified Hosts",
                description = "Consolidated adware + malware hosts merging AdAway, MVPS, and Dan Pollock sources.",
                url = "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts",
                categoryTag = "Ads & Malware",
                isBuiltIn = true,
                isEnabled = true,
                domainCount = cachedDomainCount("stevenblack_unified"),
                lastSyncedAt = 0L,
                lastSyncStatus = if (cacheFile("stevenblack_unified").exists()) "Cached" else "Ready to sync",
            ),
            FilterSourceEntity(
                id = "perflyst_android",
                name = "Android Tracking & Telemetry",
                description = "Specialized Android SDK analytics, device telemetry, and mobile attribution blockers.",
                url = "https://raw.githubusercontent.com/Perflyst/PiHoleBlocklist/master/android-tracking.txt",
                categoryTag = "Mobile Trackers",
                isBuiltIn = true,
                isEnabled = true,
                domainCount = cachedDomainCount("perflyst_android"),
                lastSyncedAt = 0L,
                lastSyncStatus = if (cacheFile("perflyst_android").exists()) "Cached" else "Ready to sync",
            ),
            FilterSourceEntity(
                id = "peter_lowe",
                name = "Peter Lowe's Ad & Tracker List",
                description = "Compact, zero-false-positive list targeting ad servers and tracking pixels.",
                url = "https://pgl.yoyo.org/adservers/serverlist.php?hostformat=hosts&showintro=0&mimetype=plaintext",
                categoryTag = "Low False-Positive",
                isBuiltIn = true,
                isEnabled = true,
                domainCount = cachedDomainCount("peter_lowe"),
                lastSyncedAt = 0L,
                lastSyncStatus = if (cacheFile("peter_lowe").exists()) "Cached" else "Ready to sync",
            ),
            FilterSourceEntity(
                id = "hagezi_light",
                name = "HaGeZi Multi Light",
                description = "Expanded DNS blocklist covering ads, affiliate links, trackers, and native OS telemetry.",
                url = "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/hosts/light.txt",
                categoryTag = "Expanded Trackers",
                isBuiltIn = true,
                isEnabled = false,
                domainCount = cachedDomainCount("hagezi_light"),
                lastSyncedAt = 0L,
                lastSyncStatus = if (cacheFile("hagezi_light").exists()) "Cached" else "Optional",
            ),
            FilterSourceEntity(
                id = "someone_who_cares",
                name = "Dan Pollock's Hosts",
                description = "Long-running privacy list targeting shock sites, adware, and behavioral tracking.",
                url = "https://someonewhocares.org/hosts/zero/hosts",
                categoryTag = "Privacy Hosts",
                isBuiltIn = true,
                isEnabled = false,
                domainCount = cachedDomainCount("someone_who_cares"),
                lastSyncedAt = 0L,
                lastSyncStatus = if (cacheFile("someone_who_cares").exists()) "Cached" else "Optional",
            ),
        )
        dao.insertSourcesIfMissing(defaults)
        reloadEngine()
    }

    fun observeFilterSources(): Flow<List<FilterSourceEntity>> = dao.observeFilterSources()
    fun observeUserRules(): Flow<List<UserRuleEntity>> = dao.observeUserRules()
    fun observeRecentLogs(limit: Int = 120): Flow<List<DnsQueryLogEntity>> = dao.observeRecentLogs(limit)
    fun observeLogsSince(since: Long): Flow<List<DnsQueryLogEntity>> = dao.observeLogsSince(since)
    fun observeTotalBlockedCount(): Flow<Long> = dao.observeTotalBlockedCount()
    fun observeTotalAllowedCount(): Flow<Long> = dao.observeTotalAllowedCount()
    fun observeBlockedCountSince(since: Long): Flow<Long> = dao.observeBlockedCountSince(since)
    fun observeAllowedCountSince(since: Long): Flow<Long> = dao.observeAllowedCountSince(since)
    fun observeCategoryBreakdown(since: Long): Flow<List<CategoryCountRow>> = dao.observeCategoryBreakdown(since)
    fun observeTopBlockedDomains(since: Long, limit: Int = 8): Flow<List<DomainCountRow>> =
        dao.observeTopBlockedDomains(since, limit)

    suspend fun toggleFilterSource(id: String, enabled: Boolean) {
        dao.setSourceEnabled(id, enabled)
        reloadEngine()
    }

    suspend fun addCustomSource(name: String, url: String) = withContext(Dispatchers.IO) {
        val cleanUrl = url.trim()
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        val entity = FilterSourceEntity(
            id = id,
            name = name.trim().ifEmpty { "Custom Hosts List" },
            description = "User-added GitHub or hosts source",
            url = cleanUrl,
            categoryTag = "Custom List",
            isBuiltIn = false,
            isEnabled = true,
            domainCount = 0,
            lastSyncedAt = 0L,
            lastSyncStatus = "Pending sync",
        )
        dao.upsertSource(entity)
        syncSingleSource(id)
    }

    suspend fun deleteCustomSource(id: String) = withContext(Dispatchers.IO) {
        dao.deleteCustomSource(id)
        cacheFile(id).delete()
        reloadEngine()
    }

    suspend fun syncAllEnabledSources() = withContext(Dispatchers.IO) {
        if (_isSyncing.value) return@withContext
        _isSyncing.value = true
        _syncMessage.value = null
        try {
            val sources = dao.getAllFilterSources().filter { it.isEnabled }
            var syncedCount = 0
            var failedCount = 0
            for (source in sources) {
                if (source.id == BUNDLED_SOURCE_ID) {
                    val bundled = readBundledHosts()
                    dao.updateSourceSyncInfo(
                        id = source.id,
                        count = bundled.size,
                        syncedAt = System.currentTimeMillis(),
                        status = "Bundled",
                    )
                    syncedCount++
                } else {
                    val ok = fetchAndCacheSource(source)
                    if (ok) syncedCount++ else failedCount++
                }
            }
            reloadEngine()
            _syncMessage.value = if (failedCount == 0) {
                "Updated $syncedCount AdAway & tracker lists (${String.format("%,d", filterEngine.activeRuleCount)} rules)"
            } else {
                "Updated $syncedCount lists ($failedCount unavailable offline)"
            }
        } finally {
            _isSyncing.value = false
        }
    }

    suspend fun syncSingleSource(id: String) = withContext(Dispatchers.IO) {
        _isSyncing.value = true
        try {
            val source = dao.getAllFilterSources().firstOrNull { it.id == id } ?: return@withContext
            if (source.id == BUNDLED_SOURCE_ID) {
                val bundled = readBundledHosts()
                dao.updateSourceSyncInfo(source.id, bundled.size, System.currentTimeMillis(), "Bundled")
            } else {
                fetchAndCacheSource(source)
            }
            reloadEngine()
        } finally {
            _isSyncing.value = false
        }
    }

    private suspend fun fetchAndCacheSource(source: FilterSourceEntity): Boolean {
        return try {
            dao.updateSourceSyncInfo(source.id, source.domainCount, source.lastSyncedAt, "Syncing...")
            val request = Request.Builder()
                .url(source.url)
                .header("User-Agent", "ShieldAway-Android/1.0")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    dao.updateSourceSyncInfo(
                        source.id,
                        source.domainCount,
                        source.lastSyncedAt,
                        "HTTP ${response.code}",
                    )
                    return false
                }
                val body = response.body ?: return false
                val parsed = body.byteStream().bufferedReader().use { reader ->
                    FilterEngine.parseHostsLines(reader)
                }
                val unique = LinkedHashSet<String>(parsed.size).apply { addAll(parsed) }
                val file = cacheFile(source.id)
                file.bufferedWriter().use { writer ->
                    for (domain in unique) {
                        writer.write(domain)
                        writer.newLine()
                    }
                }
                dao.updateSourceSyncInfo(
                    id = source.id,
                    count = unique.size,
                    syncedAt = System.currentTimeMillis(),
                    status = "Synced",
                )
                true
            }
        } catch (_: Exception) {
            val status = if (cacheFile(source.id).exists()) "Offline (Cached)" else "Offline"
            dao.updateSourceSyncInfo(source.id, source.domainCount, source.lastSyncedAt, status)
            false
        }
    }

    suspend fun addUserRule(domain: String, ruleType: String, note: String = "") {
        val normalized = FilterEngine.normalizeDomain(domain) ?: return
        dao.upsertUserRule(
            UserRuleEntity(
                domain = normalized,
                ruleType = ruleType,
                note = note.trim(),
                createdAt = System.currentTimeMillis(),
            )
        )
        reloadEngine()
    }

    suspend fun deleteUserRule(domain: String) {
        dao.deleteUserRule(domain)
        reloadEngine()
    }

    fun recordDnsQuery(domain: String, evaluation: DomainEvaluation, latencyMs: Int = 1) {
        logChannel.trySend(
            DnsQueryLogEntity(
                domain = evaluation.domain.ifEmpty { domain },
                action = if (evaluation.isBlocked) "BLOCKED" else "ALLOWED",
                category = evaluation.category.name,
                sourceName = evaluation.sourceName,
                timestamp = System.currentTimeMillis(),
                latencyMs = latencyMs,
            )
        )
    }

    suspend fun evaluateAndLogDomainCheck(rawDomain: String): DomainEvaluation {
        val evaluation = filterEngine.evaluateDomain(rawDomain)
        if (FilterEngine.normalizeDomain(rawDomain) != null) {
            dao.insertLog(
                DnsQueryLogEntity(
                    domain = evaluation.domain,
                    action = if (evaluation.isBlocked) "BLOCKED" else "ALLOWED",
                    category = evaluation.category.name,
                    sourceName = evaluation.sourceName,
                    timestamp = System.currentTimeMillis(),
                    latencyMs = 1,
                )
            )
        }
        return evaluation
    }

    suspend fun clearLogs() = dao.clearLogs()

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    suspend fun reloadEngine() = withContext(Dispatchers.IO) {
        val rules = dao.getAllUserRules()
        val allowlist = HashSet<String>()
        val customBlocklist = HashSet<String>()
        for (rule in rules) {
            if (rule.ruleType == "ALLOW") allowlist.add(rule.domain)
            else customBlocklist.add(rule.domain)
        }

        val sources = dao.getAllFilterSources().filter { it.isEnabled }
        val domainMap = HashMap<String, DomainRuleEntry>(16384)

        for (source in sources) {
            val domains: List<String> = if (source.id == BUNDLED_SOURCE_ID) {
                readBundledHosts()
            } else {
                val file = cacheFile(source.id)
                if (file.exists()) file.readLines() else emptyList()
            }
            for (domain in domains) {
                if (!domainMap.containsKey(domain)) {
                    val category = FilterEngine.categorizeDomain(domain, source.categoryTag)
                    domainMap[domain] = DomainRuleEntry(
                        category = category,
                        sourceName = source.name,
                    )
                }
            }
        }

        filterEngine.updateSnapshot(
            allowlist = allowlist,
            customBlocklist = customBlocklist,
            blockedDomains = domainMap,
        )
        _activeRuleCount.value = filterEngine.activeRuleCount
    }

    private fun readBundledHosts(): List<String> {
        return context.resources.openRawResource(R.raw.adaway_expanded_hosts).use { stream ->
            BufferedReader(InputStreamReader(stream)).use { reader ->
                FilterEngine.parseHostsLines(reader)
            }
        }
    }

    private fun cacheFile(sourceId: String): File = File(cacheDir, "$sourceId.txt")

    private fun cachedDomainCount(sourceId: String): Int {
        val file = cacheFile(sourceId)
        if (!file.exists()) return 0
        return file.useLines { lines -> lines.count { it.isNotBlank() } }
    }

    companion object {
        const val BUNDLED_SOURCE_ID = "adaway_bundled_core"
    }
}
