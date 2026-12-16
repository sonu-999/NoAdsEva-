import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  computeActiveRuleCount,
  deleteSourceCache,
  fetchAndCacheRemoteSource,
  inspectDomainWithOptionalDoh,
  loadDnsLogs,
  loadFilterSources,
  loadSettings,
  loadShieldActive,
  loadUserRules,
  pickSampleDnsDomain,
  rebuildFilterEngine,
  saveDnsLogs,
  saveFilterSources,
  saveSettings,
  saveShieldActive,
  saveUserRules,
} from '../data/shieldRepository';
import { FilterEngine, normalizeDomain } from '../domain/filterEngine';
import {
  ANALYSIS_TIME_RANGES,
  type AnalysisTimeRangeId,
  type AnalysisUiState,
  type AppColorPaletteId,
  type CategoryStatItem,
  type DnsQueryLogEntity,
  type DomainEvaluation,
  type FilterSourceEntity,
  type ShieldSettings,
  type SurfaceModeId,
  type ThemeModePreference,
  type TimeSeriesBucket,
  type TopDomainItem,
  type TrackerCategoryId,
  type UpstreamDnsId,
  type UserRuleEntity,
} from '../domain/types';
import {
  buildLiquidGlassStyle,
  resolveColorScheme,
  resolveSemanticColors,
} from '../theme/palettes';

function buildTimeSeriesBuckets(
  rangeId: AnalysisTimeRangeId,
  logs: DnsQueryLogEntity[],
  nowMs: number,
): TimeSeriesBucket[] {
  const bucketCount =
    rangeId === 'HOUR_1' ? 6 : rangeId === 'HOURS_24' ? 8 : 7;

  let windowMs: number;
  if (rangeId === 'HOUR_1') {
    windowMs = 3_600_000;
  } else if (rangeId === 'HOURS_24') {
    windowMs = 24 * 3_600_000;
  } else if (rangeId === 'DAYS_7') {
    windowMs = 7 * 24 * 3_600_000;
  } else {
    const minTs = logs.reduce((min, l) => Math.min(min, l.timestamp), nowMs - 7 * 24 * 3_600_000);
    windowMs = Math.max(3_600_000, nowMs - minTs);
  }

  const bucketDuration = Math.max(60_000, windowMs / bucketCount);
  const startMs = nowMs - windowMs;
  const blockedBins = new Array<number>(bucketCount).fill(0);
  const allowedBins = new Array<number>(bucketCount).fill(0);

  for (const log of logs) {
    const rawIdx = Math.floor((log.timestamp - startMs) / bucketDuration);
    const idx = Math.max(0, Math.min(bucketCount - 1, rawIdx));
    if (log.action === 'BLOCKED') {
      blockedBins[idx]++;
    } else {
      allowedBins[idx]++;
    }
  }

  const labels =
    rangeId === 'HOUR_1'
      ? ['-50m', '-40m', '-30m', '-20m', '-10m', 'Now']
      : rangeId === 'HOURS_24'
        ? ['-21h', '-18h', '-15h', '-12h', '-9h', '-6h', '-3h', 'Now']
        : rangeId === 'DAYS_7'
          ? ['D-6', 'D-5', 'D-4', 'D-3', 'D-2', 'Yest', 'Today']
          : Array.from({ length: bucketCount }, (_, i) =>
              i === bucketCount - 1 ? 'Now' : `P${i + 1}`,
            );

  return labels.map((label, i) => ({
    label,
    blockedCount: blockedBins[i],
    allowedCount: allowedBins[i],
  }));
}

const sharedFilterEngine = new FilterEngine();

