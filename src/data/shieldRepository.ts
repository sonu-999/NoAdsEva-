import bundledHostsRaw from './adaway_expanded_hosts.txt?raw';
import {
  FilterEngine,
  categorizeDomain,
  normalizeDomain,
  parseHostsLines,
  type DomainRuleEntry,
} from '../domain/filterEngine';
import type {
  DnsQueryLogEntity,
  DomainEvaluation,
  FilterSourceEntity,
  ShieldSettings,
  UserRuleEntity,
} from '../domain/types';

export const BUNDLED_SOURCE_ID = 'adaway_bundled_core';

const STORAGE_KEYS = {
  SETTINGS: 'noadseva_settings_v1',
  SOURCES: 'noadseva_sources_v1',
  RULES: 'noadseva_rules_v1',
  LOGS: 'noadseva_logs_v1',
  SHIELD_ACTIVE: 'noadseva_shield_active_v1',
  CACHE_PREFIX: 'noadseva_hosts_cache_',
};

export const DEFAULT_SETTINGS: ShieldSettings = {
  dynamicColor: false,
  themeMode: 'DARK',
  surfaceMode: 'PURE_BLACK_AMOLED',
  colorPalette: 'DYNAMIC_ACCENT',
  glassBlurIntensity: 0.72,
  glassTintIntensity: 0.5,
  amoledAmbientGlow: true,
  reducedMotion: false,
  upstreamDns: 'cloudflare',
  zeroIpResponse: false,
};

function readBundledHosts(): string[] {
  return parseHostsLines(bundledHostsRaw);
}

// Keep parsed remote host arrays in memory so large lists work even if localStorage quota is tight
const memoryHostsCache = new Map<string, string[]>();

function getCachedDomains(sourceId: string): string[] {
  const mem = memoryHostsCache.get(sourceId);
  if (mem) return mem;
  try {
    const raw = localStorage.getItem(`${STORAGE_KEYS.CACHE_PREFIX}${sourceId}`);
    if (!raw) return [];
    const parsed = raw.split('\n').filter(Boolean);
    memoryHostsCache.set(sourceId, parsed);
    return parsed;
  } catch {
    return [];
  }
}

function saveCachedDomains(sourceId: string, domains: string[]): void {
  memoryHostsCache.set(sourceId, domains);
  try {
    // Cap localStorage cache string at ~1.2MB per source to avoid quota exhaustion across multiple lists
    const joined = domains.slice(0, 45000).join('\n');
    localStorage.setItem(`${STORAGE_KEYS.CACHE_PREFIX}${sourceId}`, joined);
  } catch {
    // Memory cache still holds the full list for the current session
  }
}

function removeCachedDomains(sourceId: string): void {
  memoryHostsCache.delete(sourceId);
  try {
    localStorage.removeItem(`${STORAGE_KEYS.CACHE_PREFIX}${sourceId}`);
  } catch {
    // Ignore storage cleanup errors
  }
}

