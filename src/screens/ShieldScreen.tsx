import { useState } from 'react';
import {
  Ban,
  CheckCircle2,
  LineChart,
  Palette,
  Power,
  RefreshCw,
  Search,
  Server,
  ShieldAlert,
  ShieldCheck,
  ShieldPlus,
  SlidersHorizontal,
  X,
} from 'lucide-react';
import {
  AnimatedCounterText,
  ExpressiveLoadingIndicator,
  ExpressiveShieldOrb,
  ExpressiveSplitButton,
} from '../components/ExpressiveComponents';
import { LiquidGlassSurface } from '../components/LiquidGlassSurface';
import {
  SURFACE_MODES,
  TRACKER_CATEGORIES,
  UPSTREAM_DNS_PROVIDERS,
  type DomainEvaluation,
  type ShieldSettings,
  type SurfaceModeId,
  type UpstreamDnsId,
} from '../domain/types';
import {
  hexToRgba,
  type ColorSchemeTokens,
  type LiquidGlassStyle,
  type ShieldSemanticColors,
} from '../theme/palettes';

interface ShieldScreenProps {
  isShieldActive: boolean;
  totalBlocked: number;
  totalAllowed: number;
  activeRuleCount: number;
  enabledSourcesCount: number;
  isSyncing: boolean;
  settings: ShieldSettings;
  domainCheckResult: DomainEvaluation | null;
  isInspectingDomain: boolean;
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
  semantic: ShieldSemanticColors;
  onToggleShield: () => void;
  onSyncLists: () => void;
  onReloadEngine: () => void;
  onInspectDomain: (domain: string) => void;
  onAddRule: (domain: string, ruleType: 'BLOCK' | 'ALLOW') => void;
  onNavigateToAnalysis: () => void;
  onNavigateToFilters: () => void;
  onNavigateToThemeStudio: () => void;
  onSetDynamicColor: (enabled: boolean) => void;
  onSetSurfaceMode: (mode: SurfaceModeId) => void;
  onSetUpstreamDns: (provider: UpstreamDnsId) => void;
  onSetZeroIpResponse: (enabled: boolean) => void;
}

