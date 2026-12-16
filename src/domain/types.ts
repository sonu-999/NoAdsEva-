export type TrackerCategoryId =
  | 'ADVERTISING'
  | 'ANALYTICS_TRACKER'
  | 'SOCIAL_TRACKER'
  | 'OEM_TELEMETRY'
  | 'MALWARE_PHISHING'
  | 'CUSTOM_BLOCK'
  | 'ALLOWED';

export interface TrackerCategoryMeta {
  id: TrackerCategoryId;
  displayName: string;
  shortLabel: string;
}

export const TRACKER_CATEGORIES: Record<TrackerCategoryId, TrackerCategoryMeta> = {
  ADVERTISING: { id: 'ADVERTISING', displayName: 'Advertising', shortLabel: 'Ads' },
  ANALYTICS_TRACKER: { id: 'ANALYTICS_TRACKER', displayName: 'Analytics & Trackers', shortLabel: 'Trackers' },
  SOCIAL_TRACKER: { id: 'SOCIAL_TRACKER', displayName: 'Social Pixels', shortLabel: 'Social' },
  OEM_TELEMETRY: { id: 'OEM_TELEMETRY', displayName: 'Device Telemetry', shortLabel: 'Telemetry' },
  MALWARE_PHISHING: { id: 'MALWARE_PHISHING', displayName: 'Malware & Adware', shortLabel: 'Threats' },
  CUSTOM_BLOCK: { id: 'CUSTOM_BLOCK', displayName: 'Custom Rules', shortLabel: 'Custom' },
  ALLOWED: { id: 'ALLOWED', displayName: 'Allowed Traffic', shortLabel: 'Allowed' },
};

export type AnalysisTimeRangeId = 'HOUR_1' | 'HOURS_24' | 'DAYS_7' | 'ALL_TIME';

export interface AnalysisTimeRangeOption {
  id: AnalysisTimeRangeId;
  label: string;
  hours: number;
}

export const ANALYSIS_TIME_RANGES: AnalysisTimeRangeOption[] = [
  { id: 'HOUR_1', label: '1H', hours: 1 },
  { id: 'HOURS_24', label: '24H', hours: 24 },
  { id: 'DAYS_7', label: '7D', hours: 24 * 7 },
  { id: 'ALL_TIME', label: 'All', hours: 24 * 365 },
];

export type UpstreamDnsId = 'cloudflare' | 'quad9' | 'adguard' | 'google';

export interface UpstreamDnsProvider {
  id: UpstreamDnsId;
  label: string;
  address: string;
  subtitle: string;
}

export const UPSTREAM_DNS_PROVIDERS: UpstreamDnsProvider[] = [
  { id: 'cloudflare', label: 'Cloudflare', address: '1.1.1.1', subtitle: 'Fast privacy-first resolver' },
  { id: 'quad9', label: 'Quad9', address: '9.9.9.9', subtitle: 'Threat & malware blocking DNS' },
  { id: 'adguard', label: 'AdGuard DNS', address: '94.140.14.14', subtitle: 'Secondary DNS-level ad filtering' },
  { id: 'google', label: 'Google DNS', address: '8.8.8.8', subtitle: 'Global low-latency resolver' },
];

export type ThemeModePreference = 'SYSTEM' | 'LIGHT' | 'DARK';

export type SurfaceModeId =
  | 'PURE_BLACK_AMOLED'
  | 'FROST_WHITE'
  | 'DEEP_SLATE_DARK'
  | 'SYSTEM_ADAPTIVE';

export interface SurfaceModeMeta {
  id: SurfaceModeId;
  label: string;
  shortLabel: string;
  subtitle: string;
  swatchColor: string;
}