export function buildDefaultFilterSources(): FilterSourceEntity[] {
  const bundled = readBundledHosts();
  const now = Date.now();
  return [
    {
      id: BUNDLED_SOURCE_ID,
      name: 'AdAway Core + Mobile Shield',
      description:
        'Pre-bundled offline protection covering AdAway core ad servers, mobile ad SDKs, OEM telemetry, and cross-app trackers.',
      url: 'https://raw.githubusercontent.com/AdAway/adaway.github.io/master/hosts.txt',
      categoryTag: 'Core Offline',
      isBuiltIn: true,
      isEnabled: true,
      domainCount: bundled.length,
      lastSyncedAt: now,
      lastSyncStatus: 'Bundled',
    },
    {
      id: 'adaway_official',
      name: 'AdAway Official Hosts',
      description: 'Primary community-curated mobile ad & tracker hosts list from the AdAway GitHub project.',
      url: 'https://raw.githubusercontent.com/AdAway/adaway.github.io/master/hosts.txt',
      categoryTag: 'AdAway Official',
      isBuiltIn: true,
      isEnabled: true,
      domainCount: getCachedDomains('adaway_official').length,
      lastSyncedAt: 0,
      lastSyncStatus: getCachedDomains('adaway_official').length > 0 ? 'Cached' : 'Ready to sync',
    },
    {
      id: 'stevenblack_unified',
      name: 'StevenBlack Unified Hosts',
      description: 'Consolidated adware + malware hosts merging AdAway, MVPS, and Dan Pollock sources.',
      url: 'https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts',
      categoryTag: 'Ads & Malware',
      isBuiltIn: true,
      isEnabled: true,
      domainCount: getCachedDomains('stevenblack_unified').length,
      lastSyncedAt: 0,
      lastSyncStatus: getCachedDomains('stevenblack_unified').length > 0 ? 'Cached' : 'Ready to sync',
    },
    {
      id: 'perflyst_android',
      name: 'Android Tracking & Telemetry',
      description: 'Specialized Android SDK analytics, device telemetry, and mobile attribution blockers.',
      url: 'https://raw.githubusercontent.com/Perflyst/PiHoleBlocklist/master/android-tracking.txt',
      categoryTag: 'Mobile Trackers',
      isBuiltIn: true,
      isEnabled: true,
      domainCount: getCachedDomains('perflyst_android').length,
      lastSyncedAt: 0,
      lastSyncStatus: getCachedDomains('perflyst_android').length > 0 ? 'Cached' : 'Ready to sync',
    },
    {
      id: 'peter_lowe',
      name: "Peter Lowe's Ad & Tracker List",
      description: 'Compact, zero-false-positive list targeting ad servers and tracking pixels.',
      url: 'https://pgl.yoyo.org/adservers/serverlist.php?hostformat=hosts&showintro=0&mimetype=plaintext',
      categoryTag: 'Low False-Positive',
      isBuiltIn: true,
      isEnabled: true,
      domainCount: getCachedDomains('peter_lowe').length,
      lastSyncedAt: 0,
      lastSyncStatus: getCachedDomains('peter_lowe').length > 0 ? 'Cached' : 'Ready to sync',
    },
    {
      id: 'hagezi_light',
      name: 'HaGeZi Multi Light',
      description: 'Expanded DNS blocklist covering ads, affiliate links, trackers, and native OS telemetry.',
      url: 'https://raw.githubusercontent.com/hagezi/dns-blocklists/main/hosts/light.txt',
      categoryTag: 'Expanded Trackers',
      isBuiltIn: true,
      isEnabled: false,
      domainCount: getCachedDomains('hagezi_light').length,
      lastSyncedAt: 0,
      lastSyncStatus: getCachedDomains('hagezi_light').length > 0 ? 'Cached' : 'Optional',
    },
    {
      id: 'someone_who_cares',
      name: "Dan Pollock's Hosts",
      description: 'Long-running privacy list targeting shock sites, adware, and behavioral tracking.',
      url: 'https://someonewhocares.org/hosts/zero/hosts',
      categoryTag: 'Privacy Hosts',
      isBuiltIn: true,
      isEnabled: false,
      domainCount: getCachedDomains('someone_who_cares').length,
      lastSyncedAt: 0,
      lastSyncStatus: getCachedDomains('someone_who_cares').length > 0 ? 'Cached' : 'Optional',
    },
  ];
}

export function loadSettings(): ShieldSettings {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.SETTINGS);
    if (!raw) return DEFAULT_SETTINGS;
    return { ...DEFAULT_SETTINGS, ...JSON.parse(raw) };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

export function saveSettings(settings: ShieldSettings): void {
  try {
    localStorage.setItem(STORAGE_KEYS.SETTINGS, JSON.stringify(settings));
  } catch {
    // Ignore storage failures
  }
}

