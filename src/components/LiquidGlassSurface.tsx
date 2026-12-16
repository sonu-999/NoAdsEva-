import type { CSSProperties, ReactNode } from 'react';
import { Filter, LineChart, ListChecks, Shield } from 'lucide-react';
import type { AppRoute } from '../domain/types';
import {
  hexToRgba,
  type ColorSchemeTokens,
  type LiquidGlassStyle,
} from '../theme/palettes';

interface LiquidGlassSurfaceProps {
  children: ReactNode;
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
  tintColor?: string;
  contentColor?: string;
  accentGlowColor?: string;
  elevated?: boolean;
  roundedClass?: string;
  borderWidth?: number;
  className?: string;
  style?: CSSProperties;
  onClick?: () => void;
  testId?: string;
}

/**
 * Spatial optical glass container with layered backdrop blur,
 * caustic top-left specular sheen, and directional specular gradient border.
 */
export function LiquidGlassSurface({
  children,
  glassStyle,
  scheme,
  tintColor,
  contentColor,
  accentGlowColor,
  elevated = false,
  roundedClass = 'rounded-[28px]',
  borderWidth = 1,
  className = '',
  style,
  onClick,
  testId,
}: LiquidGlassSurfaceProps) {
  const effectiveBlur = glassStyle.reducedMotion
    ? 0
    : Math.round(4 + glassStyle.blurIntensity * 22);
  const effectiveTint = glassStyle.tintIntensity;

  const baseFill = tintColor ?? (elevated ? glassStyle.glassFillElevated : glassStyle.glassFillBase);
  const fillAlpha = glassStyle.isAmoled
    ? 0.44 + effectiveTint * 0.36
    : glassStyle.resolvedIsDark
      ? 0.5 + effectiveTint * 0.34
      : 0.6 + effectiveTint * 0.3;

  const fillRgba = baseFill.startsWith('#') ? hexToRgba(baseFill, fillAlpha) : baseFill;
  const topSheen = glassStyle.resolvedIsDark
    ? `rgba(255, 255, 255, ${0.06 + effectiveTint * 0.05})`
    : `rgba(255, 255, 255, ${0.46 + effectiveTint * 0.24})`;

  const midBorder = accentGlowColor
    ? hexToRgba(accentGlowColor, 0.26)
    : glassStyle.specularMid;

  const backgroundImageLayers = [
    `linear-gradient(135deg, ${topSheen} 0%, transparent 62%)`,
    ...(accentGlowColor
      ? [
          `radial-gradient(circle at 20% 18%, ${hexToRgba(accentGlowColor, glassStyle.resolvedIsDark ? 0.26 : 0.14)} 0%, transparent 72%)`,
        ]
      : []),
  ].join(', ');

  const containerStyle: CSSProperties = {
    backgroundColor: fillRgba,
    backgroundImage: backgroundImageLayers,
    backdropFilter: effectiveBlur > 0 ? `blur(${effectiveBlur}px) saturate(135%)` : undefined,
    WebkitBackdropFilter:
      effectiveBlur > 0 ? `blur(${effectiveBlur}px) saturate(135%)` : undefined,
    color: contentColor ?? scheme.onSurface,
    border: `${borderWidth}px solid transparent`,
    boxShadow: elevated
      ? glassStyle.resolvedIsDark
        ? '0 14px 36px -12px rgba(0, 0, 0, 0.6)'
        : '0 12px 32px -12px rgba(15, 23, 42, 0.12)'
      : undefined,
    ...style,
  };

  const borderOverlayStyle: CSSProperties = {
    padding: `${borderWidth}px`,
    background: `linear-gradient(135deg, ${glassStyle.specularTopLeft} 0%, ${midBorder} 42%, ${glassStyle.specularBottomRight} 100%)`,
    WebkitMask: 'linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0)',
    WebkitMaskComposite: 'xor',
    maskComposite: 'exclude',
  };

  if (onClick) {
    return (
      <button
        type="button"
        onClick={onClick}
        data-testid={testId}
        style={containerStyle}
        className={`relative overflow-hidden text-left transition-transform duration-150 ease-[cubic-bezier(0.16,1,0.3,1)] active:scale-[0.98] focus-visible:outline-2 focus-visible:outline-offset-2 ${roundedClass} ${className}`}
      >
        <span
          aria-hidden="true"
          style={borderOverlayStyle}
          className={`pointer-events-none absolute inset-0 ${roundedClass}`}
        />
        <div className="relative z-10 w-full">{children}</div>
      </button>
    );
  }

  return (
    <div
      data-testid={testId}
      style={containerStyle}
      className={`relative overflow-hidden ${roundedClass} ${className}`}
    >
      <span
        aria-hidden="true"
        style={borderOverlayStyle}
        className={`pointer-events-none absolute inset-0 ${roundedClass}`}
      />
      <div className="relative z-10 w-full">{children}</div>
    </div>
  );
}

export function AmbientGlassBackdrop({
  glassStyle,
  scheme,
}: {
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
}) {
  const shouldDrawGlow = glassStyle.isAmoled ? glassStyle.amoledAmbientGlow : true;

  const primaryAlpha = glassStyle.isAmoled
    ? glassStyle.isShieldActive
      ? 0.16
      : 0.1
    : glassStyle.resolvedIsDark
      ? glassStyle.isShieldActive
        ? 0.19
        : 0.12
      : glassStyle.isShieldActive
        ? 0.14
        : 0.09;

  const secondaryAlpha = glassStyle.isAmoled
    ? 0.09
    : glassStyle.resolvedIsDark
      ? 0.12
      : 0.09;

  return (
    <div
      aria-hidden="true"
      className="pointer-events-none fixed inset-0 z-0 transition-colors duration-300"
      style={{ backgroundColor: scheme.background }}
    >
      {shouldDrawGlow && (
        <>
          <div
            className="absolute inset-0 transition-opacity duration-500"
            style={{
              background: `radial-gradient(circle 75vmax at 50% 14%, ${hexToRgba(glassStyle.ambientGlowPrimary, primaryAlpha)} 0%, transparent 70%)`,
            }}
          />
          <div
            className="absolute inset-0 transition-opacity duration-500"
            style={{
              background: `radial-gradient(circle 60vmax at 84% 88%, ${hexToRgba(glassStyle.ambientGlowSecondary, secondaryAlpha)} 0%, transparent 70%)`,
            }}
          />
        </>
      )}
    </div>
  );
}

