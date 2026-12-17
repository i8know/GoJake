# GoJake Android Native (Core Vertical Slice) Design Document

- **Date:** 2026-12-17
- **Target Platform:** Android Native (minSdk 26 / Android 8.0+, targetSdk 35, compileSdk 35)
- **Package ID:** `com.nusantara.gojekclone`
- **Deep Link Scheme:** `gojekclone://guardian/{shareToken}`
- **Design System Reference:** `design-reference/stitch-screens/nusantara_urban_mobility/DESIGN.md`
- **Backend Schema Reference:** `supabase/migrations/20261123000100_init_gojek_r2_1_r2_2.sql`, `supabase/migrations/20261123000200_auth_profiles_and_bootstrap.sql`

---

## 1. Intent and Why

GoJake previously lived as a Next.js 15 website at the repository root with an Expo React Native prototype in `mobile/`. The owner explicitly decided to drop both the website and Expo and make this repository a pure **Android Native** application built with Kotlin, Jetpack Compose, and Gradle.

To avoid a bloated big-bang rewrite across all 12 screens before verifying a real APK build on this Arch Linux machine, this release delivers a **core vertical slice** end-to-end: authentication, home hub, ride booking, active trip with GoSafe SOS and route-deviation detection, Live Guardian deep-link view, low-signal/offline order queue with SMS fallback, and profile/emergency contact management. Subsequent features (GoBareng carpool, GoCommute subscriptions, GoGreen carbon tracker) will be added incrementally on top of this verified native foundation.

---

## 2. Goals, Non-Goals, and Anti-Goals

### Goals
1. Replace the repository root with a clean single-module Gradle Android Native project (`:app`), removing Next.js (`src/`, `next.config.ts`, `package.json`, `package-lock.json`, `postcss.config.mjs`, `tsconfig.json`, `tests/`) and Expo (`mobile/`), while preserving `db/`, `docs/`, `design-reference/`, and existing `supabase/` migrations plus 1 new SQL migration for public Live Guardian RPC access.
2. Provision a working user-space Android build toolchain on this Arch Linux machine (JDK 17 via `mise`, Android SDK command-line tools + platform 35 + build-tools in `~/Android/Sdk`, no `sudo`) so `./gradlew testDebugUnitTest assembleDebug` produces a real installable `app-debug.apk`.
3. Implement 7 working native Compose screens aligned with *Nusantara Urban Mobility* (`DESIGN.md`) and Antislop `DURING` quality rules:
   - `LoginScreen` (Supabase email/password, sign-up, OTP, plus explicit Sandbox Mode when Supabase keys are absent)
   - `HomeScreen` (`SCR-01` core: active ride shortcut, quick booking trigger, network quality status, sandbox/live indicator)
   - `BookingScreen` (`SCR-02` core: pickup/destination entry, GoRide / GoCar service selection, fare estimate, direct booking or offline queue handoff when degraded)
   - `ActiveTripScreen` (`SCR-03` + `SCR-04`: live route vector canvas, GPS telemetry/deviation simulation & real device GPS reader, GoSafe SOS trigger with 10-second deviation/stop anomaly modal, real AES-256-GCM audio envelope encryption + optional `MediaRecorder` cabin capture, direct 1193 emergency dial intent, Live Guardian share link)
   - `LiveGuardianScreen` (`SCR-05`: public deep-linkable route `gojekclone://guardian/{shareToken}` showing live alert status, coordinates, deviation, Satgas ticket ID, and Supabase Realtime updates when configured)
   - `OfflineModeScreen` (`SCR-12`: low-signal/offline mode UI, < 50 KB payload order enqueueing with `idempotency_token` deduplication in Room SQLite, SMS fallback composer to `3456`, sync trigger when back online)
   - `ProfileScreen` (user profile info, manage 1..3 verified emergency contacts enforced locally and in Supabase, sign out)
4. Port and unit-test all core domain rules in pure Kotlin JUnit tests: Haversine distance, point-to-polyline route deviation (> 1 km), unplanned stop anomaly (> 5 min), emergency contact cap (max 3), offline payload guard (< 50 KB), and idempotency deduplication.

