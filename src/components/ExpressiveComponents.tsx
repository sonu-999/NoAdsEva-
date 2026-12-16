import { useEffect, useRef, useState, type ReactNode } from 'react';
import { ChevronDown, Shield, ShieldCheck } from 'lucide-react';
import {
  hexToRgba,
  type ColorSchemeTokens,
  type LiquidGlassStyle,
} from '../theme/palettes';
import { LiquidGlassSurface } from './LiquidGlassSurface';

/**
 * Material 3 Expressive organic shape-morphing 6-lobe flower loading indicator.
 */
export function ExpressiveLoadingIndicator({
  size = 42,
  scheme,
}: {
  size?: number;
  scheme: ColorSchemeTokens;
}) {
  return (
    <div
      role="status"
      aria-label="Loading"
      className="relative inline-flex items-center justify-center rounded-full shrink-0"
      style={{
        width: size,
        height: size,
        backgroundColor: hexToRgba(scheme.primaryContainer, 0.58),
      }}
    >
      <svg
        width={size * 0.68}
        height={size * 0.68}
        viewBox="0 0 100 100"
        className="animate-morph-flower"
        aria-hidden="true"
      >
        <path
          fill={scheme.primary}
          d={(() => {
            const cx = 50;
            const cy = 50;
            const baseR = 31;
            const amp = 7.5;
            const lobes = 6;
            const steps = 64;
            const pts: string[] = [];
            for (let i = 0; i <= steps; i++) {
              const theta = (i / steps) * Math.PI * 2;
              const r = baseR + amp * Math.cos(lobes * theta);
              const x = (cx + r * Math.cos(theta)).toFixed(2);
              const y = (cy + r * Math.sin(theta)).toFixed(2);
              pts.push(`${i === 0 ? 'M' : 'L'}${x},${y}`);
            }
            return `${pts.join(' ')} Z`;
          })()}
        />
      </svg>
    </div>
  );
}

export interface SplitActionOption {
  label: string;
  icon: ReactNode;
  onClick: () => void;
}

/**
 * Material 3 Expressive Split Button combining a primary pill action and linked menu trigger.
 */