export interface NavItemConfig {
  route: AppRoute;
  label: string;
}

const NAV_ITEMS: NavItemConfig[] = [
  { route: 'shield', label: 'Shield' },
  { route: 'analysis', label: 'Analysis' },
  { route: 'filters', label: 'Filters' },
  { route: 'rules', label: 'Rules' },
];

function NavIcon({ route, size = 20 }: { route: AppRoute; size?: number }) {
  switch (route) {
    case 'shield':
      return <Shield size={size} strokeWidth={2.1} />;
    case 'analysis':
      return <LineChart size={size} strokeWidth={2.1} />;
    case 'filters':
      return <Filter size={size} strokeWidth={2.1} />;
    case 'rules':
      return <ListChecks size={size} strokeWidth={2.1} />;
    default:
      return <Shield size={size} strokeWidth={2.1} />;
  }
}

/**
 * 120Hz Spring-Physics Pill Navigation Bar (mobile bottom bar + desktop side rail)
 */
export function LiquidGlassNavigation({
  currentRoute,
  onNavigate,
  glassStyle,
  scheme,
}: {
  currentRoute: AppRoute;
  onNavigate: (route: AppRoute) => void;
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
}) {
  const activeIndex = Math.max(
    0,
    NAV_ITEMS.findIndex((item) => item.route === currentRoute),
  );
  const pillFill = hexToRgba(scheme.primaryContainer, glassStyle.isAmoled ? 0.72 : 0.88);

  return (
    <>
      {/* Desktop / Tablet Side Navigation Rail */}
      <aside
        aria-label="Primary navigation"
        className="hidden md:flex fixed left-4 top-1/2 -translate-y-1/2 z-30"
      >
        <LiquidGlassSurface
          glassStyle={glassStyle}
          scheme={scheme}
          elevated
          accentGlowColor={hexToRgba(scheme.primary, 0.25)}
          roundedClass="rounded-[30px]"
          className="p-2"
        >
          <nav className="relative flex flex-col gap-2 w-[74px]">
            {/* Spring sliding vertical pill */}
            <div
              aria-hidden="true"
              className="absolute left-0 right-0 h-[60px] rounded-[20px] transition-transform duration-300 ease-[cubic-bezier(0.22,1.15,0.36,1)]"
              style={{
                backgroundColor: pillFill,
                transform: `translateY(${activeIndex * 68}px)`,
              }}
            />
            {NAV_ITEMS.map((item) => {
              const selected = item.route === currentRoute;
              return (
                <button
                  key={item.route}
                  type="button"
                  onClick={() => onNavigate(item.route)}
                  data-testid={`nav_rail_${item.route}`}
                  className="relative z-10 flex flex-col items-center justify-center h-[60px] w-full rounded-[20px] transition-colors duration-150 focus-visible:outline-2"
                  style={{
                    color: selected ? scheme.primary : scheme.onSurfaceVariant,
                  }}
                >
                  <NavIcon route={item.route} size={21} />
                  <span
                    className={`mt-1 text-[11px] leading-none whitespace-nowrap ${selected ? 'font-bold' : 'font-medium'}`}
                  >
                    {item.label}
                  </span>
                </button>
              );
            })}
          </nav>
        </LiquidGlassSurface>
      </aside>

      {/* Mobile Floating Pill Navigation Bar */}
      <nav
        aria-label="Primary mobile navigation"
        className="md:hidden fixed bottom-3 left-3 right-3 z-30 flex justify-center"
      >
        <LiquidGlassSurface
          glassStyle={glassStyle}
          scheme={scheme}
          elevated
          accentGlowColor={hexToRgba(scheme.primary, 0.25)}
          roundedClass="rounded-full"
          className="w-full max-w-[500px] p-1.5"
        >
          <div className="relative grid grid-cols-4 items-center">
            {/* Spring sliding horizontal pill */}
            <div
              aria-hidden="true"
              className="absolute top-0 bottom-0 left-0 w-1/4 rounded-full transition-transform duration-300 ease-[cubic-bezier(0.22,1.15,0.36,1)]"
              style={{
                backgroundColor: pillFill,
                transform: `translateX(${activeIndex * 100}%)`,
              }}
            />
            {NAV_ITEMS.map((item) => {
              const selected = item.route === currentRoute;
              return (
                <button
                  key={item.route}
                  type="button"
                  onClick={() => onNavigate(item.route)}
                  data-testid={`nav_tab_${item.route}`}
                  className="relative z-10 flex flex-col items-center justify-center min-h-[50px] rounded-full px-2 py-1.5 transition-colors duration-150 focus-visible:outline-2"
                  style={{
                    color: selected ? scheme.primary : scheme.onSurfaceVariant,
                  }}
                >
                  <NavIcon route={item.route} size={20} />
                  <span
                    className={`mt-0.5 text-[11px] leading-none whitespace-nowrap ${selected ? 'font-bold' : 'font-medium'}`}
                  >
                    {item.label}
                  </span>
                </button>
              );
            })}
          </div>
        </LiquidGlassSurface>
      </nav>
    </>
  );
}
