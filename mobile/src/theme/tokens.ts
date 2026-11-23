/**
 * Nusantara Urban Mobility — Exact Stitch Material 3 Design Tokens
 * Matched 1:1 with nusantara_urban_mobility/DESIGN.md and SCR-01..SCR-12.
 */
export const Colors = {
  // Primary Gojek Greens
  primary: '#00AA13',
  primaryDeep: '#006E08',
  primaryDark: '#005304',
  primaryTint: '#E8F7EA',
  primaryFixed: '#76FF66',
  primaryFixedDim: '#56E24B',
  onPrimaryFixed: '#002201',

  // Secondary Eco Teal / Aqua Mint (GoBareng & GoGreen EV)
  ecoTeal: '#006B5A',
  ecoTealBright: '#00A88F',
  ecoTealTint: '#E6F6F4',
  secondaryFixed: '#76F5D9',
  secondaryContainer: '#76F5D9',
  onSecondaryFixed: '#00201A',
  onSecondaryContainer: '#005144',

  // Tertiary Commute Info Blue
  commuteBlue: '#006780',
  commuteBlueBright: '#0081A0',
  commuteBlueTint: '#E0F2FE',
  tertiaryFixed: '#B8EAFF',
  onTertiaryFixed: '#001F28',

  // Semantic Alert & Warning
  alertRed: '#BA1A1A',
  alertRedBright: '#EE2737',
  alertRedTint: '#FEF2F2',
  errorContainer: '#FFDAD6',
  onErrorContainer: '#93000A',
  warningAmber: '#F59E0B',
  warningAmberTint: '#FEF3C7',
  warningAmberChip: '#FDE68A',
  warningAmberDark: '#92400E',

  // Tonal Surfaces (Nusantara Lavender-White Hierarchy)
  surface: '#F9F9FF',
  surfaceLowest: '#FFFFFF',
  surfaceLow: '#F1F3FF',
  surfaceContainer: '#E9EDFF',
  surfaceHigh: '#E1E8FD',
  surfaceHighest: '#DCE2F7',
  surfaceMuted: '#F7F9FA',

  // Inverse & Neutrals
  card: '#FFFFFF',
  dark: '#141B2B',
  inverseSurface: '#293040',
  inverseOnSurface: '#EDF0FF',
  border: '#E5E7EB',
  outlineVariant: '#BCCBB4',
  textPrimary: '#141B2B',
  textSecondary: '#3E4A39',
  textMuted: '#6D7B67',
} as const;

export const Fonts = {
  headingMedium: 'PlusJakartaSans_500Medium',
  headingSemiBold: 'PlusJakartaSans_600SemiBold',
  headingBold: 'PlusJakartaSans_700Bold',
  headingExtraBold: 'PlusJakartaSans_800ExtraBold',
  bodyRegular: 'Inter_400Regular',
  bodyMedium: 'Inter_500Medium',
  bodySemiBold: 'Inter_600SemiBold',
  bodyBold: 'Inter_700Bold',
} as const;

export const Shadows = {
  card: {
    shadowColor: '#141B2B',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.05,
    shadowRadius: 10,
    elevation: 2,
  },
  floating: {
    shadowColor: '#141B2B',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.08,
    shadowRadius: 18,
    elevation: 4,
  },
  sheet: {
    shadowColor: '#141B2B',
    shadowOffset: { width: 0, height: -6 },
    shadowOpacity: 0.1,
    shadowRadius: 24,
    elevation: 8,
  },
  sosGlow: {
    shadowColor: '#EE2737',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.4,
    shadowRadius: 16,
    elevation: 8,
  },
} as const;

export const Radii = {
  sm: 8,
  md: 12,
  card: 16,
  sheet: 24,
  pill: 999,
} as const;