### Non-Goals (Deferred to Phase 2+)
- FR-14 GoBareng Carpool (`SCR-06`, `SCR-07`)
- FR-15 GoCommute Subscription & Multi-Stop (`SCR-08`, `SCR-09`)
- FR-16 GoGreen EV Fleet & Eco-Points (`SCR-10`, `SCR-11`)
- Paid Google Maps SDK or tile-map rendering (initial map uses interactive Compose `Canvas` polyline/markers; replaceable later)
- Real GoPay payment gateway integration
- Play Store release signing / CI pipeline

### Anti-Goals (Failure Conditions Even If Build Passes)
- Shipping dead buttons, placeholder tabs pointing to unbuilt screens, or placebo controls (violates Antislop R-24, R-26). Bottom navigation must ONLY contain active screens (`Beranda`, `Offline`, `Profil`).
- Leaving Next.js or Expo files behind in the working tree.
- Claiming an APK builds without actually running `./gradlew testDebugUnitTest assembleDebug` and observing exit code 0.
- Using em dashes (`—`) in UI copy, leaking `service_role` keys, or shipping fake testimonials/statistics (Antislop R-02, R-17, R-18, R-36).

---

## 3. Constraints

1. **Host OS:** Arch Linux x86_64 with 115 GB free disk, Node/npm and `mise` installed, no root `sudo` required. JDK 17 and Android SDK must install into user directories (`~/.local/share/mise` and `~/Android/Sdk`), with `local.properties` (gitignored) pointing `sdk.dir` to `~/Android/Sdk`.
2. **Supabase Configuration:** Credentials are supplied via `local.properties` / environment variables (`SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEY`, injected into `BuildConfig`, NEVER `service_role`). When unconfigured, the app must run cleanly in an explicit **Mode Sandbox Lokal** backed by Room SQLite and clearly labeled in UI (Antislop R-38).
3. **Android Runtime Permissions:**
   - `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`: requested gracefully on `ActiveTripScreen`; if denied, user can still enter addresses manually and test route telemetry safely.
   - `RECORD_AUDIO`: requested when activating GoSafe SOS cabin recording; if denied, SOS still dispatches GPS, Satgas ticket, and encrypted metadata envelope without failing.
   - `ACCESS_NETWORK_STATE`, `INTERNET`: used by `ConnectivityManager` network callback to detect offline/2G low-signal states.
   - `POST_NOTIFICATIONS` (API 33+): optional; in-app banners remain the guaranteed fallback.
4. **Navigation Auth Guard:** `LoginScreen`, `LiveGuardianScreen` (`gojekclone://guardian/{shareToken}`), and `OfflineModeScreen` are publicly accessible without active login (matching existing mobile security contract in `mobile/src/core/auth/AuthContext.tsx`). All other screens require an authenticated Supabase session or explicit Sandbox Mode sign-in.

---

## 4. Approaches Considered

| Approach | Summary | Trade-offs | Decision |
| :--- | :--- | :--- | :--- |
| **A (Selected): Single-module Gradle at root + Compose + Room + Supabase-KT + Vector Map Canvas** | Remove Next.js and Expo, place pure Android Native `:app` project at repo root with feature-first packages, manual DI (`AppContainer`), Room SQLite, Supabase-KT (Ktor engine), AES-256-GCM encryption, and interactive Compose Canvas map. | Lean, fast Gradle build, zero Hilt/multi-module boilerplate, directly fulfills native-only goal, easy to extend for Phase 2 modules. Map uses interactive vector canvas until a tile provider is chosen. | **Chosen by user** |
| **B: Multi-module Clean Architecture + Hilt DI + MapLibre/OSMDroid** | Split into `:app`, `:core:*`, `:feature:*`, add Hilt/KSP and native OSM/MapLibre map tiles. | Real street tiles and strict module boundaries, but heavy Gradle/KSP boilerplate and slow initial builds for a core vertical slice. | Rejected |
| **C: Single-module inside `android/` subfolder first** | Keep Next.js and Expo files alongside `android/` until APK verification finishes. | Easy side-by-side diffing during migration, but leaves repo mixed and requires extra move/cleanup step. | Rejected |

