---
name: Nusantara Urban Mobility
colors:
  surface: '#f9f9ff'
  surface-dim: '#d3daef'
  surface-bright: '#f9f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f1f3ff'
  surface-container: '#e9edff'
  surface-container-high: '#e1e8fd'
  surface-container-highest: '#dce2f7'
  on-surface: '#141b2b'
  on-surface-variant: '#3e4a39'
  inverse-surface: '#293040'
  inverse-on-surface: '#edf0ff'
  outline: '#6d7b67'
  outline-variant: '#bccbb4'
  surface-tint: '#006e08'
  primary: '#006e08'
  on-primary: '#ffffff'
  primary-container: '#00aa13'
  on-primary-container: '#003402'
  inverse-primary: '#56e24b'
  secondary: '#006b5a'
  on-secondary: '#ffffff'
  secondary-container: '#76f5d9'
  on-secondary-container: '#00705e'
  tertiary: '#006780'
  on-tertiary: '#ffffff'
  tertiary-container: '#399dbd'
  on-tertiary-container: '#002f3d'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#76ff66'
  primary-fixed-dim: '#56e24b'
  on-primary-fixed: '#002201'
  on-primary-fixed-variant: '#005304'
  secondary-fixed: '#79f8dc'
  secondary-fixed-dim: '#59dbc0'
  on-secondary-fixed: '#00201a'
  on-secondary-fixed-variant: '#005144'
  tertiary-fixed: '#b8eaff'
  tertiary-fixed-dim: '#76d2f4'
  on-tertiary-fixed: '#001f28'
  on-tertiary-fixed-variant: '#004d61'
  background: '#f9f9ff'
  on-background: '#141b2b'
  surface-variant: '#dce2f7'
typography:
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '700'
    lineHeight: 28px
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
  subheading:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 22px
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  body-sm:
    fontFamily: Inter
    fontSize: 13px
    fontWeight: '400'
    lineHeight: 18px
  label-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
  caption:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
  caption-xs:
    fontFamily: Inter
    fontSize: 11px
    fontWeight: '500'
    lineHeight: 14px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1rem
  margin: 1rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

The design system establishes a high-frequency, utilitarian, and deeply trusted mobile super-app aesthetic tailored for hyper-dense Indonesian transit hubs and daily commuter patterns. It balances the energetic velocity of quick-order on-demand services (GoRide, GoCar) with the institutional trust required for transit micro-investments, carbon tracking, and critical roadside safety. 

Key attributes:
- **Tone:** Energetic, culturally responsive, dependable, and friction-free.
- **Visual Style:** Modern Indonesian Super-App Minimalist Tactile. Flat, high-legibility surfaces are accented by hyper-saturated green anchors, pill-shaped action zones, and purposeful semantic color coding that cuts through glare in bright outdoor street-level environments.
- **Cultural Adaptability:** Built to communicate clearly across low-latency 3G/4G connections with dedicated low-signal fallback modes, high-contrast text rendering, and immediate, tactile feedback for one-handed operation on bustling transport commutes.

## Colors

The palette is engineered around high optical visibility and rapid semantic recognition:

- **Primary (`#00AA13` / Dark `#00880C` / Tint `#E8F7EA`):** The signature anchor. Drives core interactions, booking confirmations, dynamic GPS route paths, and active order trackers. Use `#E8F7EA` as the container tint for primary icon groupings and quick-filter pills.
- **Secondary (`#00A88F` Eco Teal):** Dedicated entirely to sustainability initiatives (GoGreen EV fleets, emissions offsets, and eco-milestone rewards).
- **Tertiary (`#0081A0` Info Blue):** Assigned to shared transit modes (GoBareng Carpool, KRL Commuter Line integrations, and multi-modal GoCommute ticketing).
- **Semantic Accents:**
  - **Alert Red (`#EE2737`):** Reserved for emergency actions (GoSafe SOS trigger), cancellation warnings, and overdue payments.
  - **Warning Amber (`#F59E0B`):** Dedicated to degraded states, notably *Mode Sinyal Lemah* (offline ticket cache & low-signal GPS fallback) and dynamic surge pricing notices.
- **Neutrals:**
  - `Background`: `#FFFFFF`
  - `Surface Card`: `#F7F9FA`
  - `Surface Dark`: `#1E293B` (for night-mode driver HUDs and active ride tracker sheets)
  - `Border`: `#E5E7EB`
  - `Text Primary`: `#111827`
  - `Text Secondary`: `#4B5563`

## Typography

The type scale combines **Plus Jakarta Sans** for expressive, humanistic Indonesian headlines and structural navigation anchors, paired with **Inter** for dense transactional receipts, route timelines, and tabular transport schedules.

- Use `headline-lg` strictly for primary page top bars and modal milestone celebrations.
- Use `headline-md` for bottom sheet ride headers (e.g., driver plate number and destination status).
- Maintain numbers in fare cards and ETA durations in `Plus Jakarta Sans SemiBold` or `Bold` with tabular figure settings (`tnum`) to eliminate layout jitter during live driver location streaming.