export function useShieldStore() {
  const nextLogSeqRef = useRef<number>(0);

  const [settings, setSettings] = useState<ShieldSettings>(() => loadSettings());
  const [isShieldActive, setIsShieldActive] = useState<boolean>(() => loadShieldActive());
  const [filterSources, setFilterSources] = useState<FilterSourceEntity[]>(() =>
    loadFilterSources(),
  );
  const [userRules, setUserRules] = useState<UserRuleEntity[]>(() => loadUserRules());
  const [dnsLogs, setDnsLogs] = useState<DnsQueryLogEntity[]>(() => loadDnsLogs());
  const [nowMs, setNowMs] = useState<number>(() => Date.now());
  const [isSyncing, setIsSyncing] = useState(false);
  const [syncMessage, setSyncMessage] = useState<string | null>(null);
  const [selectedTimeRange, setSelectedTimeRange] = useState<AnalysisTimeRangeId>('HOURS_24');
  const [domainCheckResult, setDomainCheckResult] = useState<DomainEvaluation | null>(null);
  const [isInspectingDomain, setIsInspectingDomain] = useState(false);
  const [systemDark, setSystemDark] = useState<boolean>(() =>
    typeof window !== 'undefined'
      ? window.matchMedia('(prefers-color-scheme: dark)').matches
      : true,
  );

  // Listen to OS prefers-color-scheme changes
  useEffect(() => {
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    const handler = (e: MediaQueryListEvent) => setSystemDark(e.matches);
    mq.addEventListener('change', handler);
    return () => mq.removeEventListener('change', handler);
  }, []);

  // Persist changes
  useEffect(() => {
    saveSettings(settings);
  }, [settings]);

  useEffect(() => {
    saveShieldActive(isShieldActive);
  }, [isShieldActive]);

  useEffect(() => {
    saveFilterSources(filterSources);
  }, [filterSources]);

  useEffect(() => {
    saveUserRules(userRules);
  }, [userRules]);

  useEffect(() => {
    saveDnsLogs(dnsLogs);
  }, [dnsLogs]);

  const activeRuleCount = useMemo(
    () => computeActiveRuleCount(filterSources, userRules),
    [filterSources, userRules],
  );

  // Rebuild engine snapshot whenever sources or rules change
  useEffect(() => {
    rebuildFilterEngine(sharedFilterEngine, filterSources, userRules);
  }, [filterSources, userRules]);

  // Live DNS shield telemetry stream when active
  useEffect(() => {
    if (!isShieldActive) return;

    const emitQuery = () => {
      const domain = pickSampleDnsDomain();
      const evalResult = sharedFilterEngine.evaluateDomain(domain);
      const latencyMs = evalResult.isBlocked ? 1 : Math.floor(Math.random() * 24) + 6;
      const ts = Date.now();
      const entry: DnsQueryLogEntity = {
        id: ts * 1000 + (++nextLogSeqRef.current % 1000),
        domain: evalResult.domain,
        action: evalResult.isBlocked ? 'BLOCKED' : 'ALLOWED',
        category: evalResult.category,
        sourceName: evalResult.sourceName,
        timestamp: ts,
        latencyMs,
        responseIp: evalResult.isBlocked
          ? settings.zeroIpResponse
            ? '0.0.0.0'
            : 'NXDOMAIN'
          : undefined,
      };
      setNowMs(ts);
      setDnsLogs((prev) => [entry, ...prev].slice(0, 1500));
    };

    // Emit an immediate query on activation so live telemetry responds instantly
    const initialTimer = window.setTimeout(emitQuery, 450);
    const interval = window.setInterval(emitQuery, 2200);
    return () => {
      window.clearTimeout(initialTimer);
      window.clearInterval(interval);
    };
  }, [isShieldActive, settings.zeroIpResponse]);

  const resolvedIsDark = useMemo(() => {
    switch (settings.surfaceMode) {
      case 'PURE_BLACK_AMOLED':
      case 'DEEP_SLATE_DARK':
        return true;
      case 'FROST_WHITE':
        return false;
      case 'SYSTEM_ADAPTIVE':
        return systemDark;
    }
  }, [settings.surfaceMode, systemDark]);

  const colorScheme = useMemo(
    () =>
      resolveColorScheme(
        settings.colorPalette,
        settings.surfaceMode,
        resolvedIsDark,
        isShieldActive,
      ),
    [settings.colorPalette, settings.surfaceMode, resolvedIsDark, isShieldActive],
  );

  const semanticColors = useMemo(
    () => resolveSemanticColors(settings.colorPalette, resolvedIsDark),
    [settings.colorPalette, resolvedIsDark],
  );

  const glassStyle = useMemo(
    () =>
      buildLiquidGlassStyle({
        scheme: colorScheme,
        surfaceMode: settings.surfaceMode,
        colorPalette: settings.colorPalette,
        resolvedIsDark,
        blurIntensity: settings.glassBlurIntensity,
        tintIntensity: settings.glassTintIntensity,
        amoledAmbientGlow: settings.amoledAmbientGlow,
        reducedMotion: settings.reducedMotion,
        isShieldActive,
      }),
    [colorScheme, settings, resolvedIsDark, isShieldActive],
  );

  // Sync theme dark class and CSS custom properties on <html>
  useEffect(() => {
    const root = document.documentElement;
    if (resolvedIsDark) {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
    if (settings.reducedMotion) {
      root.classList.add('reduced-motion');
    } else {
      root.classList.remove('reduced-motion');
    }

    root.style.setProperty('--md-primary', colorScheme.primary);
    root.style.setProperty('--md-on-primary', colorScheme.onPrimary);
    root.style.setProperty('--md-primary-container', colorScheme.primaryContainer);
    root.style.setProperty('--md-on-primary-container', colorScheme.onPrimaryContainer);
    root.style.setProperty('--md-secondary', colorScheme.secondary);
    root.style.setProperty('--md-secondary-container', colorScheme.secondaryContainer);
    root.style.setProperty('--md-on-secondary-container', colorScheme.onSecondaryContainer);
    root.style.setProperty('--md-background', colorScheme.background);
    root.style.setProperty('--md-on-surface', colorScheme.onSurface);
    root.style.setProperty('--md-on-surface-variant', colorScheme.onSurfaceVariant);
    root.style.setProperty('--md-surface-container-low', colorScheme.surfaceContainerLow);
    root.style.setProperty('--md-surface-container-high', colorScheme.surfaceContainerHigh);
    root.style.setProperty('--md-surface-container-highest', colorScheme.surfaceContainerHighest);
    root.style.setProperty('--md-outline', colorScheme.outline);
    root.style.setProperty('--md-outline-variant', colorScheme.outlineVariant);
  }, [resolvedIsDark, settings.reducedMotion, colorScheme]);

  const toggleShield = useCallback(() => {
    setIsShieldActive((prev) => !prev);
  }, []);

  const inspectDomain = useCallback(
    async (rawDomain: string) => {
      const normalized = normalizeDomain(rawDomain);
      setIsInspectingDomain(true);
      try {
        const result = await inspectDomainWithOptionalDoh(
          sharedFilterEngine,
          rawDomain,
          settings.upstreamDns,
          settings.zeroIpResponse,
        );
        setDomainCheckResult(result);
        if (normalized) {
          const ts = Date.now();
          const entry: DnsQueryLogEntity = {
            id: ts * 1000 + (++nextLogSeqRef.current % 1000),
            domain: result.domain,
            action: result.isBlocked ? 'BLOCKED' : 'ALLOWED',
            category: result.category,
            sourceName: result.sourceName,
            timestamp: ts,
            latencyMs: result.dohLatencyMs ?? 1,
            responseIp: result.isBlocked
              ? settings.zeroIpResponse
                ? '0.0.0.0'
                : 'NXDOMAIN'
              : result.dohAnswers?.[0]?.ip,
          };
          setNowMs(ts);
          setDnsLogs((prev) => [entry, ...prev].slice(0, 1500));
        }
      } finally {
        setIsInspectingDomain(false);
      }
    },
    [settings.upstreamDns, settings.zeroIpResponse],
  );

  const addUserRule = useCallback(
    (rawDomain: string, ruleType: 'BLOCK' | 'ALLOW', note = '') => {
      const normalized = normalizeDomain(rawDomain);
      if (!normalized) return;
      setUserRules((prev) => {
        const filtered = prev.filter((r) => r.domain !== normalized);
        return [
          {
            domain: normalized,
            ruleType,
            note: note.trim(),
            createdAt: Date.now(),
          },
          ...filtered,
        ];
      });
    },
    [],
  );

  const deleteUserRule = useCallback((domain: string) => {
    setUserRules((prev) => prev.filter((r) => r.domain !== domain));
  }, []);

  const toggleFilterSource = useCallback((id: string, enabled: boolean) => {
    setFilterSources((prev) =>
      prev.map((s) => (s.id === id ? { ...s, isEnabled: enabled } : s)),
    );
  }, []);

  const syncSingleList = useCallback(
    async (id: string) => {
      const target = filterSources.find((s) => s.id === id);
      if (!target || isSyncing) return;
      setIsSyncing(true);
      setFilterSources((prev) =>
        prev.map((s) => (s.id === id ? { ...s, lastSyncStatus: 'Syncing...' } : s)),
      );
      try {
        const res = await fetchAndCacheRemoteSource(target);
        setFilterSources((prev) =>
          prev.map((s) =>
            s.id === id
              ? {
                  ...s,
                  domainCount: res.domainCount,
                  lastSyncedAt: res.ok ? Date.now() : s.lastSyncedAt,
                  lastSyncStatus: res.status,
                }
              : s,
          ),
        );
        setSyncMessage(
          res.ok
            ? `Synced ${target.name} (${res.domainCount.toLocaleString()} domains)`
            : `${target.name}: ${res.status}`,
        );
      } finally {
        setIsSyncing(false);
      }
    },
    [filterSources, isSyncing],
  );

  const syncAllLists = useCallback(async () => {
    if (isSyncing) return;
    setIsSyncing(true);
    setSyncMessage(null);

    try {
      const enabled = filterSources.filter((s) => s.isEnabled);
      let syncedCount = 0;
      let failedCount = 0;
      const updatedMap = new Map<string, FilterSourceEntity>();

      for (const source of enabled) {
        const res = await fetchAndCacheRemoteSource(source);
        if (res.ok) syncedCount++;
        else failedCount++;
        updatedMap.set(source.id, {
          ...source,
          domainCount: res.domainCount,
          lastSyncedAt: res.ok ? Date.now() : source.lastSyncedAt,
          lastSyncStatus: res.status,
        });
      }

      const nextSources = filterSources.map((s) => updatedMap.get(s.id) ?? s);
      setFilterSources(nextSources);
      const nextRuleCount = rebuildFilterEngine(sharedFilterEngine, nextSources, userRules);

      setSyncMessage(
        failedCount === 0
          ? `Updated ${syncedCount} AdAway & tracker lists (${nextRuleCount.toLocaleString()} rules)`
          : `Updated ${syncedCount} lists (${failedCount} unavailable offline)`,
      );
    } finally {
      setIsSyncing(false);
    }
  }, [filterSources, isSyncing, userRules]);

  const addCustomFilterSource = useCallback(
    async (name: string, url: string) => {
      const cleanUrl = url.trim();
      const id = `custom_${Math.random().toString(36).slice(2, 10)}`;
      const newEntity: FilterSourceEntity = {
        id,
        name: name.trim() || 'Custom Hosts List',
        description: 'User-added GitHub or hosts source',
        url: cleanUrl,
        categoryTag: 'Custom List',
        isBuiltIn: false,
        isEnabled: true,
        domainCount: 0,
        lastSyncedAt: 0,
        lastSyncStatus: 'Syncing...',
      };
      setFilterSources((prev) => [...prev, newEntity]);
      setIsSyncing(true);
      try {
        const res = await fetchAndCacheRemoteSource(newEntity);
        setFilterSources((prev) =>
          prev.map((s) =>
            s.id === id
              ? {
                  ...s,
                  domainCount: res.domainCount,
                  lastSyncedAt: res.ok ? Date.now() : 0,
                  lastSyncStatus: res.status,
                }
              : s,
          ),
        );
        setSyncMessage(
          res.ok
            ? `Added ${newEntity.name} (${res.domainCount.toLocaleString()} rules)`
            : `Added ${newEntity.name} (${res.status})`,
        );
      } finally {
        setIsSyncing(false);
      }
    },
    [],
  );

  const deleteCustomFilterSource = useCallback((id: string) => {
    deleteSourceCache(id);
    setFilterSources((prev) => prev.filter((s) => s.id !== id));
  }, []);

  const reloadFilterEngine = useCallback(() => {
    const count = rebuildFilterEngine(sharedFilterEngine, filterSources, userRules);
    setSyncMessage(`Filter engine reloaded (${count.toLocaleString()} active rules)`);
  }, [filterSources, userRules]);

  const clearLogs = useCallback(() => {
    setDnsLogs([]);
  }, []);

  const dismissSyncMessage = useCallback(() => {
    setSyncMessage(null);
  }, []);

  // Settings setters
  const setDynamicColor = useCallback((enabled: boolean) => {
    setSettings((prev) => ({
      ...prev,
      dynamicColor: enabled,
      colorPalette: enabled ? 'MATERIAL_YOU' : 'DYNAMIC_ACCENT',
    }));
  }, []);

  const setThemeMode = useCallback((mode: ThemeModePreference) => {
    setSettings((prev) => ({
      ...prev,
      themeMode: mode,
      surfaceMode:
        mode === 'LIGHT'
          ? 'FROST_WHITE'
          : mode === 'DARK'
            ? 'PURE_BLACK_AMOLED'
            : 'SYSTEM_ADAPTIVE',
    }));
  }, []);

  const setSurfaceMode = useCallback((mode: SurfaceModeId) => {
    setSettings((prev) => ({
      ...prev,
      surfaceMode: mode,
      themeMode:
        mode === 'FROST_WHITE'
          ? 'LIGHT'
          : mode === 'SYSTEM_ADAPTIVE'
            ? 'SYSTEM'
            : 'DARK',
    }));
  }, []);

  const setColorPalette = useCallback((palette: AppColorPaletteId) => {
    setSettings((prev) => ({
      ...prev,
      colorPalette: palette,
      dynamicColor: palette === 'MATERIAL_YOU',
    }));
  }, []);

  const setGlassBlurIntensity = useCallback((intensity: number) => {
    setSettings((prev) => ({
      ...prev,
      glassBlurIntensity: Math.max(0, Math.min(1, intensity)),
    }));
  }, []);

  const setGlassTintIntensity = useCallback((intensity: number) => {
    setSettings((prev) => ({
      ...prev,
      glassTintIntensity: Math.max(0, Math.min(1, intensity)),
    }));
  }, []);

  const setAmoledAmbientGlow = useCallback((enabled: boolean) => {
    setSettings((prev) => ({ ...prev, amoledAmbientGlow: enabled }));
  }, []);

  const setReducedMotion = useCallback((enabled: boolean) => {
    setSettings((prev) => ({ ...prev, reducedMotion: enabled }));
  }, []);

  const setUpstreamDns = useCallback((provider: UpstreamDnsId) => {
    setSettings((prev) => ({ ...prev, upstreamDns: provider }));
  }, []);

  const setZeroIpResponse = useCallback((enabled: boolean) => {
    setSettings((prev) => ({ ...prev, zeroIpResponse: enabled }));
  }, []);

  // Totals & Analysis aggregation
  const totalBlockedAllTime = useMemo(
    () => dnsLogs.filter((l) => l.action === 'BLOCKED').length,
    [dnsLogs],
  );
  const totalAllowedAllTime = useMemo(
    () => dnsLogs.filter((l) => l.action === 'ALLOWED').length,
    [dnsLogs],
  );

  const selectTimeRange = useCallback((range: AnalysisTimeRangeId) => {
    setNowMs(Date.now());
    setSelectedTimeRange(range);
  }, []);

  const analysisState: AnalysisUiState = useMemo(() => {
    const rangeMeta = ANALYSIS_TIME_RANGES.find((r) => r.id === selectedTimeRange)!;
    const since =
      selectedTimeRange === 'ALL_TIME' ? 0 : nowMs - rangeMeta.hours * 3_600_000;
    const logsInWindow = dnsLogs.filter((l) => l.timestamp >= since);

    let blocked = 0;
    let allowed = 0;
    const catCounts = new Map<TrackerCategoryId, number>();
    const domainCounts = new Map<string, { category: TrackerCategoryId; count: number }>();

    for (const log of logsInWindow) {
      if (log.action === 'BLOCKED') {
        blocked++;
        catCounts.set(log.category, (catCounts.get(log.category) ?? 0) + 1);
        const existing = domainCounts.get(log.domain);
        if (existing) {
          existing.count++;
        } else {
          domainCounts.set(log.domain, { category: log.category, count: 1 });
        }
      } else {
        allowed++;
      }
    }

    const total = blocked + allowed;
    const blockRatePercent = total === 0 ? 0 : (blocked / total) * 100;

    const categoryTotal = Math.max(1, blocked);
    const categoryStats: CategoryStatItem[] = Array.from(catCounts.entries())
      .map(([category, count]) => ({
        category,
        count,
        fraction: count / categoryTotal,
      }))
      .sort((a, b) => b.count - a.count);

    const topBlockedDomains: TopDomainItem[] = Array.from(domainCounts.entries())
      .map(([domain, info]) => ({
        domain,
        category: info.category,
        count: info.count,
      }))
      .sort((a, b) => b.count - a.count)
      .slice(0, 8);

    const seriesBuckets = buildTimeSeriesBuckets(selectedTimeRange, logsInWindow, nowMs);

    return {
      timeRange: selectedTimeRange,
      blockedCount: blocked,
      allowedCount: allowed,
      blockRatePercent,
      seriesBuckets,
      categoryStats,
      topBlockedDomains,
      recentLogs: dnsLogs.slice(0, 60),
    };
  }, [dnsLogs, selectedTimeRange, nowMs]);

  return {
    settings,
    isShieldActive,
    filterSources,
    userRules,
    activeRuleCount,
    isSyncing,
    syncMessage,
    selectedTimeRange,
    domainCheckResult,
    isInspectingDomain,
    totalBlockedAllTime,
    totalAllowedAllTime,
    analysisState,
    resolvedIsDark,
    colorScheme,
    semanticColors,
    glassStyle,
    toggleShield,
    selectTimeRange,
    inspectDomain,
    addUserRule,
    deleteUserRule,
    toggleFilterSource,
    syncAllLists,
    syncSingleList,
    addCustomFilterSource,
    deleteCustomFilterSource,
    reloadFilterEngine,
    clearLogs,
    dismissSyncMessage,
    setDynamicColor,
    setThemeMode,
    setSurfaceMode,
    setColorPalette,
    setGlassBlurIntensity,
    setGlassTintIntensity,
    setAmoledAmbientGlow,
    setReducedMotion,
    setUpstreamDns,
    setZeroIpResponse,
  };
}
