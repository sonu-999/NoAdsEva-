import type { AppColorPaletteId, SurfaceModeId } from '../domain/types';

export interface ColorSchemeTokens {
  primary: string;
  onPrimary: string;
  primaryContainer: string;
  onPrimaryContainer: string;
  secondary: string;
  onSecondary: string;
  secondaryContainer: string;
  onSecondaryContainer: string;
  tertiary: string;
  onTertiary: string;
  tertiaryContainer: string;
  onTertiaryContainer: string;
  error: string;
  onError: string;
  errorContainer: string;
  onErrorContainer: string;
  background: string;
  onBackground: string;
  surface: string;
  onSurface: string;
  surfaceVariant: string;
  onSurfaceVariant: string;
  outline: string;
  outlineVariant: string;
  surfaceContainerLowest: string;
  surfaceContainerLow: string;
  surfaceContainer: string;
  surfaceContainerHigh: string;
  surfaceContainerHighest: string;
}

export interface ShieldSemanticColors {
  protectedAccent: string;
  protectedContainer: string;
  blockedAccent: string;
  blockedContainer: string;
  trackerAccent: string;
  trackerContainer: string;
  socialAccent: string;
  malwareAccent: string;
  telemetryAccent: string;
  allowedAccent: string;
}

export interface LiquidGlassStyle {
  surfaceMode: SurfaceModeId;
  colorPalette: AppColorPaletteId;
  resolvedIsDark: boolean;
  isAmoled: boolean;
  blurIntensity: number;
  tintIntensity: number;
  amoledAmbientGlow: boolean;
  reducedMotion: boolean;
  isShieldActive: boolean;
  glassFillBase: string;
  glassFillElevated: string;
  specularTopLeft: string;
  specularMid: string;
  specularBottomRight: string;
  ambientGlowPrimary: string;
  ambientGlowSecondary: string;
  subtleDividerBorder: string;
}

