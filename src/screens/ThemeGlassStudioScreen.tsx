import {
  ArrowLeft,
  CheckCircle2,
  Contrast,
  Droplets,
  Gauge,
  Palette,
  Shield,
  Sparkles,
  Wind,
} from 'lucide-react';
import { LiquidGlassSurface } from '../components/LiquidGlassSurface';
import {
  COLOR_PALETTES,
  SURFACE_MODES,
  type AppColorPaletteId,
  type ShieldSettings,
  type SurfaceModeId,
} from '../domain/types';
import {
  getBasePaletteScheme,
  hexToRgba,
  type ColorSchemeTokens,
  type LiquidGlassStyle,
} from '../theme/palettes';

interface ThemeGlassStudioScreenProps {
  settings: ShieldSettings;
  isShieldActive: boolean;
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
  onSetSurfaceMode: (mode: SurfaceModeId) => void;
  onSetColorPalette: (palette: AppColorPaletteId) => void;
  onSetGlassBlurIntensity: (intensity: number) => void;
  onSetGlassTintIntensity: (intensity: number) => void;
  onSetAmoledAmbientGlow: (enabled: boolean) => void;
  onSetReducedMotion: (enabled: boolean) => void;
  onBack: () => void;
}

export function ThemeGlassStudioScreen({
  settings,
  isShieldActive,
  glassStyle,
  scheme,
  onSetSurfaceMode,
  onSetColorPalette,
  onSetGlassBlurIntensity,
  onSetGlassTintIntensity,
  onSetAmoledAmbientGlow,
  onSetReducedMotion,
  onBack,
}: ThemeGlassStudioScreenProps) {
  const currentSurfaceLabel =
    SURFACE_MODES.find((m) => m.id === settings.surfaceMode)?.label ?? 'AMOLED';
  const currentPaletteLabel =
    COLOR_PALETTES.find((p) => p.id === settings.colorPalette)?.label ?? 'App Accent';

  return (
    <div className="space-y-5 animate-screen-enter" data-testid="theme_glass_studio_screen">
      {/* Header */}
      <header className="flex items-center gap-3">
        <LiquidGlassSurface
          glassStyle={glassStyle}
          scheme={scheme}
          elevated
          roundedClass="rounded-full"
          onClick={onBack}
          testId="studio_back_button"
          className="w-12 h-12 flex items-center justify-center shrink-0"
        >
          <div className="w-12 h-12 flex items-center justify-center" title="Back to Shield">
            <ArrowLeft size={20} style={{ color: scheme.onSurface }} />
          </div>
        </LiquidGlassSurface>

        <div className="min-w-0">
          <h1
            className="font-display text-2xl font-bold tracking-tight truncate"
            style={{ color: scheme.onSurface }}
          >
            Theme &amp; Glass Studio
          </h1>
          <p className="text-xs truncate" style={{ color: scheme.onSurfaceVariant }}>
            Optical Liquid Glass, Pure AMOLED &amp; Open-Source Themes
          </p>
        </div>
      </header>

      {/* Live Glass Preview Banner */}
      <div
        className="relative h-40 rounded-[34px] overflow-hidden border"
        style={{
          backgroundColor: glassStyle.isAmoled ? '#000000' : scheme.surfaceContainerLowest,
          borderColor: glassStyle.subtleDividerBorder,
        }}
      >
        {/* Optical radial light sources behind glass */}
        <div
          aria-hidden="true"
          className="absolute inset-0"
          style={{
            background: [
              `radial-gradient(circle at 24% 35%, ${hexToRgba(scheme.primary, 0.54)} 0%, transparent 52%)`,
              `radial-gradient(circle at 78% 68%, ${hexToRgba(scheme.secondary, 0.46)} 0%, transparent 50%)`,
              `radial-gradient(circle at 55% 20%, ${hexToRgba(scheme.tertiary, 0.34)} 0%, transparent 42%)`,
            ].join(', '),
          }}
        />

        <div className="relative z-10 h-full p-3.5">
          <LiquidGlassSurface
            glassStyle={glassStyle}
            scheme={scheme}
            elevated
            accentGlowColor={scheme.primary}
            roundedClass="rounded-[24px]"
            className="h-full flex items-center"
          >
            <div className="px-5 py-4 flex flex-col justify-center h-full">
              <div className="flex items-center gap-2">
                <Shield size={18} style={{ color: scheme.primary }} />
                <span className="text-sm font-bold truncate">
                  {currentSurfaceLabel} · {currentPaletteLabel}
                </span>
              </div>
              <p className="mt-1 text-xs" style={{ color: scheme.onSurfaceVariant }}>
                {settings.reducedMotion
                  ? 'Performance Mode · Crisp translucent glass'
                  : `Optical blur ${Math.round(settings.glassBlurIntensity * 100)}% · Tint ${Math.round(settings.glassTintIntensity * 100)}%`}
              </p>
              <p className="mt-2.5 text-xs font-mono-tabular font-semibold" style={{ color: scheme.primary }}>
                {isShieldActive ? 'Shield Active' : 'Standby'}
                {settings.surfaceMode === 'PURE_BLACK_AMOLED' ? ' · #000000' : ''}
              </p>
            </div>
          </LiquidGlassSurface>
        </div>
      </div>

      {/* Surface Modes (2x2 Grid) */}
      <section className="space-y-2.5">
        <div className="flex items-center gap-2">
          <Contrast size={18} style={{ color: scheme.primary }} />
          <h2 className="text-base font-semibold">Surface Mode</h2>
        </div>

        <div className="grid grid-cols-2 gap-2.5">
          {SURFACE_MODES.map((mode) => {
            const selected = settings.surfaceMode === mode.id;
            return (
              <LiquidGlassSurface
                key={mode.id}
                glassStyle={glassStyle}
                scheme={scheme}
                tintColor={selected ? hexToRgba(scheme.primaryContainer, 0.72) : undefined}
                accentGlowColor={selected ? scheme.primary : undefined}
                borderWidth={selected ? 1.5 : 1}
                roundedClass="rounded-[22px]"
                onClick={() => onSetSurfaceMode(mode.id)}
                testId={`surface_mode_${mode.id.toLowerCase()}`}
              >
                <div className="p-3.5">
                  <div className="flex items-center justify-between">
                    <span
                      className="w-6 h-6 rounded-full border"
                      style={{
                        backgroundColor: mode.swatchColor,
                        borderColor: hexToRgba(scheme.outline, 0.55),
                      }}
                    />
                    {selected && <CheckCircle2 size={18} style={{ color: scheme.primary }} />}
                  </div>
                  <p className="mt-2.5 text-sm font-semibold">{mode.label}</p>
                  <p className="text-xs line-clamp-2" style={{ color: scheme.onSurfaceVariant }}>
                    {mode.subtitle}
                  </p>
                </div>
              </LiquidGlassSurface>
            );
          })}
        </div>
      </section>

      {/* Open-Source Color Palettes */}
      <section className="space-y-2.5">
        <div className="flex items-center gap-2">
          <Palette size={18} style={{ color: scheme.primary }} />
          <h2 className="text-base font-semibold">Open-Source Color Palettes</h2>
        </div>

        <div className="space-y-2">
          {COLOR_PALETTES.map((palette) => {
            const selected = settings.colorPalette === palette.id;
            const preview = getBasePaletteScheme(
              palette.id,
              glassStyle.resolvedIsDark,
              isShieldActive,
            );

            return (
              <button
                key={palette.id}
                type="button"
                onClick={() => onSetColorPalette(palette.id)}
                data-testid={`palette_option_${palette.id.toLowerCase()}`}
                className="w-full flex items-center gap-3.5 px-4 py-3 rounded-[20px] border text-left cursor-pointer transition-colors"
                style={{
                  backgroundColor: selected
                    ? hexToRgba(scheme.primaryContainer, 0.55)
                    : scheme.surfaceContainerLow,
                  borderColor: selected ? scheme.primary : glassStyle.subtleDividerBorder,
                  borderWidth: selected ? '1.5px' : '1px',
                }}
              >
                <div className="flex items-center -space-x-1.5 shrink-0">
                  {[preview.primary, preview.secondary, preview.tertiary].map((swatch, idx) => (
                    <span
                      key={idx}
                      className="w-5 h-5 rounded-full border"
                      style={{
                        backgroundColor: swatch,
                        borderColor: scheme.surface,
                      }}
                    />
                  ))}
                </div>

                <div className="min-w-0 flex-1">
                  <p className="text-sm font-semibold">{palette.label}</p>
                  <p className="text-xs truncate" style={{ color: scheme.onSurfaceVariant }}>
                    {palette.subtitle}
                  </p>
                </div>

                {selected && (
                  <CheckCircle2 size={19} style={{ color: scheme.primary }} className="shrink-0" />
                )}
              </button>
            );
          })}
        </div>
      </section>

      {/* Glass Blur & Tint Optics + AMOLED Glow + Reduced Motion */}
      <LiquidGlassSurface glassStyle={glassStyle} scheme={scheme}>
        <div className="p-5 space-y-4">
          <div className="flex items-center gap-2">
            <Wind size={18} style={{ color: scheme.primary }} />
            <h2 className="text-base font-semibold">Liquid Glass Optics &amp; Performance</h2>
          </div>

          {/* Blur Intensity */}
          <div>
            <div className="flex items-center justify-between text-sm mb-1.5">
              <span className="inline-flex items-center gap-1.5">
                <Wind size={15} style={{ color: scheme.onSurfaceVariant }} />
                Glass Blur Intensity
              </span>
              <span className="font-mono-tabular text-xs font-semibold" style={{ color: scheme.primary }}>
                {settings.reducedMotion
                  ? 'Off (Reduced Motion)'
                  : `${Math.round(settings.glassBlurIntensity * 100)}%`}
              </span>
            </div>
            <input
              type="range"
              min={0}
              max={1}
              step={0.02}
              disabled={settings.reducedMotion}
              value={settings.glassBlurIntensity}
              onChange={(e) => onSetGlassBlurIntensity(parseFloat(e.target.value))}
              data-testid="glass_blur_slider"
              className="w-full cursor-pointer disabled:opacity-40"
              style={{ accentColor: scheme.primary }}
            />
          </div>

          {/* Tint Opacity */}
          <div>
            <div className="flex items-center justify-between text-sm mb-1.5">
              <span className="inline-flex items-center gap-1.5">
                <Droplets size={15} style={{ color: scheme.onSurfaceVariant }} />
                Glass Tint Opacity
              </span>
              <span className="font-mono-tabular text-xs font-semibold" style={{ color: scheme.primary }}>
                {Math.round(settings.glassTintIntensity * 100)}%
              </span>
            </div>
            <input
              type="range"
              min={0}
              max={1}
              step={0.02}
              value={settings.glassTintIntensity}
              onChange={(e) => onSetGlassTintIntensity(parseFloat(e.target.value))}
              data-testid="glass_tint_slider"
              className="w-full cursor-pointer"
              style={{ accentColor: scheme.primary }}
            />
          </div>

          {/* AMOLED Ambient Glow */}
          <div className="flex items-center justify-between gap-3 pt-1">
            <div className="flex items-center gap-2.5">
              <Sparkles size={18} style={{ color: scheme.primary }} className="shrink-0" />
              <div>
                <p className="text-sm font-semibold">AMOLED Ambient Glow</p>
                <p className="text-xs" style={{ color: scheme.onSurfaceVariant }}>
                  Subtle radial refraction behind floating glass on #000000
                </p>
              </div>
            </div>
            <input
              type="checkbox"
              checked={settings.amoledAmbientGlow}
              onChange={(e) => onSetAmoledAmbientGlow(e.target.checked)}
              data-testid="amoled_ambient_glow_switch"
              className="w-5 h-5 cursor-pointer shrink-0"
              style={{ accentColor: scheme.primary }}
            />
          </div>

          {/* Reduced Motion */}
          <div className="flex items-center justify-between gap-3 pt-1">
            <div className="flex items-center gap-2.5">
              <Gauge size={18} style={{ color: scheme.secondary }} className="shrink-0" />
              <div>
                <p className="text-sm font-semibold">Reduced Motion &amp; Performance</p>
                <p className="text-xs" style={{ color: scheme.onSurfaceVariant }}>
                  Disables backdrop blur &amp; continuous orb motion
                </p>
              </div>
            </div>
            <input
              type="checkbox"
              checked={settings.reducedMotion}
              onChange={(e) => onSetReducedMotion(e.target.checked)}
              data-testid="reduced_motion_switch"
              className="w-5 h-5 cursor-pointer shrink-0"
              style={{ accentColor: scheme.primary }}
            />
          </div>
        </div>
      </LiquidGlassSurface>
    </div>
  );
}
