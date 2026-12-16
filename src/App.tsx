import { useEffect, useState } from 'react';
import { X } from 'lucide-react';
import {
  AmbientGlassBackdrop,
  LiquidGlassNavigation,
} from './components/LiquidGlassSurface';
import type { AppRoute } from './domain/types';
import { useShieldStore } from './hooks/useShieldStore';
import { AnalysisScreen } from './screens/AnalysisScreen';
import { FiltersScreen } from './screens/FiltersScreen';
import { RulesScreen } from './screens/RulesScreen';
import { ShieldScreen } from './screens/ShieldScreen';
import { ThemeGlassStudioScreen } from './screens/ThemeGlassStudioScreen';

export function App() {
  const [currentRoute, setCurrentRoute] = useState<AppRoute>('shield');
  const store = useShieldStore();

  useEffect(() => {
    if (!store.syncMessage) return;
    const timer = window.setTimeout(() => {
      store.dismissSyncMessage();
    }, 4500);
    return () => window.clearTimeout(timer);
  }, [store]);

  const showTopLevelNav = currentRoute !== 'theme_studio';

  return (
    <div
      className="relative min-h-screen w-full overflow-x-hidden"
      style={{ color: store.colorScheme.onSurface }}
    >
      <AmbientGlassBackdrop glassStyle={store.glassStyle} scheme={store.colorScheme} />

      {showTopLevelNav && (
        <LiquidGlassNavigation
          currentRoute={currentRoute}
          onNavigate={setCurrentRoute}
          glassStyle={store.glassStyle}
          scheme={store.colorScheme}
        />
      )}

      <main
        className={`relative z-10 mx-auto w-full max-w-[880px] px-4 sm:px-6 pt-5 ${
          showTopLevelNav ? 'pb-24 md:pb-10 md:pl-[104px]' : 'pb-10'
        }`}
      >
        {currentRoute === 'shield' && (
          <ShieldScreen
            isShieldActive={store.isShieldActive}
            totalBlocked={store.totalBlockedAllTime}
            totalAllowed={store.totalAllowedAllTime}
            activeRuleCount={store.activeRuleCount}
            enabledSourcesCount={store.filterSources.filter((s) => s.isEnabled).length}
            isSyncing={store.isSyncing}
            settings={store.settings}
            domainCheckResult={store.domainCheckResult}
            isInspectingDomain={store.isInspectingDomain}
            glassStyle={store.glassStyle}
            scheme={store.colorScheme}
            semantic={store.semanticColors}
            onToggleShield={store.toggleShield}
            onSyncLists={store.syncAllLists}
            onReloadEngine={store.reloadFilterEngine}
            onInspectDomain={store.inspectDomain}
            onAddRule={(domain, type) => store.addUserRule(domain, type)}
            onNavigateToAnalysis={() => setCurrentRoute('analysis')}
            onNavigateToFilters={() => setCurrentRoute('filters')}
            onNavigateToThemeStudio={() => setCurrentRoute('theme_studio')}
            onSetDynamicColor={store.setDynamicColor}
            onSetSurfaceMode={store.setSurfaceMode}
            onSetUpstreamDns={store.setUpstreamDns}
            onSetZeroIpResponse={store.setZeroIpResponse}
          />
        )}

        {currentRoute === 'analysis' && (
          <AnalysisScreen
            uiState={store.analysisState}
            isShieldActive={store.isShieldActive}
            glassStyle={store.glassStyle}
            scheme={store.colorScheme}
            semantic={store.semanticColors}
            onSelectTimeRange={store.selectTimeRange}
            onClearLogs={store.clearLogs}
            onToggleShield={store.toggleShield}
            onAllowDomain={(domain) =>
              store.addUserRule(domain, 'ALLOW', 'Allowed from Analysis')
            }
            onBlockDomain={(domain) =>
              store.addUserRule(domain, 'BLOCK', 'Blocked from Analysis')
            }
          />
        )}

        {currentRoute === 'filters' && (
          <FiltersScreen
            sources={store.filterSources}
            activeRuleCount={store.activeRuleCount}
            isSyncing={store.isSyncing}
            glassStyle={store.glassStyle}
            scheme={store.colorScheme}
            onToggleSource={store.toggleFilterSource}
            onSyncAll={store.syncAllLists}
            onSyncSingle={store.syncSingleList}
            onAddCustomSource={store.addCustomFilterSource}
            onDeleteCustomSource={store.deleteCustomFilterSource}
          />
        )}

        {currentRoute === 'rules' && (
          <RulesScreen
            rules={store.userRules}
            glassStyle={store.glassStyle}
            scheme={store.colorScheme}
            semantic={store.semanticColors}
            onAddRule={store.addUserRule}
            onDeleteRule={store.deleteUserRule}
          />
        )}

        {currentRoute === 'theme_studio' && (
          <ThemeGlassStudioScreen
            settings={store.settings}
            isShieldActive={store.isShieldActive}
            glassStyle={store.glassStyle}
            scheme={store.colorScheme}
            onSetSurfaceMode={store.setSurfaceMode}
            onSetColorPalette={store.setColorPalette}
            onSetGlassBlurIntensity={store.setGlassBlurIntensity}
            onSetGlassTintIntensity={store.setGlassTintIntensity}
            onSetAmoledAmbientGlow={store.setAmoledAmbientGlow}
            onSetReducedMotion={store.setReducedMotion}
            onBack={() => setCurrentRoute('shield')}
          />
        )}
      </main>

      {/* Sync Toast / Snackbar */}
      {store.syncMessage && (
        <div
          role="status"
          className="fixed bottom-20 md:bottom-6 right-4 left-4 md:left-auto md:max-w-md z-50 flex items-center justify-between gap-3 px-4 py-3 rounded-2xl shadow-xl border"
          style={{
            backgroundColor: store.colorScheme.surfaceContainerHighest,
            borderColor: store.glassStyle.subtleDividerBorder,
            color: store.colorScheme.onSurface,
          }}
        >
          <span className="text-sm font-medium">{store.syncMessage}</span>
          <button
            type="button"
            onClick={store.dismissSyncMessage}
            aria-label="Dismiss notification"
            className="p-1 rounded-full hover:bg-white/10 cursor-pointer shrink-0"
          >
            <X size={16} />
          </button>
        </div>
      )}
    </div>
  );
}

export default App;