export function loadFilterSources(): FilterSourceEntity[] {
  const defaults = buildDefaultFilterSources();
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.SOURCES);
    if (!raw) return defaults;
    const saved = JSON.parse(raw) as FilterSourceEntity[];
    const savedMap = new Map(saved.map((s) => [s.id, s]));
    const merged: FilterSourceEntity[] = defaults.map((def) => {
      const existing = savedMap.get(def.id);
      if (!existing) return def;
      return {
        ...def,
        isEnabled: existing.isEnabled,
        domainCount:
          def.id === BUNDLED_SOURCE_ID ? def.domainCount : existing.domainCount || def.domainCount,
        lastSyncedAt: existing.lastSyncedAt || def.lastSyncedAt,
        lastSyncStatus: existing.lastSyncStatus || def.lastSyncStatus,
      };
    });
    for (const s of saved) {
      if (!s.isBuiltIn) {
        merged.push(s);
      }
    }
    return merged;
  } catch {
    return defaults;
  }
}

export function saveFilterSources(sources: FilterSourceEntity[]): void {
  try {
    localStorage.setItem(STORAGE_KEYS.SOURCES, JSON.stringify(sources));
  } catch {
    // Ignore storage failures
  }
}

export function loadUserRules(): UserRuleEntity[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.RULES);
    if (!raw) return [];
    return JSON.parse(raw) as UserRuleEntity[];
  } catch {
    return [];
  }
}

export function saveUserRules(rules: UserRuleEntity[]): void {
  try {
    localStorage.setItem(STORAGE_KEYS.RULES, JSON.stringify(rules));
  } catch {
    // Ignore storage failures
  }
}

export function loadDnsLogs(): DnsQueryLogEntity[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.LOGS);
    if (!raw) return [];
    return JSON.parse(raw) as DnsQueryLogEntity[];
  } catch {
    return [];
  }
}

export function saveDnsLogs(logs: DnsQueryLogEntity[]): void {
  try {
    // Keep latest 1500 logs in localStorage
    localStorage.setItem(STORAGE_KEYS.LOGS, JSON.stringify(logs.slice(0, 1500)));
  } catch {
    // Ignore storage failures
  }
}

export function loadShieldActive(): boolean {
  try {
    return localStorage.getItem(STORAGE_KEYS.SHIELD_ACTIVE) === 'true';
  } catch {
    return false;
  }
}

export function saveShieldActive(active: boolean): void {
  try {
    localStorage.setItem(STORAGE_KEYS.SHIELD_ACTIVE, String(active));
  } catch {
    // Ignore storage failures
  }
}

export function computeActiveRuleCount(
  sources: FilterSourceEntity[],
  rules: UserRuleEntity[],
): number {
  const seen = new Set<string>();
  const bundled = readBundledHosts();

  for (const rule of rules) {
    if (rule.ruleType === 'BLOCK') {
      seen.add(rule.domain);
    }
  }
  for (const source of sources) {
    if (!source.isEnabled) continue;
    const domains = source.id === BUNDLED_SOURCE_ID ? bundled : getCachedDomains(source.id);
    for (const domain of domains) {
      seen.add(domain);
    }
  }
  return seen.size;
}

export function rebuildFilterEngine(
  engine: FilterEngine,
  sources: FilterSourceEntity[],
  rules: UserRuleEntity[],
): number {
  const allowlist = new Set<string>();
  const customBlocklist = new Set<string>();

  for (const rule of rules) {
    if (rule.ruleType === 'ALLOW') {
      allowlist.add(rule.domain);
    } else {
      customBlocklist.add(rule.domain);
    }
  }

  const domainMap = new Map<string, DomainRuleEntry>();
  const bundled = readBundledHosts();

  for (const source of sources) {
    if (!source.isEnabled) continue;
    const domains = source.id === BUNDLED_SOURCE_ID ? bundled : getCachedDomains(source.id);
    for (const domain of domains) {
      if (!domainMap.has(domain)) {
        domainMap.set(domain, {
          category: categorizeDomain(domain, source.categoryTag),
          sourceName: source.name,
        });
      }
    }
  }

  engine.updateSnapshot(allowlist, customBlocklist, domainMap);
  return engine.activeRuleCount;
}