function appAccentScheme(isDark: boolean, isShieldActive: boolean): ColorSchemeTokens {
  if (isDark) {
    if (isShieldActive) {
      return {
        primary: '#34E89E',
        onPrimary: '#002416',
        primaryContainer: '#073B28',
        onPrimaryContainer: '#A6FBD2',
        secondary: '#56D8E8',
        onSecondary: '#002328',
        secondaryContainer: '#0C3640',
        onSecondaryContainer: '#B3F2FA',
        tertiary: '#8FB8FF',
        onTertiary: '#062148',
        tertiaryContainer: '#15325B',
        onTertiaryContainer: '#D6E4FF',
        error: '#FF6B7A',
        onError: '#42000B',
        errorContainer: '#5C111E',
        onErrorContainer: '#FFDADF',
        background: '#0B1117',
        onBackground: '#EAF2F8',
        surface: '#0B1117',
        onSurface: '#EAF2F8',
        surfaceVariant: '#23303D',
        onSurfaceVariant: '#AAB8C5',
        outline: '#6B7B8A',
        outlineVariant: '#23303D',
        surfaceContainerLowest: '#070B10',
        surfaceContainerLow: '#101822',
        surfaceContainer: '#151F2B',
        surfaceContainerHigh: '#1D2836',
        surfaceContainerHighest: '#253243',
      };
    }
    return {
      primary: '#66C7FF',
      onPrimary: '#002337',
      primaryContainer: '#0D3550',
      onPrimaryContainer: '#C9EAFF',
      secondary: '#7BE3CF',
      onSecondary: '#002620',
      secondaryContainer: '#123934',
      onSecondaryContainer: '#B9F6EA',
      tertiary: '#AAB2FF',
      onTertiary: '#161D59',
      tertiaryContainer: '#262E6B',
      onTertiaryContainer: '#E0E2FF',
      error: '#FF7A88',
      onError: '#42000D',
      errorContainer: '#5A1420',
      onErrorContainer: '#FFDADF',
      background: '#0C1118',
      onBackground: '#E8EFF7',
      surface: '#0C1118',
      onSurface: '#E8EFF7',
      surfaceVariant: '#25303F',
      onSurfaceVariant: '#A7B5C6',
      outline: '#6B798B',
      outlineVariant: '#25303F',
      surfaceContainerLowest: '#070B11',
      surfaceContainerLow: '#111824',
      surfaceContainer: '#17202F',
      surfaceContainerHigh: '#1E293B',
      surfaceContainerHighest: '#27344A',
    };
  }
  if (isShieldActive) {
    return {
      primary: '#007B55',
      onPrimary: '#FFFFFF',
      primaryContainer: '#C2FBE0',
      onPrimaryContainer: '#002114',
      secondary: '#006D7E',
      onSecondary: '#FFFFFF',
      secondaryContainer: '#C2F0F8',
      onSecondaryContainer: '#002026',
      tertiary: '#2F5CA8',
      onTertiary: '#FFFFFF',
      tertiaryContainer: '#D9E6FF',
      onTertiaryContainer: '#061B42',
      error: '#C62839',
      onError: '#FFFFFF',
      errorContainer: '#FFDAD9',
      onErrorContainer: '#410006',
      background: '#F6FAFD',
      onBackground: '#121A22',
      surface: '#F6FAFD',
      onSurface: '#121A22',
      surfaceVariant: '#DEE7F0',
      onSurfaceVariant: '#455362',
      outline: '#728191',
      outlineVariant: '#C7D3DF',
      surfaceContainerLowest: '#FFFFFF',
      surfaceContainerLow: '#F0F6FB',
      surfaceContainer: '#E9F0F7',
      surfaceContainerHigh: '#E1EAF3',
      surfaceContainerHighest: '#D8E3EE',
    };
  }
  return {
    primary: '#0B69A3',
    onPrimary: '#FFFFFF',
    primaryContainer: '#CBE8FF',
    onPrimaryContainer: '#001E33',
    secondary: '#137368',
    onSecondary: '#FFFFFF',
    secondaryContainer: '#C6F4EC',
    onSecondaryContainer: '#00201C',
    tertiary: '#4D58B8',
    onTertiary: '#FFFFFF',
    tertiaryContainer: '#E0E3FF',
    onTertiaryContainer: '#0F164E',
    error: '#C62839',
    onError: '#FFFFFF',
    errorContainer: '#FFDAD9',
    onErrorContainer: '#410006',
    background: '#F6F9FC',
    onBackground: '#131A24',
    surface: '#F6F9FC',
    onSurface: '#131A24',
    surfaceVariant: '#E0E8F2',
    onSurfaceVariant: '#475464',
    outline: '#748192',
    outlineVariant: '#C8D3E0',
    surfaceContainerLowest: '#FFFFFF',
    surfaceContainerLow: '#F1F5FA',
    surfaceContainer: '#EAF0F6',
    surfaceContainerHigh: '#E2E9F2',
    surfaceContainerHighest: '#D9E2EE',
  };
}

const MATERIAL_YOU_DARK: ColorSchemeTokens = {
  primary: '#5ADBBC',
  onPrimary: '#00382D',
  primaryContainer: '#005142',
  onPrimaryContainer: '#79F8D8',
  secondary: '#B1CCC3',
  onSecondary: '#1D352E',
  secondaryContainer: '#334B45',
  onSecondaryContainer: '#CDE8DF',
  tertiary: '#A9CBE4',
  onTertiary: '#0F3447',
  tertiaryContainer: '#294A5F',
  onTertiaryContainer: '#C7E7FF',
  error: '#FFB4AB',
  onError: '#690005',
  errorContainer: '#93000A',
  onErrorContainer: '#FFDAD6',
  background: '#0E1513',
  onBackground: '#DDE4E0',
  surface: '#0E1513',
  onSurface: '#DDE4E0',
  surfaceVariant: '#3F4945',
  onSurfaceVariant: '#BFC9C3',
  outline: '#89938E',
  outlineVariant: '#3F4945',
  surfaceContainerLowest: '#090F0E',
  surfaceContainerLow: '#171D1B',
  surfaceContainer: '#1B211F',
  surfaceContainerHigh: '#252B29',
  surfaceContainerHighest: '#303634',
};

