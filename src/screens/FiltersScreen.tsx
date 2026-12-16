import { useState } from 'react';
import { CloudDownload, Plus, RefreshCw, Trash2, X } from 'lucide-react';
import {
  AnimatedCounterText,
  ExpressiveLoadingIndicator,
} from '../components/ExpressiveComponents';
import { LiquidGlassSurface } from '../components/LiquidGlassSurface';
import type { FilterSourceEntity } from '../domain/types';
import {
  hexToRgba,
  type ColorSchemeTokens,
  type LiquidGlassStyle,
} from '../theme/palettes';

interface FiltersScreenProps {
  sources: FilterSourceEntity[];
  activeRuleCount: number;
  isSyncing: boolean;
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
  onToggleSource: (id: string, enabled: boolean) => void;
  onSyncAll: () => void;
  onSyncSingle: (id: string) => void;
  onAddCustomSource: (name: string, url: string) => void;
  onDeleteCustomSource: (id: string) => void;
}

export function FiltersScreen({
  sources,
  activeRuleCount,
  isSyncing,
  glassStyle,
  scheme,
  onToggleSource,
  onSyncAll,
  onSyncSingle,
  onAddCustomSource,
  onDeleteCustomSource,
}: FiltersScreenProps) {
  const [showAddDialog, setShowAddDialog] = useState(false);
  const [customName, setCustomName] = useState('');
  const [customUrl, setCustomUrl] = useState('https://raw.githubusercontent.com/');

  const enabledCount = sources.filter((s) => s.isEnabled).length;
  const isValidUrl = /^https:\/\/.{5,}/i.test(customUrl.trim());

  const handleAddSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!isValidUrl) return;
    onAddCustomSource(customName, customUrl);
    setCustomName('');
    setCustomUrl('https://raw.githubusercontent.com/');
    setShowAddDialog(false);
  };

  return (
    <div className="space-y-4 animate-screen-enter" data-testid="filters_screen_list">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1
            className="font-display text-[28px] leading-tight font-bold tracking-tight"
            style={{ color: scheme.onSurface }}
          >
            Filter Lists
          </h1>
          <p className="mt-0.5 text-sm" style={{ color: scheme.onSurfaceVariant }}>
            Expanded AdAway &amp; community GitHub tracker blocklists
          </p>
        </div>

        <button
          type="button"
          onClick={() => setShowAddDialog(true)}
          data-testid="add_filter_source_fab"
          className="inline-flex items-center gap-2 h-11 px-4 rounded-full text-sm font-semibold whitespace-nowrap shrink-0 cursor-pointer transition-transform active:scale-95"
          style={{
            backgroundColor: scheme.primaryContainer,
            color: scheme.onPrimaryContainer,
          }}
        >
          <Plus size={18} />
          <span>Add Hosts URL</span>
        </button>
      </header>

      {/* Summary + Sync All Banner */}
      <LiquidGlassSurface
        glassStyle={glassStyle}
        scheme={scheme}
        tintColor={hexToRgba(scheme.primaryContainer, 0.68)}
        contentColor={scheme.onPrimaryContainer}
        accentGlowColor={scheme.primary}
        elevated
      >
        <div className="p-5 flex flex-wrap items-center justify-between gap-4">
          <div>
            <p className="text-sm font-semibold">Active Filter Rules</p>
            <div className="mt-1">
              <AnimatedCounterText
                count={activeRuleCount}
                className="font-display text-[32px] leading-tight font-bold"
              />
            </div>
            <p className="mt-0.5 text-xs opacity-80">
              {enabledCount} of {sources.length} sources enabled
            </p>
          </div>

          {isSyncing ? (
            <ExpressiveLoadingIndicator size={46} scheme={scheme} />
          ) : (
            <button
              type="button"
              onClick={onSyncAll}
              data-testid="sync_all_filters_button"
              className="inline-flex items-center gap-2 h-12 px-5 rounded-full text-sm font-semibold whitespace-nowrap shrink-0 cursor-pointer transition-transform active:scale-95"
              style={{
                backgroundColor: scheme.primary,
                color: scheme.onPrimary,
              }}
            >
              <CloudDownload size={17} />
              <span>Update All</span>
            </button>
          )}
        </div>
      </LiquidGlassSurface>

      {/* Source Cards */}
      <div className="space-y-3">
        {sources.map((source) => {
          const syncedStr =
            source.lastSyncedAt > 0
              ? ` · ${new Date(source.lastSyncedAt).toLocaleString([], {
                  month: 'short',
                  day: 'numeric',
                  hour: '2-digit',
                  minute: '2-digit',
                })}`
              : '';

          return (
            <div
              key={source.id}
              data-testid={`filter_source_card_${source.id}`}
              className="rounded-[24px] p-5 border transition-colors"
              style={{
                backgroundColor: source.isEnabled
                  ? scheme.surfaceContainerLow
                  : scheme.surfaceContainerLowest,
                borderColor: glassStyle.subtleDividerBorder,
              }}
            >
              <div className="flex items-start justify-between gap-3">
                <div className="min-w-0 flex-1">
                  <h3 className="text-base font-semibold truncate">{source.name}</h3>
                  <p className="mt-0.5 text-xs" style={{ color: scheme.onSurfaceVariant }}>
                    {source.categoryTag} · {source.lastSyncStatus}
                  </p>
                </div>

                <label className="relative inline-flex items-center cursor-pointer shrink-0">
                  <input
                    type="checkbox"
                    checked={source.isEnabled}
                    onChange={(e) => onToggleSource(source.id, e.target.checked)}
                    data-testid={`filter_switch_${source.id}`}
                    className="sr-only peer"
                  />
                  <div
                    className="w-11 h-6 rounded-full transition-colors relative"
                    style={{
                      backgroundColor: source.isEnabled
                        ? scheme.primary
                        : scheme.surfaceContainerHighest,
                    }}
                  >
                    <span
                      className={`absolute top-0.5 left-0.5 w-5 h-5 rounded-full transition-transform ${
                        source.isEnabled ? 'translate-x-5' : 'translate-x-0'
                      }`}
                      style={{
                        backgroundColor: source.isEnabled ? scheme.onPrimary : scheme.outline,
                      }}
                    />
                  </div>
                </label>
              </div>

              <p className="mt-2.5 text-xs leading-relaxed" style={{ color: scheme.onSurfaceVariant }}>
                {source.description}
              </p>

              <p
                className="mt-2 text-[11px] font-mono-tabular truncate"
                style={{ color: scheme.primary }}
              >
                {source.url}
              </p>

              <div className="mt-3 flex items-center justify-between gap-2">
                <span
                  className="text-xs font-mono-tabular"
                  style={{ color: scheme.onSurfaceVariant }}
                >
                  {source.domainCount.toLocaleString()} domains{syncedStr}
                </span>

                <div className="flex items-center gap-1">
                  {!source.isBuiltIn && (
                    <button
                      type="button"
                      onClick={() => onDeleteCustomSource(source.id)}
                      aria-label={`Remove ${source.name}`}
                      className="p-2 rounded-full hover:bg-white/10 cursor-pointer"
                      style={{ color: scheme.onSurfaceVariant }}
                    >
                      <Trash2 size={17} />
                    </button>
                  )}
                  <button
                    type="button"
                    disabled={isSyncing}
                    onClick={() => onSyncSingle(source.id)}
                    aria-label={`Sync ${source.name}`}
                    className="p-2 rounded-full hover:bg-white/10 cursor-pointer disabled:opacity-40"
                    style={{ color: scheme.onSurface }}
                  >
                    <RefreshCw size={17} />
                  </button>
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* Add Hosts Source Modal */}
      {showAddDialog && (
        <div
          role="dialog"
          aria-modal="true"
          aria-label="Add Hosts Source"
          className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm"
          onClick={() => setShowAddDialog(false)}
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="w-full max-w-md rounded-[28px] p-6 border space-y-4"
            style={{
              backgroundColor: scheme.surfaceContainerHigh,
              borderColor: glassStyle.subtleDividerBorder,
              color: scheme.onSurface,
            }}
          >
            <div className="flex items-center justify-between">
              <h2 className="font-display text-xl font-semibold">Add Hosts Source</h2>
              <button
                type="button"
                onClick={() => setShowAddDialog(false)}
                className="p-1.5 rounded-full hover:bg-white/10 cursor-pointer"
              >
                <X size={18} />
              </button>
            </div>
            <p className="text-xs" style={{ color: scheme.onSurfaceVariant }}>
              Paste a raw GitHub or hosts-format blocklist URL (supports 0.0.0.0, 127.0.0.1, and
              ||domain^ syntax).
            </p>
            <form onSubmit={handleAddSubmit} className="space-y-3">
              <div>
                <label className="block text-xs font-medium mb-1">List Name</label>
                <input
                  type="text"
                  value={customName}
                  onChange={(e) => setCustomName(e.target.value)}
                  placeholder="e.g. OISD Small"
                  className="w-full h-11 px-3.5 rounded-2xl text-sm border outline-none"
                  style={{
                    backgroundColor: scheme.surfaceContainerLow,
                    borderColor: glassStyle.subtleDividerBorder,
                    color: scheme.onSurface,
                  }}
                />
              </div>
              <div>
                <label className="block text-xs font-medium mb-1">Raw Hosts URL</label>
                <input
                  type="url"
                  value={customUrl}
                  onChange={(e) => setCustomUrl(e.target.value)}
                  className="w-full h-11 px-3.5 rounded-2xl text-sm font-mono-tabular border outline-none"
                  style={{
                    backgroundColor: scheme.surfaceContainerLow,
                    borderColor: glassStyle.subtleDividerBorder,
                    color: scheme.onSurface,
                  }}
                />
              </div>
              <div className="pt-2 flex justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowAddDialog(false)}
                  className="px-4 py-2 rounded-full text-sm font-medium cursor-pointer hover:bg-white/10"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={!isValidUrl}
                  className="px-5 py-2 rounded-full text-sm font-semibold cursor-pointer disabled:opacity-40"
                  style={{
                    backgroundColor: scheme.primary,
                    color: scheme.onPrimary,
                  }}
                >
                  Add &amp; Sync
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