---

## 5. Architecture and Technical Decisions

### 5.1 Repository Layout (Owner-Approved Call)
```text
/home/kaizza/GoJake/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/nusantara/gojekclone/
│       │   │   ├── GoJakeApp.kt                  # Initializes AppContainer
│       │   │   ├── MainActivity.kt               # Edge-to-edge Compose host + deep link intent handling
│       │   │   ├── di/AppContainer.kt            # Simple manual dependency wiring (no Hilt)
│       │   │   ├── domain/
│       │   │   │   ├── model/DomainModels.kt     # Pure Kotlin immutable models & enums
│       │   │   │   └── rules/SafetyAndOfflineRules.kt  # Pure Kotlin FR-13 & FR-17 rules
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── GoJakeDatabase.kt     # Room DB (offline_order_queues, emergency_contacts, local_trips, safety_alerts)
│       │   │   │   │   ├── Entities.kt
│       │   │   │   │   └── Daos.kt
│       │   │   │   ├── remote/
│       │   │   │   │   └── SupabaseGateway.kt    # Supabase-KT Auth, PostgREST, Realtime, Storage (`gosafe-audio`) with null-safe sandbox fallback
│       │   │   │   ├── security/
│       │   │   │   │   └── AudioEncryptor.kt     # Real AES-256-GCM via javax.crypto + Android Keystore (with JVM test key fallback) + SHA-256 hash + 30-day retention
│       │   │   │   ├── device/
│       │   │   │   │   ├── LocationTracker.kt    # LocationManager / GPS listener + Haversine evaluator
│       │   │   │   │   ├── NetworkMonitor.kt     # ConnectivityManager callback (4G / 2G_SLOW / OFFLINE)
│       │   │   │   │   ├── CabinAudioRecorder.kt # Android MediaRecorder temp file -> encrypt -> delete plaintext file
│       │   │   │   │   └── NativeIntents.kt      # ACTION_SENDTO (`smsto:3456`) and ACTION_DIAL (`tel:1193`) + share sheet
│       │   │   │   └── repository/GoJakeRepository.kt # Single source of truth uniting Room + SupabaseGateway
│       │   │   └── ui/
│       │   │       ├── theme/                    # Nusantara Urban Mobility colors, typography (Plus Jakarta Sans + Inter), shapes
│       │   │       ├── navigation/AppNavGraph.kt # Navigation Compose + auth guard + 3-tab bottom bar
│       │   │       ├── components/               # RouteVectorCanvas, NetworkBanner, RouteDeviationDialog, StatusStates
│       │   │       └── screens/
│       │   │           ├── LoginScreen.kt
│       │   │           ├── HomeScreen.kt
│       │   │           ├── BookingScreen.kt
│       │   │           ├── ActiveTripScreen.kt
│       │   │           ├── LiveGuardianScreen.kt
│       │   │           ├── OfflineModeScreen.kt
│       │   │           └── ProfileScreen.kt
│       │   └── res/
│       │       ├── font/                         # Bundled Plus Jakarta Sans & Inter TTFs (or downloadable/embedded fallback)
│       │       ├── values/strings.xml, themes.xml
│       │       └── mipmap-*/                     # App icon assets adapted from existing icon.png
│       └── test/java/com/nusantara/gojekclone/
│           ├── SafetyAndOfflineRulesTest.kt      # JUnit tests for FR-13 & FR-17 domain rules
│           └── AudioEncryptorTest.kt             # JUnit test for AES-256-GCM encryption + SHA-256 digest
├── gradle/
│   ├── libs.versions.toml                        # Version catalog
│   └── wrapper/                                  # Gradle Wrapper
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── supabase/                                     # Preserved + 1 new migration (`20261217000100_public_guardian_rpc.sql`)
├── db/                                           # Preserved untouched
├── docs/                                         # Preserved + specs/plans
└── design-reference/                             # Preserved untouched
```