const MATERIAL_YOU_LIGHT: ColorSchemeTokens = {
  primary: '#006B58',
  onPrimary: '#FFFFFF',
  primaryContainer: '#79F8D8',
  onPrimaryContainer: '#002019',
  secondary: '#4A635C',
  onSecondary: '#FFFFFF',
  secondaryContainer: '#CDE8DF',
  onSecondaryContainer: '#07201A',
  tertiary: '#426278',
  onTertiary: '#FFFFFF',
  tertiaryContainer: '#C7E7FF',
  onTertiaryContainer: '#001E2E',
  error: '#BA1A1A',
  onError: '#FFFFFF',
  errorContainer: '#FFDAD6',
  onErrorContainer: '#410002',
  background: '#F5FBF7',
  onBackground: '#171D1B',
  surface: '#F5FBF7',
  onSurface: '#171D1B',
  surfaceVariant: '#DBE5DF',
  onSurfaceVariant: '#3F4945',
  outline: '#6F7975',
  outlineVariant: '#BFC9C3',
  surfaceContainerLowest: '#FFFFFF',
  surfaceContainerLow: '#EFF5F1',
  surfaceContainer: '#E9EFEB',
  surfaceContainerHigh: '#E3EAE5',
  surfaceContainerHighest: '#DDE4E0',
};

const CATPPUCCIN_DARK: ColorSchemeTokens = {
  primary: '#CBA6F7',
  onPrimary: '#231338',
  primaryContainer: '#3B285A',
  onPrimaryContainer: '#EEDDFF',
  secondary: '#94E2D5',
  onSecondary: '#0B2924',
  secondaryContainer: '#1C3E3A',
  onSecondaryContainer: '#C8F7EE',
  tertiary: '#89B4FA',
  onTertiary: '#0E2142',
  tertiaryContainer: '#20365F',
  onTertiaryContainer: '#D6E5FF',
  error: '#F38BA8',
  onError: '#3E0E1D',
  errorContainer: '#5A1D30',
  onErrorContainer: '#FFD9E3',
  background: '#181825',
  onBackground: '#CDD6F4',
  surface: '#181825',
  onSurface: '#CDD6F4',
  surfaceVariant: '#313244',
  onSurfaceVariant: '#A6ADC8',
  outline: '#6C7086',
  outlineVariant: '#313244',
  surfaceContainerLowest: '#11111B',
  surfaceContainerLow: '#1E1E2E',
  surfaceContainer: '#242436',
  surfaceContainerHigh: '#2B2C40',
  surfaceContainerHighest: '#35364C',
};

const CATPPUCCIN_LIGHT: ColorSchemeTokens = {
  primary: '#8839EF',
  onPrimary: '#FFFFFF',
  primaryContainer: '#ECDCFF',
  onPrimaryContainer: '#2C0060',
  secondary: '#179299',
  onSecondary: '#FFFFFF',
  secondaryContainer: '#C5F4F7',
  onSecondaryContainer: '#002022',
  tertiary: '#1E66F5',
  onTertiary: '#FFFFFF',
  tertiaryContainer: '#D8E4FF',
  onTertiaryContainer: '#001A4D',
  error: '#D20F39',
  onError: '#FFFFFF',
  errorContainer: '#FFD9DF',
  onErrorContainer: '#41000F',
  background: '#EFF1F5',
  onBackground: '#4C4F69',
  surface: '#EFF1F5',
  onSurface: '#4C4F69',
  surfaceVariant: '#DCE0E8',
  onSurfaceVariant: '#5C5F77',
  outline: '#8C8FA1',
  outlineVariant: '#CCD0DA',
  surfaceContainerLowest: '#FFFFFF',
  surfaceContainerLow: '#F6F7FA',
  surfaceContainer: '#E6E9EF',
  surfaceContainerHigh: '#DCE0E8',
  surfaceContainerHighest: '#D2D6E0',
};

