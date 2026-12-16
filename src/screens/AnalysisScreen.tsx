import { useState } from 'react';
import {
  Activity,
  Ban,
  BarChart3,
  CheckCircle2,
  Shield,
  Trash2,
} from 'lucide-react';
import { AnimatedCounterText } from '../components/ExpressiveComponents';
import { LiquidGlassSurface } from '../components/LiquidGlassSurface';
import {
  ANALYSIS_TIME_RANGES,
  TRACKER_CATEGORIES,
  type AnalysisTimeRangeId,
  type AnalysisUiState,
  type TimeSeriesBucket,
  type TrackerCategoryId,
} from '../domain/types';
import {
  hexToRgba,
  type ColorSchemeTokens,
  type LiquidGlassStyle,
  type ShieldSemanticColors,
} from '../theme/palettes';

interface AnalysisScreenProps {
  uiState: AnalysisUiState;
  isShieldActive: boolean;
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
  semantic: ShieldSemanticColors;
  onSelectTimeRange: (range: AnalysisTimeRangeId) => void;
  onClearLogs: () => void;
  onToggleShield: () => void;
  onAllowDomain: (domain: string) => void;
  onBlockDomain: (domain: string) => void;
}

function categoryAccentColor(
  category: TrackerCategoryId,
  semantic: ShieldSemanticColors,
): string {
  switch (category) {
    case 'ADVERTISING':
    case 'CUSTOM_BLOCK':
      return semantic.blockedAccent;
    case 'ANALYTICS_TRACKER':
      return semantic.trackerAccent;
    case 'SOCIAL_TRACKER':
      return semantic.socialAccent;
    case 'OEM_TELEMETRY':
      return semantic.telemetryAccent;
    case 'MALWARE_PHISHING':
      return semantic.malwareAccent;
    case 'ALLOWED':
      return semantic.allowedAccent;
  }
}

