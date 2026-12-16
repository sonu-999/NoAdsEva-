package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ShieldAwayApp
import com.example.data.local.DnsQueryLogEntity
import com.example.data.local.FilterSourceEntity
import com.example.data.local.UserRuleEntity
import com.example.data.preferences.ShieldSettings
import com.example.domain.engine.DomainEvaluation
import com.example.domain.model.AnalysisTimeRange
import com.example.domain.model.AppColorPalette
import com.example.domain.model.SurfaceMode
import com.example.domain.model.ThemeModePreference
import com.example.domain.model.TrackerCategory
import com.example.domain.model.UpstreamDnsProvider
import com.example.vpn.VpnStatusHolder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TimeSeriesBucket(
    val label: String,
    val blockedCount: Int,
    val allowedCount: Int,
)

data class CategoryStatItem(
    val category: TrackerCategory,
    val count: Long,
    val fraction: Float,
)

data class TopDomainItem(
    val domain: String,
    val category: TrackerCategory,
    val count: Long,
)

data class AnalysisUiState(
    val timeRange: AnalysisTimeRange = AnalysisTimeRange.HOURS_24,
    val blockedCount: Long = 0L,
    val allowedCount: Long = 0L,
    val blockRatePercent: Float = 0f,
    val seriesBuckets: List<TimeSeriesBucket> = emptyList(),
    val categoryStats: List<CategoryStatItem> = emptyList(),
    val topBlockedDomains: List<TopDomainItem> = emptyList(),
    val recentLogs: List<DnsQueryLogEntity> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class ShieldViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ShieldAwayApp
    private val repository = app.repository
    private val preferences = app.preferences

    val settings: StateFlow<ShieldSettings> = preferences.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShieldSettings(),
    )

    val isVpnRunning: StateFlow<Boolean> = VpnStatusHolder.isRunning
    val connectedSinceMs: StateFlow<Long> = VpnStatusHolder.connectedSinceMs
    val vpnError: StateFlow<String?> = VpnStatusHolder.lastError

    val activeRuleCount: StateFlow<Int> = repository.activeRuleCount
    val isSyncing: StateFlow<Boolean> = repository.isSyncing
    val syncMessage: StateFlow<String?> = repository.syncMessage

    val totalBlockedAllTime: StateFlow<Long> = repository.observeTotalBlockedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val totalAllowedAllTime: StateFlow<Long> = repository.observeTotalAllowedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val filterSources: StateFlow<List<FilterSourceEntity>> = repository.observeFilterSources()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userRules: StateFlow<List<UserRuleEntity>> = repository.observeUserRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTimeRange = MutableStateFlow(AnalysisTimeRange.HOURS_24)
    val selectedTimeRange: StateFlow<AnalysisTimeRange> = _selectedTimeRange.asStateFlow()

    private val _domainCheckResult = MutableStateFlow<DomainEvaluation?>(null)
    val domainCheckResult: StateFlow<DomainEvaluation?> = _domainCheckResult.asStateFlow()

    val analysisState: StateFlow<AnalysisUiState> = _selectedTimeRange.flatMapLatest { range ->
        val now = System.currentTimeMillis()
        val since = if (range == AnalysisTimeRange.ALL_TIME) {
            0L
        } else {
            now - range.hours * 3_600_000L
        }
        combine(
            repository.observeBlockedCountSince(since),
            repository.observeAllowedCountSince(since),
            repository.observeLogsSince(since),
            repository.observeCategoryBreakdown(since),
            repository.observeTopBlockedDomains(since, limit = 8),
            repository.observeRecentLogs(limit = 60),
        ) { values ->
            val blocked = values[0] as Long
            val allowed = values[1] as Long
            @Suppress("UNCHECKED_CAST")
            val logsInWindow = values[2] as List<DnsQueryLogEntity>
            @Suppress("UNCHECKED_CAST")
            val rawCategories = values[3] as List<com.example.data.local.CategoryCountRow>
            @Suppress("UNCHECKED_CAST")
            val rawTopDomains = values[4] as List<com.example.data.local.DomainCountRow>
            @Suppress("UNCHECKED_CAST")
            val recentLogs = values[5] as List<DnsQueryLogEntity>

            val total = (blocked + allowed).coerceAtLeast(1L)
            val rate = if (blocked + allowed == 0L) 0f else (blocked.toFloat() / total.toFloat()) * 100f

            val categoryTotal = rawCategories.sumOf { it.count }.coerceAtLeast(1L)
            val categoryStats = rawCategories.map { row ->
                CategoryStatItem(
                    category = TrackerCategory.fromString(row.category),
                    count = row.count,
                    fraction = row.count.toFloat() / categoryTotal.toFloat(),
                )
            }

            val topDomains = rawTopDomains.map { row ->
                TopDomainItem(
                    domain = row.domain,
                    category = TrackerCategory.fromString(row.category),
                    count = row.count,
                )
            }

            val buckets = buildTimeSeriesBuckets(range, logsInWindow, System.currentTimeMillis())

            AnalysisUiState(
                timeRange = range,
                blockedCount = blocked,
                allowedCount = allowed,
                blockRatePercent = rate,
                seriesBuckets = buckets,
                categoryStats = categoryStats,
                topBlockedDomains = topDomains,
                recentLogs = recentLogs,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnalysisUiState(),
    )

    fun selectTimeRange(range: AnalysisTimeRange) {
        _selectedTimeRange.value = range
    }

    fun inspectDomain(domain: String) {
        viewModelScope.launch {
            _domainCheckResult.value = repository.evaluateAndLogDomainCheck(domain)
        }
    }

    fun clearDomainCheckResult() {
        _domainCheckResult.value = null
    }

    fun toggleFilterSource(id: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleFilterSource(id, enabled)
        }
    }

    fun syncAllLists() {
        viewModelScope.launch {
            repository.syncAllEnabledSources()
        }
    }

    fun syncSingleList(id: String) {
        viewModelScope.launch {
            repository.syncSingleSource(id)
        }
    }

    fun addCustomFilterSource(name: String, url: String) {
        viewModelScope.launch {
            repository.addCustomSource(name, url)
        }
    }

    fun deleteCustomFilterSource(id: String) {
        viewModelScope.launch {
            repository.deleteCustomSource(id)
        }
    }

    fun addUserRule(domain: String, ruleType: String, note: String = "") {
        viewModelScope.launch {
            repository.addUserRule(domain, ruleType, note)
        }
    }

    fun deleteUserRule(domain: String) {
        viewModelScope.launch {
            repository.deleteUserRule(domain)
        }
    }

    fun reloadFilterEngine() {
        viewModelScope.launch {
            repository.reloadEngine()
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    fun dismissSyncMessage() {
        repository.clearSyncMessage()
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setDynamicColor(enabled)
        }
    }

    fun setThemeMode(mode: ThemeModePreference) {
        viewModelScope.launch {
            preferences.setThemeMode(mode)
        }
    }

    fun setSurfaceMode(mode: SurfaceMode) {
        viewModelScope.launch {
            preferences.setSurfaceMode(mode)
        }
    }

    fun setColorPalette(palette: AppColorPalette) {
        viewModelScope.launch {
            preferences.setColorPalette(palette)
        }
    }

    fun setGlassBlurIntensity(intensity: Float) {
        viewModelScope.launch {
            preferences.setGlassBlurIntensity(intensity)
        }
    }

    fun setGlassTintIntensity(intensity: Float) {
        viewModelScope.launch {
            preferences.setGlassTintIntensity(intensity)
        }
    }

    fun setAmoledAmbientGlow(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAmoledAmbientGlow(enabled)
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setReducedMotion(enabled)
        }
    }

    fun setUpstreamDns(provider: UpstreamDnsProvider) {
        viewModelScope.launch {
            preferences.setUpstreamDns(provider)
        }
    }

    fun setZeroIpResponse(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setZeroIpResponse(enabled)
        }
    }

    private fun buildTimeSeriesBuckets(
        range: AnalysisTimeRange,
        logs: List<DnsQueryLogEntity>,
        nowMs: Long,
    ): List<TimeSeriesBucket> {
        val bucketCount = when (range) {
            AnalysisTimeRange.HOUR_1 -> 6
            AnalysisTimeRange.HOURS_24 -> 8
            AnalysisTimeRange.DAYS_7 -> 7
            AnalysisTimeRange.ALL_TIME -> 7
        }
        val windowMs = when (range) {
            AnalysisTimeRange.HOUR_1 -> 3_600_000L
            AnalysisTimeRange.HOURS_24 -> 24 * 3_600_000L
            AnalysisTimeRange.DAYS_7 -> 7 * 24 * 3_600_000L
            AnalysisTimeRange.ALL_TIME -> {
                val minTs = logs.minOfOrNull { it.timestamp } ?: (nowMs - 7 * 24 * 3_600_000L)
                (nowMs - minTs).coerceAtLeast(3_600_000L)
            }
        }
        val bucketDuration = (windowMs / bucketCount).coerceAtLeast(60_000L)
        val startMs = nowMs - windowMs

        val blockedBins = IntArray(bucketCount)
        val allowedBins = IntArray(bucketCount)

        for (log in logs) {
            val idx = (((log.timestamp - startMs) / bucketDuration).toInt())
                .coerceIn(0, bucketCount - 1)
            if (log.action == "BLOCKED") blockedBins[idx]++ else allowedBins[idx]++
        }

        val labels = when (range) {
            AnalysisTimeRange.HOUR_1 -> listOf("-50m", "-40m", "-30m", "-20m", "-10m", "Now")
            AnalysisTimeRange.HOURS_24 -> listOf("-21h", "-18h", "-15h", "-12h", "-9h", "-6h", "-3h", "Now")
            AnalysisTimeRange.DAYS_7 -> listOf("D-6", "D-5", "D-4", "D-3", "D-2", "Yest", "Today")
            AnalysisTimeRange.ALL_TIME -> List(bucketCount) { idx ->
                if (idx == bucketCount - 1) "Now" else "P${idx + 1}"
            }
        }

        return List(bucketCount) { i ->
            TimeSeriesBucket(
                label = labels[i],
                blockedCount = blockedBins[i],
                allowedCount = allowedBins[i],
            )
        }
    }
}