const TOKYO_NIGHT_DARK: ColorSchemeTokens = {
  primary: '#7AA2F7',
  onPrimary: '#091B42',
  primaryContainer: '#1B2E5C',
  onPrimaryContainer: '#D4E2FF',
  secondary: '#7DCFFF',
  onSecondary: '#002438',
  secondaryContainer: '#133852',
  onSecondaryContainer: '#C8ECFF',
  tertiary: '#BB9AF7',
  onTertiary: '#24114A',
  tertiaryContainer: '#392368',
  onTertiaryContainer: '#EBDDFF',
  error: '#F7768E',
  onError: '#410816',
  errorContainer: '#5D1628',
  onErrorContainer: '#FFD8E0',
  background: '#16161E',
  onBackground: '#C0CAF5',
  surface: '#16161E',
  onSurface: '#C0CAF5',
  surfaceVariant: '#292E42',
  onSurfaceVariant: '#9AA5CE',
  outline: '#565F89',
  outlineVariant: '#292E42',
  surfaceContainerLowest: '#101017',
  surfaceContainerLow: '#1A1B26',
  surfaceContainer: '#1F2335',
  surfaceContainerHigh: '#262B40',
  surfaceContainerHighest: '#2F354D',
};

const TOKYO_NIGHT_LIGHT: ColorSchemeTokens = {
  primary: '#2E7DE9',
  onPrimary: '#FFFFFF',
  primaryContainer: '#D6E4FF',
  onPrimaryContainer: '#001B47',
  secondary: '#007197',
  onSecondary: '#FFFFFF',
  secondaryContainer: '#C4ECFF',
  onSecondaryContainer: '#001F2B',
  tertiary: '#7847BD',
  onTertiary: '#FFFFFF',
  tertiaryContainer: '#ECDCFF',
  onTertiaryContainer: '#250059',
  error: '#F52A65',
  onError: '#FFFFFF',
  errorContainer: '#FFD9E1',
  onErrorContainer: '#400014',
  background: '#E9EBF2',
  onBackground: '#283047',
  surface: '#E9EBF2',
  onSurface: '#283047',
  surfaceVariant: '#D7DBE8',
  onSurfaceVariant: '#4C5570',
  outline: '#7D859F',
  outlineVariant: '#C5CAD9',
  surfaceContainerLowest: '#FFFFFF',
  surfaceContainerLow: '#F2F4F9',
  surfaceContainer: '#E2E5EE',
  surfaceContainerHigh: '#D8DCE7',
  surfaceContainerHighest: '#CDD2DF',
};

const NORD_DARK: ColorSchemeTokens = {
  primary: '#88C0D0',
  onPrimary: '#08232B',
  primaryContainer: '#1E3E4A',
  onPrimaryContainer: '#C9EEF8',
  secondary: '#81A1C1',
  onSecondary: '#0D2033',
  secondaryContainer: '#243952',
  onSecondaryContainer: '#D2E5F8',
  tertiary: '#A3BE8C',
  onTertiary: '#14240B',
  tertiaryContainer: '#293F1E',
  onTertiaryContainer: '#DDF0CC',
  error: '#BF616A',
  onError: '#330A0F',
  errorContainer: '#521A20',
  onErrorContainer: '#FFDAD9',
  background: '#242933',
  onBackground: '#ECEFF4',
  surface: '#242933',
  onSurface: '#ECEFF4',
  surfaceVariant: '#3B4252',
  onSurfaceVariant: '#D8DEE9',
  outline: '#6D778B',
  outlineVariant: '#3B4252',
  surfaceContainerLowest: '#1B1F27',
  surfaceContainerLow: '#292F3B',
  surfaceContainer: '#2E3440',
  surfaceContainerHigh: '#363E4C',
  surfaceContainerHighest: '#404859',
};