export function ExpressiveSplitButton({
  primaryLabel,
  primaryIcon,
  onPrimaryClick,
  options,
  glassStyle,
  scheme,
  disabled = false,
}: {
  primaryLabel: string;
  primaryIcon: ReactNode;
  onPrimaryClick: () => void;
  options: SplitActionOption[];
  glassStyle: LiquidGlassStyle;
  scheme: ColorSchemeTokens;
  disabled?: boolean;
}) {
  const [open, setOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!open) return;
    const handleOutside = (e: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(e.target as Node)) {
        setOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, [open]);

  return (
    <div ref={containerRef} className="relative inline-block">
      <LiquidGlassSurface
        glassStyle={glassStyle}
        scheme={scheme}
        tintColor={scheme.primaryContainer}
        contentColor={scheme.onPrimaryContainer}
        accentGlowColor={hexToRgba(scheme.primary, 0.25)}
        elevated
        roundedClass="rounded-full"
      >
        <div className="flex items-center h-12">
          <button
            type="button"
            disabled={disabled}
            onClick={onPrimaryClick}
            data-testid="sync_lists_split_primary"
            className="flex items-center gap-2 h-12 pl-4 pr-3 text-sm font-semibold whitespace-nowrap shrink-0 hover:brightness-105 active:scale-[0.98] transition-all cursor-pointer disabled:opacity-50"
          >
            {primaryIcon}
            <span>{primaryLabel}</span>
          </button>
          <div
            className="w-px h-6 shrink-0"
            style={{ backgroundColor: hexToRgba(scheme.onPrimaryContainer, 0.22) }}
          />
          <button
            type="button"
            disabled={disabled}
            aria-label="More sync and engine options"
            aria-expanded={open}
            onClick={() => setOpen((v) => !v)}
            data-testid="sync_lists_split_menu"
            className="flex items-center justify-center h-12 px-3 hover:brightness-105 active:scale-95 transition-all cursor-pointer disabled:opacity-50"
          >
            <ChevronDown
              size={18}
              className={`transition-transform duration-150 ${open ? 'rotate-180' : ''}`}
            />
          </button>
        </div>
      </LiquidGlassSurface>

      {open && (
        <div
          role="menu"
          className="absolute right-0 mt-2 min-w-[260px] rounded-2xl p-1.5 shadow-2xl z-40 border"
          style={{
            backgroundColor: scheme.surfaceContainerHigh,
            borderColor: glassStyle.subtleDividerBorder,
            color: scheme.onSurface,
          }}
        >
          {options.map((opt) => (
            <button
              key={opt.label}
              type="button"
              role="menuitem"
              onClick={() => {
                setOpen(false);
                opt.onClick();
              }}
              className="w-full flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-sm font-medium text-left hover:bg-white/10 transition-colors cursor-pointer"
            >
              <span style={{ color: scheme.primary }}>{opt.icon}</span>
              <span className="truncate">{opt.label}</span>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}

/**
 * Animated Expressive Shield Orb with breathing concentric wave & rotating scalloped halo.
 */
export function ExpressiveShieldOrb({
  isProtected,
  onClick,
  scheme,
}: {
  isProtected: boolean;
  onClick: () => void;
  scheme: ColorSchemeTokens;
}) {
  const scallopedPath = (() => {
    const cx = 82;
    const cy = 82;
    const baseR = 59;
    const amp = 4.2;
    const lobes = 10;
    const steps = 100;
    const pts: string[] = [];
    for (let i = 0; i <= steps; i++) {
      const theta = (i / steps) * Math.PI * 2;
      const r = baseR + amp * Math.cos(lobes * theta);
      const x = (cx + r * Math.cos(theta)).toFixed(2);
      const y = (cy + r * Math.sin(theta)).toFixed(2);
      pts.push(`${i === 0 ? 'M' : 'L'}${x},${y}`);
    }
    return `${pts.join(' ')} Z`;
  })();

  return (
    <button
      type="button"
      onClick={onClick}
      data-testid="shield_orb_toggle"
      aria-label={isProtected ? 'Pause DNS shield' : 'Start DNS shield'}
      className="relative flex items-center justify-center w-[164px] h-[164px] cursor-pointer active:scale-[0.93] transition-transform duration-150 ease-[cubic-bezier(0.16,1,0.3,1)] focus-visible:outline-2 focus-visible:outline-offset-4 rounded-full"
    >
      {isProtected ? (
        <>
          {/* Expanding breathing wave */}
          <span
            aria-hidden="true"
            className="animate-orb-pulse absolute inset-1 rounded-full"
            style={{
              border: `3px solid ${hexToRgba(scheme.primary, 0.4)}`,
            }}
          />
          {/* Rotating 10-lobe scalloped halo */}
          <svg
            width={164}
            height={164}
            viewBox="0 0 164 164"
            aria-hidden="true"
            className="animate-orb-rotate absolute inset-0"
          >
            <defs>
              <radialGradient id="shieldHaloGrad" cx="50%" cy="50%" r="50%">
                <stop offset="0%" stopColor={scheme.primary} stopOpacity="0.28" />
                <stop offset="100%" stopColor={scheme.primary} stopOpacity="0.06" />
              </radialGradient>
            </defs>
            <path d={scallopedPath} fill="url(#shieldHaloGrad)" />
          </svg>
        </>
      ) : (
        <span
          aria-hidden="true"
          className="absolute w-[118px] h-[118px] rounded-full"
          style={{ border: `2px solid ${hexToRgba(scheme.primary, 0.16)}` }}
        />
      )}

      <span
        className="relative z-10 flex items-center justify-center w-24 h-24 rounded-full transition-colors duration-300"
        style={{
          backgroundColor: isProtected ? scheme.primary : scheme.surfaceContainerHighest,
          color: isProtected ? scheme.onPrimary : scheme.onSurfaceVariant,
          boxShadow: isProtected
            ? `0 12px 28px -6px ${hexToRgba(scheme.primary, 0.45)}`
            : '0 4px 12px rgba(0,0,0,0.2)',
        }}
      >
        {isProtected ? (
          <ShieldCheck size={44} strokeWidth={2.1} />
        ) : (
          <Shield size={44} strokeWidth={2} />
        )}
      </span>
    </button>
  );
}

export function AnimatedCounterText({
  count,
  className = '',
  style,
}: {
  count: number;
  className?: string;
  style?: CSSProperties;
}) {
  return (
    <span className={`tabular-nums ${className}`} style={style}>
      {count.toLocaleString()}
    </span>
  );
}

import type { CSSProperties } from 'react';