## Layout & Spacing

The layout is optimized for single-thumb mobile ergonomics targeting the native 390x844px viewport. 

- **Grid & Columns:** 4-column fluid mobile grid with 16px (`1rem`) outer margins and 16px gutters.
- **Rhythm:** An 8px base rhythm governs all sectional cards, while 4px micro-increments handle icon-to-label alignment, metadata chips, and driver status badges.
- **Vertical Reach Zones:** 
  - Primary call-to-action buttons, quick-booking carousels, and persistent navigation reside in the lower 40% of the viewport (thumb-reach comfort zone).
  - Ambient map views, route overviews, and live GPS pins occupy the upper 60% of screen real estate.
- **Edge Insets:** Dynamic top safe-area padding accommodates the hardware notch/Dynamic Island, while a 24px bottom buffer ensures bottom sheets and sticky CTAs clear system navigation bars cleanly.

## Elevation & Depth

Visual hierarchy uses clean, low-elevation layers that guarantee high legibility under direct sunlight without draining battery performance:

- **Level 0 (Canvas):** Pure `#FFFFFF` baseline for lists and text-heavy feeds.
- **Level 1 (Cards & Tile Surfaces):** `#F7F9FA` with a subtle 1px border (`#E5E7EB`). Shadows are intentionally avoided on static lists to maintain visual clarity.
- **Level 2 (Floating Action Trays & Map Hubs):** `#FFFFFF` surfaces with an ultra-diffused ambient drop shadow: `0px 4px 20px rgba(17, 24, 39, 0.08)`. Used for dynamic address search bars and floating vehicle selectors.
- **Level 3 (Modal Bottom Sheets):** `#FFFFFF` elevated with `0px -8px 32px rgba(17, 24, 39, 0.12)`, featuring a distinct tactile drag handle (`#D1D5DB`, 36x4px).
- **GoSafe SOS Shield Layer:** In SOS active states, apply an ambient warning glow: `0px 0px 24px rgba(238, 39, 55, 0.35)`.

## Shapes

The design system enforces a disciplined geometric rhythm that balances approachable, consumer-friendly softness with compact information packing:

- **Pill (Radius 999px):** Mandatory for all primary interactive controls—booking CTA buttons, category filter pills, pickup location quick-select tags, and vehicle type switchers.
- **Standard Cards (Radius 16px):** Standard across dashboard service grids, promo cards, ride summary blocks, and transit departure boards.
- **Bottom Sheets (Radius 24px Top):** Applied only to the top-left and top-right corners of sliding ride tracking sheets and checkout drawers.
- **Badges & Status Chips (Radius 8px):** Compact tags indicating fuel type (EV), vehicle capacity, coupon indicators, and payment tags.

## Components

### Buttons
- **Primary Action (Pill):** Height 48px, background `#00AA13`, text `#FFFFFF`, typography `label-md`. Active tap scale state: `transform: scale(0.98)`. Full-width inside bottom action bars.
- **Secondary / Outlined:** Height 48px, background `transparent`, border 1.5px `#E5E7EB`, text `#111827`.
- **GoSafe SOS Emergency Button:** Height 48px, background `#EE2737`, text `#FFFFFF`, pill shape, accompanied by a dedicated shield icon and tactile haptic trigger confirmation.

### Chips & Filter Pills
- **Service Switchers (GoRide / GoCar / GoGreen):** Height 36px, radius 999px. Unselected: background `#F7F9FA`, text `#4B5563`. Selected: background `#E8F7EA`, border 1px `#00AA13`, text `#00880C` with a bold weight.
- **Eco Badges:** Background `#E6F6F4`, text `#00A88F`, radius 8px, padding 4px 8px, font size 12px.

### Bottom Navigation Bar
- Fixed 4-slot bar: **Beranda**, **GoCommute**, **GoGreen**, **Profil/Keamanan**.
- Height 64px + home indicator safe area. Active state: icon tint `#00AA13` with a 4px green indicator dot below the label. Inactive state: `#4B5563`.

### Cards & Service Tiles
- **Dashboard Service Tile:** 72x72px footprint, `#F7F9FA` background, 16px radius, containing a 32x32px centered vector icon, with the text label placed directly beneath in `caption` weight.
- **Live Ride Tracking Card:** Bottom sheet overlay with driver profile avatar (48px circular), vehicle plate badge (pill, background `#F7F9FA`, border `#E5E7EB`), and multi-step vertical destination timeline connected by a 2px `#00AA13` continuous line.

### Input Fields & Search Bars
- **Floating Destination Input:** Height 52px, radius 999px, background `#FFFFFF`, shadow level 2, border 1px `#E5E7EB`. Contains a green circular pickup indicator icon (8px) or red pin destination icon (8px) leading the placeholder text.

### Network Indicator Banner (Mode Sinyal Lemah)
- Compact persistent bar pinned below the top navigation bar. Background `#FEF3C7`, border bottom 1px `#F59E0B`, text `#92400E`, typography `caption`. Displays offline-cached transit tickets and cached QR codes without blocking active navigation.