const NORD_LIGHT: ColorSchemeTokens = {
  primary: '#4C7A96',
  onPrimary: '#FFFFFF',
  primaryContainer: '#CEEAF8',
  onPrimaryContainer: '#08202D',
  secondary: '#5E81AC',
  onSecondary: '#FFFFFF',
  secondaryContainer: '#D5E4F7',
  onSecondaryContainer: '#0F2036',
  tertiary: '#5E8C56',
  onTertiary: '#FFFFFF',
  tertiaryContainer: '#D7EED2',
  onTertiaryContainer: '#0F260C',
  error: '#BF616A',
  onError: '#FFFFFF',
  errorContainer: '#FFDADE',
  onErrorContainer: '#3F0911',
  background: '#ECEFF4',
  onBackground: '#2E3440',
  surface: '#ECEFF4',
  onSurface: '#2E3440',
  surfaceVariant: '#D8DEE9',
  onSurfaceVariant: '#434C5E',
  outline: '#7B859A',
  outlineVariant: '#C5CCD9',
  surfaceContainerLowest: '#FFFFFF',
  surfaceContainerLow: '#F5F7FA',
  surfaceContainer: '#E5E9F0',
  surfaceContainerHigh: '#DCE1EA',
  surfaceContainerHighest: '#D3D9E4',
};

const DRACULA_DARK: ColorSchemeTokens = {
  primary: '#BD93F9',
  onPrimary: '#210E40',
  primaryContainer: '#3B2266',
  onPrimaryContainer: '#EBDDFF',
  secondary: '#8BE9FD',
  onSecondary: '#00242D',
  secondaryContainer: '#143C48',
  onSecondaryContainer: '#C8F6FF',
  tertiary: '#FF79C6',
  onTertiary: '#3D0628',
  tertiaryContainer: '#5A1640',
  onTertiaryContainer: '#FFD8EC',
  error: '#FF5555',
  onError: '#420004',
  errorContainer: '#631116',
  onErrorContainer: '#FFDAD8',
  background: '#1E2029',
  onBackground: '#F8F8F2',
  surface: '#1E2029',
  onSurface: '#F8F8F2',
  surfaceVariant: '#343746',
  onSurfaceVariant: '#BFBFCA',
  outline: '#6272A4',
  outlineVariant: '#343746',
  surfaceContainerLowest: '#16171E',
  surfaceContainerLow: '#242632',
  surfaceContainer: '#282A36',
  surfaceContainerHigh: '#313443',
  surfaceContainerHighest: '#3B3E4F',
};

const DRACULA_LIGHT: ColorSchemeTokens = {
  primary: '#7C3AED',
  onPrimary: '#FFFFFF',
  primaryContainer: '#EBDDFF',
  onPrimaryContainer: '#280066',
  secondary: '#0891B2',
  onSecondary: '#FFFFFF',
  secondaryContainer: '#C6F3FF',
  onSecondaryContainer: '#002029',
  tertiary: '#DB2777',
  onTertiary: '#FFFFFF',
  tertiaryContainer: '#FFD8E8',
  onTertiaryContainer: '#3F001D',
  error: '#DC2626',
  onError: '#FFFFFF',
  errorContainer: '#FFDAD8',
  onErrorContainer: '#410002',
  background: '#F8F7FC',
  onBackground: '#1F1E2B',
  surface: '#F8F7FC',
  onSurface: '#1F1E2B',
  surfaceVariant: '#E7E4F2',
  onSurfaceVariant: '#4D4A61',
  outline: '#7D7894',
  outlineVariant: '#D0CBE0',
  surfaceContainerLowest: '#FFFFFF',
  surfaceContainerLow: '#F3F1FA',
  surfaceContainer: '#ECE9F5',
  surfaceContainerHigh: '#E4E0F0',
  surfaceContainerHighest: '#DBD6EA',
};