### 5.2 Key Technical Choices (Owner Decisions & Builder Calls Made Explicit)
- **Public Live Guardian & Supabase RLS (Owner Decision):** Because the Next.js server is removed and `public.safety_alerts` RLS restricts direct table access to `auth.uid() = user_id`, we add 1 new SQL migration (`supabase/migrations/20261217000100_public_guardian_rpc.sql`) defining a read-only `SECURITY DEFINER` function `public.fetch_guardian_by_token(p_share_token text)` with `set search_path = ''`, granted to `anon` and `authenticated`. It returns only the single token-matched alert snapshot (status, coordinates, deviation_km, satgas_ticket_id, encrypted_audio_hash, created_at, driver name/plate/model, origin/destination). Live telemetry updates use a Supabase Realtime Broadcast channel `guardian:<shareToken>` published by the active trip owner. Guardians are strictly read-only; only the authenticated trip owner can mark an alert `RESOLVED`.
- **Offline Sync Contract (Builder Call):** `OfflineModeScreen` works without login by saving pending orders in Room (`userId: String?`) and launching SMS `3456` immediately. When Supabase is configured and an unauthenticated user taps Sync, the app routes to `LoginScreen` first; once signed in, pending anonymous Room rows are re-attributed to `auth.uid()` and upserted to `public.offline_order_queues` (`compressed_payload` hex-encoded `bytea`, `sync_state = 'SYNCED'`). Syncing updates the queue state cleanly and does not auto-create `trips` rows.
- **Audio Security & Lifecycle on `targetSdk 35` (Builder Call):** When SOS triggers with `RECORD_AUDIO` granted, `CabinAudioRecorder` records a bounded 10-second in-screen cabin audio clip (with visible countdown and stop-early button) into app-private cache. Once captured (or stopped early), `AudioEncryptor` encrypts the raw bytes using `AES/GCM/NoPadding` (256-bit key stored in Android Keystore, 12-byte random IV), computes SHA-256 digest, deletes plaintext immediately, uploads encrypted bytes to `gosafe-audio/<userId>/<alertId>.enc` when Supabase is online, and records `audioRetentionUntil = now + 30 days`. Bounded in-screen capture avoids Android 15 microphone `ForegroundService` boilerplate for v1 (upgradeable later if continuous background recording during dialer switches is needed). If microphone permission is denied or unavailable, SOS still dispatches immediately with an encrypted JSON telemetry envelope.
- **Supabase Auth OTP Flow (Builder Call):** `LoginScreen` implements 6-digit Email OTP verification in-app (`signInWith(OTP)` followed by a 6-digit code step calling `verifyEmailOtp`), alongside email/password sign-in, sign-up, and explicit Sandbox Mode. This requires zero extra redirect URL configuration in Supabase and avoids deep-link conflicts with `gojekclone://guardian/{shareToken}`.
- **Dependency Injection (Builder Call):** Simple manual `AppContainer` on `Application` subclass (no Hilt/Dagger) to keep build fast and code lean.
- **Database:** AndroidX Room with KSP for offline-first persistence (`offline_order_queues`, `emergency_contacts`, `trips`, `safety_alerts`).
- **Supabase Client:** `io.github.jan-tennert.supabase` (Supabase-KT v3 with Ktor Android/OkHttp engine: `auth-kt`, `postgrest-kt`, `realtime-kt`, `storage-kt`). Uses `BuildConfig.SUPABASE_URL` and `BuildConfig.SUPABASE_PUBLISHABLE_KEY` loaded from `local.properties` or env vars; defaults to empty strings for Sandbox Mode.
- **Native System Actions:**
  - SMS Fallback (FR-17): `Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:3456"))` with pre-filled compact order token payload (`sms_body`). Does not require dangerous `SEND_SMS` permission.
  - Satgas Emergency Call (FR-13): `Intent(Intent.ACTION_DIAL, Uri.parse("tel:1193"))` so user immediately confirms the call without needing `CALL_PHONE`.
  - Live Guardian Share (FR-13): Android system share sheet (`Intent.ACTION_SEND`) sharing `gojekclone://guardian/<shareToken>` and web fallback URL.