export async function fetchAndCacheRemoteSource(
  source: FilterSourceEntity,
): Promise<{ ok: boolean; domainCount: number; status: string }> {
  if (source.id === BUNDLED_SOURCE_ID) {
    const bundled = readBundledHosts();
    return { ok: true, domainCount: bundled.length, status: 'Bundled' };
  }

  try {
    const response = await fetch(`/api/fetch-hosts?url=${encodeURIComponent(source.url)}`);
    if (!response.ok) {
      const hasCache = getCachedDomains(source.id).length > 0;
      return {
        ok: false,
        domainCount: hasCache ? getCachedDomains(source.id).length : source.domainCount,
        status: `HTTP ${response.status}`,
      };
    }

    const text = await response.text();
    const parsed = parseHostsLines(text);
    const unique = Array.from(new Set(parsed));
    saveCachedDomains(source.id, unique);
    return {
      ok: true,
      domainCount: unique.length,
      status: 'Synced',
    };
  } catch {
    const cached = getCachedDomains(source.id);
    return {
      ok: false,
      domainCount: cached.length > 0 ? cached.length : source.domainCount,
      status: cached.length > 0 ? 'Offline (Cached)' : 'Offline',
    };
  }
}

export function deleteSourceCache(sourceId: string): void {
  removeCachedDomains(sourceId);
}

export async function inspectDomainWithOptionalDoh(
  engine: FilterEngine,
  rawDomain: string,
  upstreamDns: string,
  zeroIpResponse: boolean,
): Promise<DomainEvaluation> {
  const baseEval = engine.evaluateDomain(rawDomain);
  const normalized = normalizeDomain(rawDomain);
  if (!normalized) return baseEval;

  if (baseEval.isBlocked) {
    return {
      ...baseEval,
      dohLatencyMs: 1,
      dohAnswers: zeroIpResponse ? [{ ip: '0.0.0.0', ttl: 60 }] : [],
    };
  }

  try {
    const resp = await fetch(
      `/api/doh-resolve?domain=${encodeURIComponent(normalized)}&provider=${encodeURIComponent(upstreamDns)}`,
    );
    if (resp.ok) {
      const data = (await resp.json()) as {
        latencyMs?: number;
        answers?: Array<{ ip: string; ttl: number }>;
      };
      return {
        ...baseEval,
        dohLatencyMs: data.latencyMs ?? 12,
        dohAnswers: data.answers ?? [],
      };
    }
  } catch {
    // Fallback gracefully
  }
  return baseEval;
}

// Curated realistic sample DNS traffic stream evaluated live through FilterEngine when Shield is active
const TRAFFIC_SAMPLE_DOMAINS = [
  'googleads.g.doubleclick.net',
  'pagead2.googlesyndication.com',
  'app-measurement.com',
  'analytics.tiktok.com',
  'graph.facebook.com',
  'pixel.facebook.com',
  'metrics.samsung.com',
  'data.mistat.xiaomi.com',
  'api.mixpanel.com',
  'events.appsflyer.com',
  'trc.taboola.com',
  'widgets.outbrain.com',
  'ads.pubmatic.com',
  'ib.adnxs.com',
  'popads.net',
  'ingest.sentry.io',
  'api.segment.io',
  'clarity.ms',
  'wikipedia.org',
  'api.github.com',
  'cdn.jsdelivr.net',
  'fonts.gstatic.com',
  'news.ycombinator.com',
  'duckduckgo.com',
  'mozilla.org',
  'kernel.org',
  'signal.org',
  'proton.me',
  'openstreetmap.org',
];

export function pickSampleDnsDomain(): string {
  const index = Math.floor(Math.random() * TRAFFIC_SAMPLE_DOMAINS.length);
  return TRAFFIC_SAMPLE_DOMAINS[index];
}