const GRUVBOX_DARK: ColorSchemeTokens = {
  primary: '#FABD2F',
  onPrimary: '#291D00',
  primaryContainer: '#4B3706',
  onPrimaryContainer: '#FFE7AD',
  secondary: '#8EC07C',
  onSecondary: '#0E230B',
  secondaryContainer: '#243B1E',
  onSecondaryContainer: '#D3F1C7',
  tertiary: '#FE8019',
  onTertiary: '#331500',
  tertiaryContainer: '#562906',
  onTertiaryContainer: '#FFDCC2',
  error: '#FB4934',
  onError: '#3E0500',
  errorContainer: '#5F140C',
  onErrorContainer: '#FFDAD4',
  background: '#1D2021',
  onBackground: '#EBDBB2',
  surface: '#1D2021',
  onSurface: '#EBDBB2',
  surfaceVariant: '#3C3836',
  onSurfaceVariant: '#BDAE93',
  outline: '#7C6F64',
  outlineVariant: '#3C3836',
  surfaceContainerLowest: '#141617',
  surfaceContainerLow: '#242424',
  surfaceContainer: '#282828',
  surfaceContainerHigh: '#32302F',
  surfaceContainerHighest: '#3C3836',
};

const GRUVBOX_LIGHT: ColorSchemeTokens = {
  primary: '#B57614',
  onPrimary: '#FFFFFF',
  primaryContainer: '#FFE5B8',
  onPrimaryContainer: '#2C1900',
  secondary: '#427B58',
  onSecondary: '#FFFFFF',
  secondaryContainer: '#CBEFD8',
  onSecondaryContainer: '#082213',
  tertiary: '#AF3A03',
  onTertiary: '#FFFFFF',
  tertiaryContainer: '#FFDBC9',
  onTertiaryContainer: '#340C00',
  error: '#9D0006',
  onError: '#FFFFFF',
  errorContainer: '#FFDAD6',
  onErrorContainer: '#3F0001',
  background: '#FBF1C7',
  onBackground: '#3C3836',
  surface: '#FBF1C7',
  onSurface: '#3C3836',
  surfaceVariant: '#EBDBB2',
  onSurfaceVariant: '#504945',
  outline: '#7C6F64',
  outlineVariant: '#D5C4A1',
  surfaceContainerLowest: '#FFFBE8',
  surfaceContainerLow: '#F9EFC2',
  surfaceContainer: '#F2E5BC',
  surfaceContainerHigh: '#EBDBB2',
  surfaceContainerHighest: '#E2D0A4',
};

export function getBasePaletteScheme(
  palette: AppColorPaletteId,
  isDark: boolean,
  isShieldActive: boolean,
): ColorSchemeTokens {
  switch (palette) {
    case 'DYNAMIC_ACCENT':
      return appAccentScheme(isDark, isShieldActive);
    case 'MATERIAL_YOU':
      return isDark ? MATERIAL_YOU_DARK : MATERIAL_YOU_LIGHT;
    case 'CATPPUCCIN':
      return isDark ? CATPPUCCIN_DARK : CATPPUCCIN_LIGHT;
    case 'TOKYO_NIGHT':
      return isDark ? TOKYO_NIGHT_DARK : TOKYO_NIGHT_LIGHT;
    case 'NORD':
      return isDark ? NORD_DARK : NORD_LIGHT;
    case 'DRACULA':
      return isDark ? DRACULA_DARK : DRACULA_LIGHT;
    case 'GRUVBOX':
      return isDark ? GRUVBOX_DARK : GRUVBOX_LIGHT;
  }
}