export function ShieldScreen({
  isShieldActive,
  totalBlocked,
  totalAllowed,
  activeRuleCount,
  enabledSourcesCount,
  isSyncing,
  settings,
  domainCheckResult,
  isInspectingDomain,
  glassStyle,
  scheme,
  semantic,
  onToggleShield,
  onSyncLists,
  onReloadEngine,
  onInspectDomain,
  onAddRule,
  onNavigateToAnalysis,
  onNavigateToFilters,
  onNavigateToThemeStudio,
  onSetDynamicColor,
  onSetSurfaceMode,
  onSetUpstreamDns,
  onSetZeroIpResponse,
}: ShieldScreenProps) {
  const [domainInput, setDomainInput] = useState('');
  const [showAppearanceSheet, setShowAppearanceSheet] = useState(false);

  const currentUpstream =
    UPSTREAM_DNS_PROVIDERS.find((p) => p.id === settings.upstreamDns) ?? UPSTREAM_DNS_PROVIDERS[0];

  const totalQueries = totalBlocked + totalAllowed;
  const blockPct = totalQueries > 0 ? Math.round((totalBlocked / totalQueries) * 100) : 0;

  const handleInspectSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (domainInput.trim()) {
      onInspectDomain(domainInput.trim());
    }
  };

  return (
    <div className="space-y-4 animate-screen-enter">
      {/* Expressive Top Header */}
      <header className="flex items-center justify-between gap-4">
        <div className="min-w-0 flex-1">
          <div className="flex items-center gap-3">
            <img
              src="/shield-launcher.jpg"
              alt="NoAdseva app icon"
              className="w-9 h-9 rounded-[10px] object-cover shrink-0"
            />
            <h1
              className="font-display text-[28px] leading-tight font-bold tracking-tight truncate"
              style={{ color: scheme.onSurface }}
            >
              NoAdseva
            </h1>
            <span
              className="text-xs font-medium whitespace-nowrap shrink-0"
              style={{ color: scheme.onSurfaceVariant }}
            >
              · AdAway DNS
            </span>
          </div>
          <p className="mt-0.5 text-sm truncate" style={{ color: scheme.onSurfaceVariant }}>
            {isShieldActive
              ? `Local DNS tunnel active · ${currentUpstream.label}`
              : 'Tap shield to activate device-wide DNS protection'}
          </p>
        </div>

        <div className="flex items-center gap-2 shrink-0">
          <LiquidGlassSurface
            glassStyle={glassStyle}
            scheme={scheme}
            elevated
            accentGlowColor={hexToRgba(scheme.primary, 0.25)}
            roundedClass="rounded-full"
            onClick={onNavigateToThemeStudio}
            testId="theme_studio_button"
            className="w-12 h-12 flex items-center justify-center"
          >
            <div className="flex items-center justify-center w-12 h-12" title="Theme & Glass Studio">
              <Palette size={20} style={{ color: scheme.onSurface }} />
            </div>
          </LiquidGlassSurface>

          <LiquidGlassSurface
            glassStyle={glassStyle}
            scheme={scheme}
            elevated
            roundedClass="rounded-full"
            onClick={() => setShowAppearanceSheet(true)}
            testId="appearance_settings_button"
            className="w-12 h-12 flex items-center justify-center"
          >
            <div className="flex items-center justify-center w-12 h-12" title="Appearance & DNS">
              <SlidersHorizontal size={20} style={{ color: scheme.onSurface }} />
            </div>
          </LiquidGlassSurface>
        </div>
      </header>

      {/* Hero Protection Card with Morphing Animated Shield Orb */}
      <LiquidGlassSurface
        glassStyle={glassStyle}
        scheme={scheme}
        roundedClass={isShieldActive ? 'rounded-[36px]' : 'rounded-[28px]'}
        tintColor={
          isShieldActive
            ? hexToRgba(scheme.primaryContainer, glassStyle.isAmoled ? 0.58 : 0.74)
            : undefined
        }
        contentColor={isShieldActive ? scheme.onPrimaryContainer : scheme.onSurface}
        accentGlowColor={isShieldActive ? scheme.primary : hexToRgba(scheme.secondary, 0.45)}
        elevated
      >
        <div className="flex flex-col items-center text-center px-6 py-7">
          <ExpressiveShieldOrb
            isProtected={isShieldActive}
            onClick={onToggleShield}
            scheme={scheme}
          />

          <h2 className="mt-4 font-display text-2xl font-bold tracking-tight">
            {isShieldActive ? 'Protection Active' : 'Protection Paused'}
          </h2>
          <p className="mt-1 text-sm max-w-md opacity-80">
            {isShieldActive
              ? `Blocking ads & trackers across ${enabledSourcesCount} active filter lists`
              : 'Tap the shield orb to route DNS queries through AdAway filters'}
          </p>

          <div className="mt-5 flex flex-wrap items-center justify-center gap-3">
            {isSyncing ? (
              <div className="flex items-center gap-3 py-1">
                <ExpressiveLoadingIndicator size={40} scheme={scheme} />
                <span className="text-sm font-semibold">Syncing AdAway &amp; GitHub lists...</span>
              </div>
            ) : (
              <>
                <button
                  type="button"
                  onClick={onToggleShield}
                  data-testid="toggle_vpn_button"
                  className="inline-flex items-center gap-2 h-12 px-6 rounded-full text-sm font-semibold whitespace-nowrap shrink-0 cursor-pointer transition-transform duration-150 active:scale-[0.97]"
                  style={{
                    backgroundColor: isShieldActive ? scheme.surface : scheme.primary,
                    color: isShieldActive ? scheme.onSurface : scheme.onPrimary,
                  }}
                >
                  <Power size={17} />
                  <span>{isShieldActive ? 'Pause' : 'Enable Shield'}</span>
                </button>

                <ExpressiveSplitButton
                  primaryLabel="Sync Lists"
                  primaryIcon={<RefreshCw size={16} />}
                  onPrimaryClick={onSyncLists}
                  glassStyle={glassStyle}
                  scheme={scheme}
                  options={[
                    {
                      label: `Reload Filter Engine (${activeRuleCount.toLocaleString()})`,
                      icon: <RefreshCw size={16} />,
                      onClick: onReloadEngine,
                    },
                    {
                      label: 'DNS & Theme Options',
                      icon: <SlidersHorizontal size={16} />,
                      onClick: () => setShowAppearanceSheet(true),
                    },
                  ]}
                />
              </>
            )}
          </div>
        </div>
      </LiquidGlassSurface>

      {/* Real-Time Metrics Bento Row */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <LiquidGlassSurface
          glassStyle={glassStyle}
          scheme={scheme}
          tintColor={hexToRgba(semantic.blockedContainer, 0.58)}
          contentColor={scheme.onSurface}
          accentGlowColor={semantic.blockedAccent}
          onClick={onNavigateToAnalysis}
          testId="shield_blocked_summary_card"
        >
          <div className="p-5">
            <div className="flex items-center justify-between">
              <Ban size={20} style={{ color: semantic.blockedAccent }} />
              <span
                className="font-mono-tabular text-xs font-medium"
                style={{ color: semantic.blockedAccent }}
              >
                {blockPct}% rate
              </span>
            </div>
            <div className="mt-3">
              <AnimatedCounterText
                count={totalBlocked}
                className="font-display text-[32px] leading-tight font-semibold"
              />
            </div>
            <p className="mt-0.5 text-xs" style={{ color: scheme.onSurfaceVariant }}>
              Ads &amp; trackers blocked
            </p>
          </div>
        </LiquidGlassSurface>

        <LiquidGlassSurface
          glassStyle={glassStyle}
          scheme={scheme}
          tintColor={hexToRgba(scheme.secondaryContainer, 0.62)}
          contentColor={scheme.onSecondaryContainer}
          accentGlowColor={scheme.secondary}
          onClick={onNavigateToFilters}
          testId="shield_rules_summary_card"
        >
          <div className="p-5">
            <div className="flex items-center justify-between">
              <ShieldAlert size={20} style={{ color: scheme.primary }} />
              <span
                className="font-mono-tabular text-xs font-medium"
                style={{ color: scheme.primary }}
              >
                {enabledSourcesCount} lists
              </span>
            </div>
            <div className="mt-3">
              <AnimatedCounterText
                count={activeRuleCount}
                className="font-display text-[32px] leading-tight font-semibold"
              />
            </div>
            <p className="mt-0.5 text-xs opacity-80">Active AdAway rules</p>
          </div>
        </LiquidGlassSurface>
      </div>

      {/* Open Analysis CTA Card */}
      <LiquidGlassSurface
        glassStyle={glassStyle}
        scheme={scheme}
        tintColor={scheme.surfaceContainerHigh}
        onClick={onNavigateToAnalysis}
        testId="open_analysis_cta_card"
      >
        <div className="flex items-center gap-4 px-5 py-4">
          <div
            className="w-11 h-11 rounded-2xl flex items-center justify-center shrink-0"
            style={{
              backgroundColor: scheme.primaryContainer,
              color: scheme.onPrimaryContainer,
            }}
          >
            <LineChart size={22} />
          </div>
          <div className="min-w-0 flex-1">
            <h3 className="text-base font-semibold">Real-Time Traffic Analysis</h3>
            <p className="text-xs truncate" style={{ color: scheme.onSurfaceVariant }}>
              View timeline charts, tracker categories &amp; live DNS queries
            </p>
          </div>
        </div>
      </LiquidGlassSurface>

      {/* Interactive Live Domain Inspector */}
      <LiquidGlassSurface glassStyle={glassStyle} scheme={scheme}>
        <div className="p-5">
          <div className="flex items-center gap-3">
            <Server size={20} style={{ color: scheme.primary }} />
            <div>
              <h3 className="text-base font-semibold">Live Domain Inspector</h3>
              <p className="text-xs" style={{ color: scheme.onSurfaceVariant }}>
                Test any host against the expanded AdAway filter engine
              </p>
            </div>
          </div>

          <form onSubmit={handleInspectSubmit} className="mt-4 flex items-center gap-2">
            <input
              type="text"
              value={domainInput}
              onChange={(e) => setDomainInput(e.target.value)}
              placeholder="e.g. googleads.g.doubleclick.net"
              data-testid="inspect_domain_input"
              className="flex-1 min-w-0 h-11 px-4 rounded-2xl text-sm font-mono-tabular border outline-none transition-colors"
              style={{
                backgroundColor: scheme.surfaceContainerLow,
                color: scheme.onSurface,
                borderColor: glassStyle.subtleDividerBorder,
              }}
            />
            <button
              type="submit"
              disabled={!domainInput.trim() || isInspectingDomain}
              data-testid="inspect_domain_button"
              aria-label="Inspect domain"
              className="h-11 px-4 rounded-2xl inline-flex items-center gap-2 text-sm font-semibold whitespace-nowrap shrink-0 cursor-pointer disabled:opacity-50 transition-transform active:scale-95"
              style={{
                backgroundColor: scheme.primaryContainer,
                color: scheme.onPrimaryContainer,
              }}
            >
              <Search size={17} />
              <span className="hidden sm:inline">Inspect</span>
            </button>
          </form>

          {/* Quick domain test buttons */}
          <div className="mt-3 flex flex-wrap items-center gap-2">
            {['ads.doubleclick.net', 'analytics.tiktok.com', 'wikipedia.org'].map((sample) => (
              <button
                key={sample}
                type="button"
                onClick={() => {
                  setDomainInput(sample);
                  onInspectDomain(sample);
                }}
                className="px-3 py-1.5 rounded-lg text-xs font-mono-tabular cursor-pointer transition-colors hover:brightness-110"
                style={{
                  backgroundColor: scheme.surfaceContainerHighest,
                  color: scheme.onSurfaceVariant,
                }}
              >
                {sample}
              </button>
            ))}
          </div>

          {domainCheckResult && (
            <div
              data-testid="domain_evaluation_result"
              className="mt-4 rounded-2xl p-4"
              style={{
                backgroundColor: domainCheckResult.isBlocked
                  ? semantic.blockedContainer
                  : semantic.protectedContainer,
              }}
            >
              <div className="flex items-center justify-between gap-3">
                <div className="flex items-center gap-2">
                  {domainCheckResult.isBlocked ? (
                    <ShieldCheck size={18} style={{ color: semantic.blockedAccent }} />
                  ) : (
                    <CheckCircle2 size={18} style={{ color: semantic.protectedAccent }} />
                  )}
                  <span
                    className="text-sm font-bold tracking-wide"
                    style={{
                      color: domainCheckResult.isBlocked
                        ? semantic.blockedAccent
                        : semantic.protectedAccent,
                    }}
                  >
                    {domainCheckResult.isBlocked ? 'BLOCKED' : 'ALLOWED'}
                  </span>
                </div>
                <span
                  className="text-xs font-medium"
                  style={{
                    color: domainCheckResult.isBlocked
                      ? semantic.blockedAccent
                      : semantic.protectedAccent,
                  }}
                >
                  {TRACKER_CATEGORIES[domainCheckResult.category].shortLabel}
                </span>
              </div>

              <p className="mt-1.5 text-sm font-mono-tabular break-all" style={{ color: scheme.onSurface }}>
                {domainCheckResult.domain}
              </p>
              <p className="mt-0.5 text-xs" style={{ color: scheme.onSurfaceVariant }}>
                Source: {domainCheckResult.sourceName}
                {domainCheckResult.matchedRule ? ` (matched ${domainCheckResult.matchedRule})` : ''}
                {domainCheckResult.dohLatencyMs !== undefined
                  ? ` · ${domainCheckResult.dohLatencyMs}ms`
                  : ''}
                {domainCheckResult.dohAnswers && domainCheckResult.dohAnswers.length > 0
                  ? ` · ${domainCheckResult.dohAnswers[0].ip}`
                  : ''}
              </p>

              <div className="mt-3">
                {domainCheckResult.isBlocked ? (
                  <button
                    type="button"
                    onClick={() => {
                      onAddRule(domainCheckResult.domain, 'ALLOW');
                      onInspectDomain(domainCheckResult.domain);
                    }}
                    className="h-9 px-4 rounded-full text-xs font-semibold border cursor-pointer transition-colors"
                    style={{
                      borderColor: scheme.outline,
                      color: scheme.onSurface,
                    }}
                  >
                    Allowlist Domain
                  </button>
                ) : (
                  <button
                    type="button"
                    onClick={() => {
                      onAddRule(domainCheckResult.domain, 'BLOCK');
                      onInspectDomain(domainCheckResult.domain);
                    }}
                    className="inline-flex items-center gap-1.5 h-9 px-4 rounded-full text-xs font-semibold cursor-pointer"
                    style={{
                      backgroundColor: scheme.primaryContainer,
                      color: scheme.onPrimaryContainer,
                    }}
                  >
                    <ShieldPlus size={14} />
                    <span>Block Domain</span>
                  </button>
                )}
              </div>
            </div>
          )}
        </div>
      </LiquidGlassSurface>

      {/* Appearance & DNS Modal Sheet */}
      {showAppearanceSheet && (
        <div
          role="dialog"
          aria-modal="true"
          aria-label="Appearance and DNS settings"
          className="fixed inset-0 z-50 flex items-end sm:items-center justify-center p-0 sm:p-4 bg-black/60 backdrop-blur-sm"
          onClick={() => setShowAppearanceSheet(false)}
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="w-full sm:max-w-lg max-h-[88vh] overflow-y-auto rounded-t-[28px] sm:rounded-[28px] p-6 space-y-4 border"
            style={{
              backgroundColor: glassStyle.isAmoled ? '#0A0B10' : scheme.surfaceContainerHigh,
              borderColor: glassStyle.subtleDividerBorder,
              color: scheme.onSurface,
            }}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <Palette size={20} style={{ color: scheme.primary }} />
                <h2 className="font-display text-xl font-semibold">Appearance &amp; DNS</h2>
              </div>
              <button
                type="button"
                onClick={() => setShowAppearanceSheet(false)}
                aria-label="Close appearance settings"
                className="p-2 rounded-full hover:bg-white/10 cursor-pointer"
              >
                <X size={18} />
              </button>
            </div>

            {/* Open Full Theme & Glass Studio */}
            <LiquidGlassSurface
              glassStyle={glassStyle}
              scheme={scheme}
              tintColor={hexToRgba(scheme.primaryContainer, 0.65)}
              contentColor={scheme.onPrimaryContainer}
              accentGlowColor={scheme.primary}
              onClick={() => {
                setShowAppearanceSheet(false);
                onNavigateToThemeStudio();
              }}
              testId="sheet_open_theme_studio"
            >
              <div className="flex items-center justify-between px-4 py-3.5">
                <div>
                  <p className="text-sm font-bold">Theme &amp; Glass Studio</p>
                  <p className="text-xs opacity-85">
                    {SURFACE_MODES.find((m) => m.id === settings.surfaceMode)?.label} · Open Studio
                  </p>
                </div>
                <Palette size={20} style={{ color: scheme.primary }} />
              </div>
            </LiquidGlassSurface>

            {/* Dynamic Color Switch */}
            <div
              className="flex items-center justify-between gap-3 px-4 py-3 rounded-2xl border"
              style={{
                backgroundColor: scheme.surfaceContainerLow,
                borderColor: glassStyle.subtleDividerBorder,
              }}
            >
              <div>
                <p className="text-sm font-semibold">Material You Palette</p>
                <p className="text-xs" style={{ color: scheme.onSurfaceVariant }}>
                  Use adaptive emerald &amp; teal Material You scheme
                </p>
              </div>
              <input
                type="checkbox"
                checked={settings.dynamicColor}
                onChange={(e) => onSetDynamicColor(e.target.checked)}
                data-testid="dynamic_color_switch"
                className="w-5 h-5 accent-current cursor-pointer"
                style={{ color: scheme.primary }}
              />
            </div>

            {/* Surface Mode Segmented Control */}
            <div>
              <p className="text-xs font-semibold mb-2" style={{ color: scheme.onSurfaceVariant }}>
                Surface Mode
              </p>
              <div
                className="grid grid-cols-4 gap-1 p-1 rounded-xl"
                style={{ backgroundColor: scheme.surfaceContainerLow }}
              >
                {SURFACE_MODES.map((mode) => {
                  const selected = settings.surfaceMode === mode.id;
                  return (
                    <button
                      key={mode.id}
                      type="button"
                      onClick={() => onSetSurfaceMode(mode.id)}
                      className="py-2 px-2 rounded-lg text-xs font-semibold whitespace-nowrap cursor-pointer transition-colors"
                      style={{
                        backgroundColor: selected ? scheme.primaryContainer : 'transparent',
                        color: selected ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                      }}
                    >
                      {mode.shortLabel}
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Upstream DNS Resolver */}
            <div>
              <p className="text-xs font-semibold mb-2" style={{ color: scheme.onSurfaceVariant }}>
                Upstream DNS Resolver
              </p>
              <div className="space-y-1.5">
                {UPSTREAM_DNS_PROVIDERS.map((provider) => {
                  const selected = settings.upstreamDns === provider.id;
                  return (
                    <button
                      key={provider.id}
                      type="button"
                      onClick={() => onSetUpstreamDns(provider.id)}
                      className="w-full flex items-center gap-3 px-3 py-2.5 rounded-xl text-left cursor-pointer transition-colors"
                      style={{
                        backgroundColor: selected
                          ? hexToRgba(scheme.primaryContainer, 0.45)
                          : 'transparent',
                      }}
                    >
                      <span
                        className="w-4 h-4 rounded-full border-2 flex items-center justify-center shrink-0"
                        style={{ borderColor: selected ? scheme.primary : scheme.outline }}
                      >
                        {selected && (
                          <span
                            className="w-2 h-2 rounded-full"
                            style={{ backgroundColor: scheme.primary }}
                          />
                        )}
                      </span>
                      <div className="flex-1 min-w-0">
                        <p className="text-sm font-medium">{provider.label}</p>
                        <p className="text-xs truncate" style={{ color: scheme.onSurfaceVariant }}>
                          {provider.subtitle}
                        </p>
                      </div>
                      <span
                        className="font-mono-tabular text-xs font-medium shrink-0"
                        style={{ color: scheme.primary }}
                      >
                        {provider.address}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Respond with 0.0.0.0 */}
            <div
              className="flex items-center justify-between gap-3 px-4 py-3 rounded-2xl border"
              style={{
                backgroundColor: scheme.surfaceContainerLow,
                borderColor: glassStyle.subtleDividerBorder,
              }}
            >
              <div>
                <p className="text-sm font-semibold">Respond with 0.0.0.0</p>
                <p className="text-xs" style={{ color: scheme.onSurfaceVariant }}>
                  Return unspecified IP instead of NXDOMAIN for blocked hosts
                </p>
              </div>
              <input
                type="checkbox"
                checked={settings.zeroIpResponse}
                onChange={(e) => onSetZeroIpResponse(e.target.checked)}
                className="w-5 h-5 accent-current cursor-pointer"
                style={{ color: scheme.primary }}
              />
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
