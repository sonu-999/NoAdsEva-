import { useMemo, useState } from 'react';
import { Ban, CheckCircle2, Plus, Scale, Search, Trash2, X } from 'lucide-react';
import { LiquidGlassSurface } from '../components/LiquidGlassSurface';
import { normalizeDomain } from '../domain/filterEngine';
import type { UserRuleEntity } from '../domain/types';
import {
  hexToRgba,
  type ColorSchemeTokens,
  type LiquidGlassStyle,
  type ShieldSemanticColors,
} from '../theme/palettes';

type RulesTabFilter = 'ALL' | 'BLOCK' | 'ALLOW';

interface RulesScreenProps {
  rules: UserRuleEntity[];
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
  semantic: ShieldSemanticColors;
  onAddRule: (domain: string, ruleType: 'BLOCK' | 'ALLOW', note: string) => void;
  onDeleteRule: (domain: string) => void;
}

export function RulesScreen({
  rules,
  glassStyle,
  scheme,
  semantic,
  onAddRule,
  onDeleteRule,
}: RulesScreenProps) {
  const [selectedFilter, setSelectedFilter] = useState<RulesTabFilter>('ALL');
  const [searchQuery, setSearchQuery] = useState('');
  const [showAddDialog, setShowAddDialog] = useState(false);

  const [newDomain, setNewDomain] = useState('');
  const [newNote, setNewNote] = useState('');
  const [newType, setNewType] = useState<'BLOCK' | 'ALLOW'>('BLOCK');

  const filteredRules = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return rules.filter((rule) => {
      const matchesTab =
        selectedFilter === 'ALL' || rule.ruleType === selectedFilter;
      const matchesQuery =
        !q ||
        rule.domain.toLowerCase().includes(q) ||
        rule.note.toLowerCase().includes(q);
      return matchesTab && matchesQuery;
    });
  }, [rules, selectedFilter, searchQuery]);

  const isValidDomain = normalizeDomain(newDomain) !== null;

  const handleCreateRule = (e: React.FormEvent) => {
    e.preventDefault();
    if (!isValidDomain) return;
    onAddRule(newDomain, newType, newNote);
    setNewDomain('');
    setNewNote('');
    setNewType('BLOCK');
    setShowAddDialog(false);
  };

  return (
    <div className="space-y-4 animate-screen-enter">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1
            className="font-display text-[28px] leading-tight font-bold tracking-tight"
            style={{ color: scheme.onSurface }}
          >
            Custom Rules
          </h1>
          <p className="mt-0.5 text-sm" style={{ color: scheme.onSurfaceVariant }}>
            Override AdAway lists with personal allowlist and blocklist domains
          </p>
        </div>

        <button
          type="button"
          onClick={() => setShowAddDialog(true)}
          data-testid="add_custom_rule_fab"
          className="inline-flex items-center gap-2 h-11 px-4 rounded-full text-sm font-semibold whitespace-nowrap shrink-0 cursor-pointer transition-transform active:scale-95"
          style={{
            backgroundColor: scheme.primaryContainer,
            color: scheme.onPrimaryContainer,
          }}
        >
          <Plus size={18} />
          <span>Add Rule</span>
        </button>
      </header>

      {/* Filter Tabs */}
      <div
        className="grid grid-cols-3 gap-1 p-1 rounded-2xl border"
        style={{
          backgroundColor: scheme.surfaceContainerLow,
          borderColor: glassStyle.subtleDividerBorder,
        }}
      >
        {(
          [
            { id: 'ALL', label: 'All' },
            { id: 'BLOCK', label: 'Blocked' },
            { id: 'ALLOW', label: 'Allowed' },
          ] as const
        ).map((tab) => {
          const selected = selectedFilter === tab.id;
          return (
            <button
              key={tab.id}
              type="button"
              onClick={() => setSelectedFilter(tab.id)}
              className="py-2 px-3 rounded-xl text-sm font-semibold cursor-pointer transition-colors"
              style={{
                backgroundColor: selected ? scheme.primaryContainer : 'transparent',
                color: selected ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
              }}
            >
              {tab.label}
            </button>
          );
        })}
      </div>

      {/* Search Field */}
      <div className="relative">
        <Search
          size={17}
          className="absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
          style={{ color: scheme.onSurfaceVariant }}
        />
        <input
          type="text"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          placeholder="Search custom domains..."
          className="w-full h-11 pl-10 pr-4 rounded-2xl text-sm border outline-none"
          style={{
            backgroundColor: scheme.surfaceContainerLow,
            borderColor: glassStyle.subtleDividerBorder,
            color: scheme.onSurface,
          }}
        />
      </div>

      {/* Rule List or Empty State */}
      {filteredRules.length === 0 ? (
        <LiquidGlassSurface
          glassStyle={glassStyle}
          scheme={scheme}
          elevated
          accentGlowColor={hexToRgba(scheme.primary, 0.25)}
        >
          <div className="flex flex-col items-center text-center px-6 py-9">
            <Scale size={40} style={{ color: scheme.primary }} />
            <h2 className="mt-3 font-display text-lg font-semibold">No custom rules yet</h2>
            <p className="mt-1 text-xs max-w-sm" style={{ color: scheme.onSurfaceVariant }}>
              Add a domain to always block or always allow regardless of active AdAway lists.
            </p>
          </div>
        </LiquidGlassSurface>
      ) : (
        <div className="space-y-2.5">
          {filteredRules.map((rule) => {
            const isBlock = rule.ruleType === 'BLOCK';
            const accent = isBlock ? semantic.blockedAccent : semantic.protectedAccent;

            return (
              <div
                key={rule.domain}
                className="flex items-center gap-3 px-4 py-3.5 rounded-[22px] border"
                style={{
                  backgroundColor: scheme.surfaceContainerLow,
                  borderColor: glassStyle.subtleDividerBorder,
                }}
              >
                {isBlock ? (
                  <Ban size={20} style={{ color: accent }} className="shrink-0" />
                ) : (
                  <CheckCircle2 size={20} style={{ color: accent }} className="shrink-0" />
                )}

                <div className="min-w-0 flex-1">
                  <p className="text-sm font-mono-tabular truncate">{rule.domain}</p>
                  {rule.note && (
                    <p className="text-xs truncate" style={{ color: scheme.onSurfaceVariant }}>
                      {rule.note}
                    </p>
                  )}
                </div>

                <span className="text-xs font-semibold shrink-0" style={{ color: accent }}>
                  {isBlock ? 'Block' : 'Allow'}
                </span>

                <button
                  type="button"
                  onClick={() => onDeleteRule(rule.domain)}
                  aria-label={`Delete rule ${rule.domain}`}
                  className="p-2 rounded-full hover:bg-white/10 cursor-pointer shrink-0"
                  style={{ color: scheme.onSurfaceVariant }}
                >
                  <Trash2 size={17} />
                </button>
              </div>
            );
          })}
        </div>
      )}

      {/* Add Domain Rule Modal */}
      {showAddDialog && (
        <div
          role="dialog"
          aria-modal="true"
          aria-label="Add Domain Rule"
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
              <h2 className="font-display text-xl font-semibold">Add Domain Rule</h2>
              <button
                type="button"
                onClick={() => setShowAddDialog(false)}
                className="p-1.5 rounded-full hover:bg-white/10 cursor-pointer"
              >
                <X size={18} />
              </button>
            </div>

            <form onSubmit={handleCreateRule} className="space-y-3">
              <div
                className="grid grid-cols-2 gap-1 p-1 rounded-xl"
                style={{ backgroundColor: scheme.surfaceContainerLow }}
              >
                {(['BLOCK', 'ALLOW'] as const).map((type) => {
                  const selected = newType === type;
                  return (
                    <button
                      key={type}
                      type="button"
                      onClick={() => setNewType(type)}
                      className="py-2 rounded-lg text-sm font-semibold cursor-pointer transition-colors"
                      style={{
                        backgroundColor: selected ? scheme.primaryContainer : 'transparent',
                        color: selected ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                      }}
                    >
                      {type === 'BLOCK' ? 'Block' : 'Allow'}
                    </button>
                  );
                })}
              </div>

              <div>
                <label className="block text-xs font-medium mb-1">Domain</label>
                <input
                  type="text"
                  value={newDomain}
                  onChange={(e) => setNewDomain(e.target.value)}
                  placeholder="tracker.example.com"
                  data-testid="rule_domain_input"
                  className="w-full h-11 px-3.5 rounded-2xl text-sm font-mono-tabular border outline-none"
                  style={{
                    backgroundColor: scheme.surfaceContainerLow,
                    borderColor: glassStyle.subtleDividerBorder,
                    color: scheme.onSurface,
                  }}
                />
              </div>

              <div>
                <label className="block text-xs font-medium mb-1">Note (optional)</label>
                <input
                  type="text"
                  value={newNote}
                  onChange={(e) => setNewNote(e.target.value)}
                  placeholder="App telemetry or exception"
                  className="w-full h-11 px-3.5 rounded-2xl text-sm border outline-none"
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
                  disabled={!isValidDomain}
                  data-testid="save_rule_button"
                  className="px-5 py-2 rounded-full text-sm font-semibold cursor-pointer disabled:opacity-40"
                  style={{
                    backgroundColor: scheme.primary,
                    color: scheme.onPrimary,
                  }}
                >
                  Save Rule
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