export function resolveColorScheme(
  palette: AppColorPaletteId,
  surfaceMode: SurfaceModeId,
  resolvedIsDark: boolean,
  isShieldActive: boolean,
): ColorSchemeTokens {
  const base = getBasePaletteScheme(palette, resolvedIsDark, isShieldActive);

  switch (surfaceMode) {
    case 'PURE_BLACK_AMOLED':
      return {
        ...base,
        background: '#000000',
        onBackground: '#F4F6FB',
        surface: '#000000',
        onSurface: '#F4F6FB',
        surfaceVariant: '#14161D',
        onSurfaceVariant: '#A8B1C2',
        outline: '#5E6678',
        outlineVariant: '#232632',
        surfaceContainerLowest: '#000000',
        surfaceContainerLow: '#06070A',
        surfaceContainer: '#0B0C11',
        surfaceContainerHigh: '#12141B',
        surfaceContainerHighest: '#1B1D26',
      };
    case 'FROST_WHITE':
      if (!resolvedIsDark) {
        return {
          ...base,
          background: '#F6FAFE',
          surface: '#F6FAFE',
          surfaceContainerLowest: '#FFFFFF',
          surfaceContainerLow: '#F1F6FB',
          surfaceContainer: '#E9F0F8',
          surfaceContainerHigh: '#E0E9F4',
          surfaceContainerHighest: '#D6E2F0',
        };
      }
      return base;
    case 'DEEP_SLATE_DARK':
      return {
        ...base,
        background: '#0B1018',
        onBackground: '#EAF0F8',
        surface: '#0B1018',
        onSurface: '#EAF0F8',
        surfaceVariant: '#1E2838',
        onSurfaceVariant: '#AAB6C9',
        outlineVariant: '#253144',
        surfaceContainerLowest: '#070B11',
        surfaceContainerLow: '#111824',
        surfaceContainer: '#172030',
        surfaceContainerHigh: '#1F2B3E',
        surfaceContainerHighest: '#28364D',
      };
    case 'SYSTEM_ADAPTIVE':
      return base;
  }
}

const LIGHT_SEMANTIC: ShieldSemanticColors = {
  protectedAccent: '#00875A',
  protectedContainer: '#D3F9E6',
  blockedAccent: '#D93848',
  blockedContainer: '#FFE1E4',
  trackerAccent: '#D97706',
  trackerContainer: '#FEF3C7',
  socialAccent: '#7C3AED',
  malwareAccent: '#DC2626',
  telemetryAccent: '#0284C7',
  allowedAccent: '#0D9488',
};

const DARK_SEMANTIC: ShieldSemanticColors = {
  protectedAccent: '#4ADE80',
  protectedContainer: '#0F3D2A',
  blockedAccent: '#FF6B7A',
  blockedContainer: '#4C141C',
  trackerAccent: '#FBBF24',
  trackerContainer: '#452A08',
  socialAccent: '#A78BFA',
  malwareAccent: '#F87171',
  telemetryAccent: '#38BDF8',
  allowedAccent: '#2DD4BF',
};

export function resolveSemanticColors(
  palette: AppColorPaletteId,
  isDark: boolean,
): ShieldSemanticColors {
  const base = isDark ? DARK_SEMANTIC : LIGHT_SEMANTIC;
  switch (palette) {
    case 'CATPPUCCIN':
      return isDark
        ? {
            ...base,
            protectedAccent: '#A6E3A1',
            protectedContainer: '#163324',
            blockedAccent: '#F38BA8',
            blockedContainer: '#421828',
            trackerAccent: '#FAB387',
            trackerContainer: '#3E2614',
            socialAccent: '#CBA6F7',
            malwareAccent: '#EBA0AC',
            telemetryAccent: '#89DCEB',
            allowedAccent: '#94E2D5',
          }
        : {
            ...base,
            protectedAccent: '#40A02B',
            blockedAccent: '#D20F39',
            trackerAccent: '#DF8E1D',
            socialAccent: '#8839EF',
            telemetryAccent: '#04A5E5',
            allowedAccent: '#179299',
          };
    case 'TOKYO_NIGHT':
      return isDark
        ? {
            ...base,
            protectedAccent: '#9ECE6A',
            protectedContainer: '#18301D',
            blockedAccent: '#F7768E',
            blockedContainer: '#431624',
            trackerAccent: '#E0AF68',
            trackerContainer: '#3D2A13',
            socialAccent: '#BB9AF7',
            malwareAccent: '#FF5370',
            telemetryAccent: '#7DCFFF',
            allowedAccent: '#73DACA',
          }
        : base;
    case 'NORD':
      return isDark
        ? {
            ...base,
            protectedAccent: '#A3BE8C',
            protectedContainer: '#1E3220',
            blockedAccent: '#BF616A',
            blockedContainer: '#3E191E',
            trackerAccent: '#EBCB8B',
            trackerContainer: '#3C3119',
            socialAccent: '#B48EAD',
            malwareAccent: '#D08770',
            telemetryAccent: '#88C0D0',
            allowedAccent: '#8FBCBB',
          }
        : base;
    case 'DRACULA':
      return isDark
        ? {
            ...base,
            protectedAccent: '#50FA7B',
            protectedContainer: '#103821',
            blockedAccent: '#FF5555',
            blockedContainer: '#481318',
            trackerAccent: '#FFB86C',
            trackerContainer: '#422811',
            socialAccent: '#FF79C6',
            malwareAccent: '#FF6E6E',
            telemetryAccent: '#8BE9FD',
            allowedAccent: '#50FA7B',
          }
        : base;
    case 'GRUVBOX':
      return isDark
        ? {
            ...base,
            protectedAccent: '#B8BB26',
            protectedContainer: '#282E12',
            blockedAccent: '#FB4934',
            blockedContainer: '#461510',
            trackerAccent: '#FABD2F',
            trackerContainer: '#3F2E0B',
            socialAccent: '#D3869B',
            malwareAccent: '#FE8019',
            telemetryAccent: '#83A598',
            allowedAccent: '#8EC07C',
          }
        : base;
    case 'DYNAMIC_ACCENT':
    case 'MATERIAL_YOU':
      return base;
  }
}