function BlockEfficiencyGauge({
  percent,
  accentColor,
  trackColor,
}: {
  percent: number;
  accentColor: string;
  trackColor: string;
}) {
  const clamped = Math.max(0, Math.min(100, percent));
  const size = 88;
  const stroke = 9;
  const r = (size - stroke) / 2;
  const cx = size / 2;
  const cy = size / 2;
  const circumference = 2 * Math.PI * r;
  const arcTotal = circumference * (260 / 360);
  const arcFill = arcTotal * (clamped / 100);

  return (
    <div className="relative flex items-center justify-center w-[88px] h-[88px]">
      <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`} className="rotate-[140deg]">
        <circle
          cx={cx}
          cy={cy}
          r={r}
          fill="none"
          stroke={trackColor}
          strokeWidth={stroke}
          strokeDasharray={`${arcTotal} ${circumference}`}
          strokeLinecap="round"
        />
        <circle
          cx={cx}
          cy={cy}
          r={r}
          fill="none"
          stroke={accentColor}
          strokeWidth={stroke}
          strokeDasharray={`${arcFill} ${circumference}`}
          strokeLinecap="round"
          className="transition-all duration-500 ease-[cubic-bezier(0.16,1,0.3,1)]"
        />
      </svg>
      <span className="absolute font-display text-lg font-bold tabular-nums">
        {Math.round(clamped)}%
      </span>
    </div>
  );
}

function BlockingActivityChart({
  buckets,
  blockedColor,
  allowedColor,
  glassStyle,
  scheme,
}: {
  buckets: TimeSeriesBucket[];
  blockedColor: string;
  allowedColor: string;
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
}) {
  const [selectedIdx, setSelectedIdx] = useState<number | null>(null);
  const maxVal = Math.max(
    1,
    ...buckets.map((b) => Math.max(b.blockedCount, b.allowedCount)),
  );

  const chartH = 160;
  const chartW = 560;
  const slotW = buckets.length > 0 ? chartW / buckets.length : chartW;
  const barW = Math.min(18, Math.max(8, slotW * 0.25));
  const gap = 4;

  const curvePts = buckets.map((b, i) => {
    const cx = slotW * i + slotW / 2 - barW / 2 - gap / 2;
    const h = b.blockedCount > 0 ? Math.max(4, (b.blockedCount / maxVal) * (chartH - 14)) : 0;
    return { x: cx, y: chartH - h };
  });

  const trendPath = (() => {
    if (curvePts.length < 2) return '';
    let d = `M ${curvePts[0].x} ${curvePts[0].y}`;
    for (let i = 1; i < curvePts.length; i++) {
      const prev = curvePts[i - 1];
      const curr = curvePts[i];
      const midX = (prev.x + curr.x) / 2;
      d += ` C ${midX} ${prev.y}, ${midX} ${curr.y}, ${curr.x} ${curr.y}`;
    }
    return d;
  })();

  const selectedBucket =
    selectedIdx !== null && selectedIdx >= 0 && selectedIdx < buckets.length
      ? buckets[selectedIdx]
      : null;

  return (
    <LiquidGlassSurface
      glassStyle={glassStyle}
      scheme={scheme}
      accentGlowColor={hexToRgba(blockedColor, 0.32)}
      testId="blocking_activity_chart_card"
    >
      <div className="p-5">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <Activity size={18} style={{ color: scheme.primary }} />
            <h3 className="text-base font-semibold">Blocking Activity</h3>
          </div>
          <div className="flex items-center gap-4 text-xs" style={{ color: scheme.onSurfaceVariant }}>
            <span className="inline-flex items-center gap-1.5">
              <span className="w-2 h-2 rounded-full" style={{ backgroundColor: blockedColor }} />
              Blocked
            </span>
            <span className="inline-flex items-center gap-1.5">
              <span className="w-2 h-2 rounded-full" style={{ backgroundColor: allowedColor }} />
              Allowed
            </span>
          </div>
        </div>

        <p className="mt-1.5 text-xs tabular-nums" style={{ color: scheme.onSurfaceVariant }}>
          {selectedBucket
            ? `${selectedBucket.label}: ${selectedBucket.blockedCount} blocked · ${selectedBucket.allowedCount} allowed`
            : 'Click any column to inspect bucket breakdown'}
        </p>

        <div className="mt-4">
          <svg
            viewBox={`0 0 ${chartW} ${chartH}`}
            className="w-full h-44 overflow-visible"
            role="img"
            aria-label="Blocking activity over time"
          >
            <defs>
              <linearGradient id="blockedBarGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stopColor={blockedColor} stopOpacity="1" />
                <stop offset="100%" stopColor={blockedColor} stopOpacity="0.62" />
              </linearGradient>
            </defs>

            {/* Horizontal guidelines */}
            {[0, 1, 2, 3].map((step) => {
              const y = (chartH / 3) * step;
              return (
                <line
                  key={step}
                  x1={0}
                  y1={y}
                  x2={chartW}
                  y2={y}
                  stroke={hexToRgba(scheme.outlineVariant, 0.45)}
                  strokeWidth={1}
                />
              );
            })}

            {buckets.map((bucket, idx) => {
              const centerX = slotW * idx + slotW / 2;
              const isSelected = selectedIdx === idx;
              const blockedH =
                bucket.blockedCount > 0
                  ? Math.max(4, (bucket.blockedCount / maxVal) * (chartH - 14))
                  : 0;
              const allowedH =
                bucket.allowedCount > 0
                  ? Math.max(4, (bucket.allowedCount / maxVal) * (chartH - 14))
                  : 0;

              return (
                <g
                  key={bucket.label}
                  className="cursor-pointer"
                  onClick={() => setSelectedIdx((prev) => (prev === idx ? null : idx))}
                >
                  <rect
                    x={slotW * idx + 4}
                    y={0}
                    width={slotW - 8}
                    height={chartH}
                    rx={10}
                    fill={isSelected ? hexToRgba(blockedColor, 0.1) : 'transparent'}
                  />
                  {allowedH > 0 && (
                    <rect
                      x={centerX + gap / 2}
                      y={chartH - allowedH}
                      width={barW}
                      height={allowedH}
                      rx={5}
                      fill={allowedColor}
                      opacity={isSelected || selectedIdx === null ? 0.75 : 0.35}
                    />
                  )}
                  {blockedH > 0 && (
                    <rect
                      x={centerX - barW - gap / 2}
                      y={chartH - blockedH}
                      width={barW}
                      height={blockedH}
                      rx={5}
                      fill="url(#blockedBarGrad)"
                      opacity={isSelected || selectedIdx === null ? 1 : 0.5}
                    />
                  )}
                </g>
              );
            })}

            {trendPath && (
              <path
                d={trendPath}
                fill="none"
                stroke={hexToRgba(blockedColor, 0.85)}
                strokeWidth={2.5}
                strokeLinecap="round"
              />
            )}
          </svg>

          <div className="mt-2 grid" style={{ gridTemplateColumns: `repeat(${buckets.length}, 1fr)` }}>
            {buckets.map((bucket, idx) => (
              <span
                key={bucket.label}
                className="text-center font-mono-tabular text-[11px]"
                style={{
                  color: selectedIdx === idx ? scheme.primary : scheme.onSurfaceVariant,
                }}
              >
                {bucket.label}
              </span>
            ))}
          </div>
        </div>
      </div>
    </LiquidGlassSurface>
  );
}

export function AnalysisScreen({
  uiState,
  isShieldActive,
  glassStyle,
  scheme,
  semantic,
  onSelectTimeRange,
  onClearLogs,
  onToggleShield,
  onAllowDomain,
  onBlockDomain,
}: AnalysisScreenProps) {
  const hasData = uiState.blockedCount + uiState.allowedCount > 0;
  const activeRangeLabel =
    ANALYSIS_TIME_RANGES.find((r) => r.id === uiState.timeRange)?.label ?? '24H';

  return (
    <div className="space-y-4 animate-screen-enter" data-testid="analysis_screen_list">
      {/* Header */}
      <header className="flex items-center justify-between gap-4">
        <div>
          <h1
            className="font-display text-[28px] leading-tight font-bold tracking-tight"
            style={{ color: scheme.onSurface }}
          >
            Analysis
          </h1>
          <div className="mt-0.5 flex items-center gap-2 text-sm" style={{ color: scheme.onSurfaceVariant }}>
            {isShieldActive && (
              <span
                aria-hidden="true"
                className="w-2 h-2 rounded-full animate-pulse"
                style={{ backgroundColor: semantic.protectedAccent }}
              />
            )}
            <span>
              {isShieldActive
                ? 'Real-time DNS telemetry active'
                : 'Showing recorded query telemetry'}
            </span>
          </div>
        </div>

        {uiState.recentLogs.length > 0 && (
          <button
            type="button"
            onClick={onClearLogs}
            data-testid="clear_analysis_logs_button"
            className="inline-flex items-center gap-1.5 px-3 py-2 rounded-xl text-sm font-medium cursor-pointer hover:bg-white/10 transition-colors"
            style={{ color: scheme.primary }}
          >
            <Trash2 size={16} />
            <span>Clear</span>
          </button>
        )}
      </header>

      {/* Time Range Segmented Selector */}
      <div
        className="grid grid-cols-4 gap-1 p-1 rounded-2xl border"
        data-testid="analysis_time_range_selector"
        style={{
          backgroundColor: scheme.surfaceContainerLow,
          borderColor: glassStyle.subtleDividerBorder,
        }}
      >
        {ANALYSIS_TIME_RANGES.map((range) => {
          const selected = uiState.timeRange === range.id;
          return (
            <button
              key={range.id}
              type="button"
              onClick={() => onSelectTimeRange(range.id)}
              className="py-2 px-3 rounded-xl text-sm font-semibold cursor-pointer transition-colors"
              style={{
                backgroundColor: selected ? scheme.primaryContainer : 'transparent',
                color: selected ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
              }}
            >
              {range.label}
            </button>
          );
        })}
      </div>

      {/* KPI Row + Efficiency Gauge */}
      <div className="grid grid-cols-1 sm:grid-cols-12 gap-3">
        <LiquidGlassSurface
          glassStyle={glassStyle}
          scheme={scheme}
          tintColor={hexToRgba(semantic.blockedContainer, 0.56)}
          accentGlowColor={semantic.blockedAccent}
          className="sm:col-span-7"
          testId="analysis_blocked_kpi_card"
        >
          <div className="p-5">
            <p className="text-sm font-semibold" style={{ color: semantic.blockedAccent }}>
              Blocked ({activeRangeLabel})
            </p>
            <div className="mt-2">
              <AnimatedCounterText
                count={uiState.blockedCount}
                className="font-display text-[40px] leading-tight font-bold"
              />
            </div>
            <p className="mt-1 text-xs tabular-nums" style={{ color: scheme.onSurfaceVariant }}>
              {uiState.allowedCount.toLocaleString()} clean queries allowed
            </p>
          </div>
        </LiquidGlassSurface>

        <LiquidGlassSurface
          glassStyle={glassStyle}
          scheme={scheme}
          elevated
          accentGlowColor={scheme.primary}
          className="sm:col-span-5"
          testId="analysis_rate_gauge_card"
        >
          <div className="p-4 flex flex-col items-center justify-center h-full">
            <BlockEfficiencyGauge
              percent={uiState.blockRatePercent}
              accentColor={scheme.primary}
              trackColor={scheme.surfaceContainerHighest}
            />
            <span className="mt-1 text-xs font-medium" style={{ color: scheme.onSurfaceVariant }}>
              Block Rate
            </span>
          </div>
        </LiquidGlassSurface>
      </div>

      {!hasData ? (
        <LiquidGlassSurface
          glassStyle={glassStyle}
          scheme={scheme}
          elevated
          accentGlowColor={hexToRgba(scheme.primary, 0.35)}
          roundedClass="rounded-[32px]"
          testId="analysis_empty_state"
        >
          <div className="flex flex-col items-center text-center px-6 py-9">
            <div
              className="w-16 h-16 rounded-full flex items-center justify-center"
              style={{
                backgroundColor: scheme.primaryContainer,
                color: scheme.onPrimaryContainer,
              }}
            >
              <BarChart3 size={30} />
            </div>
            <h2 className="mt-4 font-display text-xl font-semibold">Waiting for DNS Traffic</h2>
            <p className="mt-1.5 text-sm max-w-md" style={{ color: scheme.onSurfaceVariant }}>
              {isShieldActive
                ? 'NoAdseva is actively listening. Real-time ad & tracker charts are populating now.'
                : 'Enable the NoAdseva DNS Shield or inspect a domain on the Shield tab to start recording real-time blocking analytics.'}
            </p>
            {!isShieldActive && (
              <button
                type="button"
                onClick={onToggleShield}
                className="mt-5 inline-flex items-center gap-2 h-12 px-6 rounded-full text-sm font-semibold cursor-pointer"
                style={{
                  backgroundColor: scheme.primary,
                  color: scheme.onPrimary,
                }}
              >
                <Shield size={17} />
                <span>Enable DNS Protection</span>
              </button>
            )}
          </div>
        </LiquidGlassSurface>
      ) : (
        <>
          <BlockingActivityChart
            buckets={uiState.seriesBuckets}
            blockedColor={semantic.blockedAccent}
            allowedColor={semantic.allowedAccent}
            glassStyle={glassStyle}
            scheme={scheme}
          />

          {uiState.categoryStats.length > 0 && (
            <LiquidGlassSurface
              glassStyle={glassStyle}
              scheme={scheme}
              testId="category_breakdown_card"
            >
              <div className="p-5 space-y-3">
                <h3 className="text-base font-semibold">Blocked by Category</h3>
                {uiState.categoryStats.map((item) => {
                  const accent = categoryAccentColor(item.category, semantic);
                  const pct = Math.max(1, Math.round(item.fraction * 100));
                  const widthPct = Math.max(4, Math.min(100, item.fraction * 100));
                  return (
                    <div key={item.category} className="space-y-1.5">
                      <div className="flex items-center justify-between text-sm">
                        <span className="font-medium">
                          {TRACKER_CATEGORIES[item.category].displayName}
                        </span>
                        <span className="font-mono-tabular text-xs font-medium" style={{ color: accent }}>
                          {item.count.toLocaleString()} ({pct}%)
                        </span>
                      </div>
                      <div
                        className="w-full h-2.5 rounded-full overflow-hidden"
                        style={{ backgroundColor: scheme.surfaceContainerHighest }}
                      >
                        <div
                          className="h-full rounded-full transition-all duration-500 ease-[cubic-bezier(0.16,1,0.3,1)]"
                          style={{
                            width: `${widthPct}%`,
                            backgroundColor: accent,
                          }}
                        />
                      </div>
                    </div>
                  );
                })}
              </div>
            </LiquidGlassSurface>
          )}

          {uiState.topBlockedDomains.length > 0 && (
            <LiquidGlassSurface glassStyle={glassStyle} scheme={scheme}>
              <div className="p-5 space-y-3">
                <h3 className="text-base font-semibold">Top Blocked Trackers &amp; Ads</h3>
                <div className="divide-y" style={{ borderColor: glassStyle.subtleDividerBorder }}>
                  {uiState.topBlockedDomains.map((item) => {
                    const catColor = categoryAccentColor(item.category, semantic);
                    return (
                      <div
                        key={item.domain}
                        className="py-2.5 first:pt-0 last:pb-0 flex items-center justify-between gap-3"
                      >
                        <div className="min-w-0 flex-1">
                          <p className="text-sm font-mono-tabular truncate">{item.domain}</p>
                          <p className="text-xs" style={{ color: catColor }}>
                            {TRACKER_CATEGORIES[item.category].displayName}
                          </p>
                        </div>
                        <span
                          className="font-mono-tabular text-xs font-semibold shrink-0"
                          style={{ color: catColor }}
                        >
                          {item.count} hits
                        </span>
                      </div>
                    );
                  })}
                </div>
              </div>
            </LiquidGlassSurface>
          )}

          {/* Live Query Feed */}
          <div className="space-y-2.5">
            <div className="flex items-center justify-between">
              <h3 className="text-base font-semibold">Live Query Feed</h3>
              <span className="font-mono-tabular text-xs" style={{ color: scheme.onSurfaceVariant }}>
                Latest {uiState.recentLogs.length}
              </span>
            </div>

            <div className="space-y-2">
              {uiState.recentLogs.map((log) => {
                const isBlocked = log.action === 'BLOCKED';
                const accent = isBlocked
                  ? categoryAccentColor(log.category, semantic)
                  : semantic.protectedAccent;
                const timeStr = new Date(log.timestamp).toLocaleTimeString([], {
                  hour: '2-digit',
                  minute: '2-digit',
                  second: '2-digit',
                });

                return (
                  <button
                    key={log.id}
                    type="button"
                    onClick={() =>
                      isBlocked ? onAllowDomain(log.domain) : onBlockDomain(log.domain)
                    }
                    title={isBlocked ? 'Click to allowlist domain' : 'Click to block domain'}
                    className="w-full flex items-center gap-3 px-4 py-3 rounded-2xl border text-left cursor-pointer transition-colors hover:brightness-110"
                    style={{
                      backgroundColor: scheme.surfaceContainerLow,
                      borderColor: glassStyle.subtleDividerBorder,
                    }}
                  >
                    {isBlocked ? (
                      <Ban size={18} style={{ color: accent }} className="shrink-0" />
                    ) : (
                      <CheckCircle2 size={18} style={{ color: accent }} className="shrink-0" />
                    )}
                    <div className="min-w-0 flex-1">
                      <p className="text-sm font-mono-tabular truncate">{log.domain}</p>
                      <p
                        className="text-xs font-mono-tabular truncate"
                        style={{ color: scheme.onSurfaceVariant }}
                      >
                        {log.sourceName} · {timeStr} · {log.latencyMs}ms
                      </p>
                    </div>
                    <span
                      className="text-xs font-semibold shrink-0"
                      style={{ color: accent }}
                    >
                      {isBlocked ? TRACKER_CATEGORIES[log.category].shortLabel : 'Clean'}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>
        </>
      )}
    </div>
  );
}