- **Deep Link:** `AndroidManifest.xml` registers an intent filter on `MainActivity` for scheme `gojekclone`, host `guardian`, pathPrefix `/`, routing directly into `LiveGuardianScreen(shareToken)` without requiring login.

### 5.3 UI and Design System Decisions (Antislop `DURING` + `DESIGN.md`)
- **Theme:** Light-first *Nusantara Urban Mobility* (`#FFFFFF` canvas, `#F7F9FA` Level-1 cards with `1.dp` `#E5E7EB` border, `#00AA13` primary green, `#00880C` dark green, `#E8F7EA` green tint, `#EE2737` SOS alert red, `#F59E0B` low-signal amber, `#111827` primary text, `#4B5563` secondary text).
- **Typography:** Plus Jakarta Sans (headlines, labels, tabular `tnum` numbers for fares/ETA) + Inter (body, receipts, timelines), using `sp` units for Android font scaling compliance.
- **Shapes & Hierarchy (R-11, R-12, R-13):**
  - Primary CTA buttons & service chips: Pill (`RoundedCornerShape(999.dp)`), min height `48.dp`.
  - Standard cards: `16.dp` radius, flat Level-1 (`#F7F9FA` + `1.dp` `#E5E7EB` border), no blanket shadows.
  - Bottom sheets / active trip tray: `24.dp` top corners, subtle elevation (`8.dp`).
  - Status badges: `8.dp` radius.
  - Glow accent: reserved strictly for active GoSafe SOS emergency state only (1 element, complies with R-13).
- **Navigation & States (R-03, R-24, R-26, R-27, R-39):**
  - Fixed 3-slot bottom bar (`Beranda`, `Offline`, `Profil`) with `64.dp` height + system navigation bar insets, active `#00AA13` icon + 4dp dot, inactive `#4B5563`. Zero unimplemented tabs.
  - Every data list/card (trips, emergency contacts, offline queue, guardian alert) handles **Loading**, **Empty**, and **Error** states cleanly.
  - Every interactive control has minimum `48.dp` touch target and explicit `contentDescription` / Compose semantics for TalkBack.
  - Zero em dashes (`—`) in all Indonesian copy; zero invented metrics or fake testimonials; Sandbox Mode clearly labeled as `Mode Sandbox Lokal` when Supabase keys are unconfigured.

### 5.4 Left to the Builder
- Exact Gradle version catalog pin versions (compatible with JDK 17 + AGP 8.7+ + Kotlin 2.0/2.1 + Compose BOM + Room KSP + Supabase-KT v3).
- Exact bundled font sourcing (downloading Plus Jakarta Sans & Inter `.ttf` files into `res/font/` or using Google Fonts downloadable font provider with clean system sans fallback if offline).
- Exact composable decomposition inside each screen file and Compose preview helpers.
- Exact `proguard-rules.pro` keep rules for Ktor/Kotlinx Serialization.

---

## 6. Verification Criteria

Before declaring implementation complete:
1. Repository root contains no Next.js (`src/`, `next.config.ts`, root `package.json`) or Expo (`mobile/`) files.
2. `./gradlew testDebugUnitTest` passes 100% of domain and encryption unit tests (FR-13 route deviation > 1 km, unplanned stop > 5 min, max 3 emergency contacts, FR-17 < 50 KB payload guard & idempotency deduplication, AES-256-GCM round-trip + SHA-256 hash).
3. `./gradlew assembleDebug` exits 0 and produces `app/build/outputs/apk/debug/app-debug.apk`.
4. Static verification of all 7 Compose screens confirms: zero em dashes in UI strings, every button wired to a real action/handler, minimum 48dp targets, WCAG AA contrast pairs, explicit Loading/Empty/Error states, and valid deep-link manifest registration.