export function hexToRgba(hex: string, alpha: number): string {
  const clean = hex.replace('#', '');
  if (clean.length !== 6) return hex;
  const r = parseInt(clean.slice(0, 2), 16);
  const g = parseInt(clean.slice(2, 4), 16);
  const b = parseInt(clean.slice(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

export function buildLiquidGlassStyle(params: {
  scheme: ColorSchemeTokens;
  surfaceMode: SurfaceModeId;
  colorPalette: AppColorPaletteId;
  resolvedIsDark: boolean;
  blurIntensity: number;
  tintIntensity: number;
  amoledAmbientGlow: boolean;
  reducedMotion: boolean;
  isShieldActive: boolean;
}): LiquidGlassStyle {
  const {
    scheme,
    surfaceMode,
    colorPalette,
    resolvedIsDark,
    blurIntensity,
    tintIntensity,
    amoledAmbientGlow,
    reducedMotion,
    isShieldActive,
  } = params;
  const isAmoled = surfaceMode === 'PURE_BLACK_AMOLED';

  const glassFillBase = isAmoled
    ? '#0D0F16'
    : resolvedIsDark
      ? scheme.surfaceContainerHigh
      : '#FFFFFF';

  const glassFillElevated = isAmoled
    ? '#141824'
    : resolvedIsDark
      ? scheme.surfaceContainerHighest
      : '#FFFFFF';

  const specularTopLeft = isAmoled
    ? 'rgba(255, 255, 255, 0.24)'
    : resolvedIsDark
      ? 'rgba(255, 255, 255, 0.22)'
      : 'rgba(255, 255, 255, 0.92)';

  const specularMid = hexToRgba(scheme.primary, isAmoled ? 0.16 : resolvedIsDark ? 0.14 : 0.16);

  const specularBottomRight = isAmoled
    ? 'rgba(255, 255, 255, 0.04)'
    : resolvedIsDark
      ? 'rgba(255, 255, 255, 0.05)'
      : hexToRgba(scheme.outlineVariant, 0.35);

  const subtleDividerBorder = isAmoled
    ? 'rgba(255, 255, 255, 0.09)'
    : resolvedIsDark
      ? 'rgba(255, 255, 255, 0.08)'
      : hexToRgba(scheme.outlineVariant, 0.42);

  return {
    surfaceMode,
    colorPalette,
    resolvedIsDark,
    isAmoled,
    blurIntensity: Math.max(0, Math.min(1, blurIntensity)),
    tintIntensity: Math.max(0, Math.min(1, tintIntensity)),
    amoledAmbientGlow,
    reducedMotion,
    isShieldActive,
    glassFillBase,
    glassFillElevated,
    specularTopLeft,
    specularMid,
    specularBottomRight,
    ambientGlowPrimary: scheme.primary,
    ambientGlowSecondary: scheme.secondary,
    subtleDividerBorder,
  };
}