export const SURFACE_MODES: SurfaceModeMeta[] = [
  {
    id: 'PURE_BLACK_AMOLED',
    label: 'AMOLED',
    shortLabel: 'AMOLED',
    subtitle: 'True #000000 pitch-black base',
    swatchColor: '#000000',
  },
  {
    id: 'FROST_WHITE',
    label: 'Frost White',
    shortLabel: 'Frost',
    subtitle: 'Clean bright optical glass',
    swatchColor: '#F6FAFE',
  },
  {
    id: 'DEEP_SLATE_DARK',
    label: 'Deep Slate',
    shortLabel: 'Slate',
    subtitle: 'Rich midnight slate dark',
    swatchColor: '#101826',
  },
  {
    id: 'SYSTEM_ADAPTIVE',
    label: 'Adaptive',
    shortLabel: 'Auto',
    subtitle: 'Follows system light or dark',
    swatchColor: 'var(--md-surface-container-highest)',
  },
];

export type AppColorPaletteId =
  | 'DYNAMIC_ACCENT'
  | 'MATERIAL_YOU'
  | 'CATPPUCCIN'
  | 'TOKYO_NIGHT'
  | 'NORD'
  | 'DRACULA'
  | 'GRUVBOX';

export interface ColorPaletteMeta {
  id: AppColorPaletteId;
  label: string;
  subtitle: string;
}

export const COLOR_PALETTES: ColorPaletteMeta[] = [
  { id: 'DYNAMIC_ACCENT', label: 'App Accent', subtitle: 'Adapts to shield protection state' },
  { id: 'MATERIAL_YOU', label: 'Material You', subtitle: 'Dynamic wallpaper palette' },
  { id: 'CATPPUCCIN', label: 'Catppuccin', subtitle: 'Mocha & Latte pastel harmony' },
  { id: 'TOKYO_NIGHT', label: 'Tokyo Night', subtitle: 'Neon indigo, cyan & violet' },
  { id: 'NORD', label: 'Nord', subtitle: 'Arctic frost blue & aurora' },
  { id: 'DRACULA', label: 'Dracula', subtitle: 'Vibrant violet, pink & cyan' },
  { id: 'GRUVBOX', label: 'Gruvbox', subtitle: 'Warm retro amber & sage' },
];

export interface FilterSourceEntity {
  id: string;
  name: string;
  description: string;
  url: string;
  categoryTag: string;
  isBuiltIn: boolean;
  isEnabled: boolean;
  domainCount: number;
  lastSyncedAt: number;
  lastSyncStatus: string;
}

export interface UserRuleEntity {
  domain: string;
  ruleType: 'BLOCK' | 'ALLOW';
  note: string;
  createdAt: number;
}

export interface DnsQueryLogEntity {
  id: number;
  domain: string;
  action: 'BLOCKED' | 'ALLOWED';
  category: TrackerCategoryId;
  sourceName: string;
  timestamp: number;
  latencyMs: number;
  responseIp?: string;
}

export interface ShieldSettings {
  dynamicColor: boolean;
  themeMode: ThemeModePreference;
  surfaceMode: SurfaceModeId;
  colorPalette: AppColorPaletteId;
  glassBlurIntensity: number;
  glassTintIntensity: number;
  amoledAmbientGlow: boolean;
  reducedMotion: boolean;
  upstreamDns: UpstreamDnsId;
  zeroIpResponse: boolean;
}

export interface DomainEvaluation {
  domain: string;
  isBlocked: boolean;
  category: TrackerCategoryId;
  matchedRule: string | null;
  sourceName: string;
  dohLatencyMs?: number;
  dohAnswers?: Array<{ ip: string; ttl: number }>;
}

export interface TimeSeriesBucket {
  label: string;
  blockedCount: number;
  allowedCount: number;
}

export interface CategoryStatItem {
  category: TrackerCategoryId;
  count: number;
  fraction: number;
}

export interface TopDomainItem {
  domain: string;
  category: TrackerCategoryId;
  count: number;
}

export interface AnalysisUiState {
  timeRange: AnalysisTimeRangeId;
  blockedCount: number;
  allowedCount: number;
  blockRatePercent: number;
  seriesBuckets: TimeSeriesBucket[];
  categoryStats: CategoryStatItem[];
  topBlockedDomains: TopDomainItem[];
  recentLogs: DnsQueryLogEntity[];
}

export type AppRoute = 'shield' | 'analysis' | 'filters' | 'rules' | 'theme_studio';
