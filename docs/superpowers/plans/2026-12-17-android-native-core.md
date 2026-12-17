# GoJake Android Native Core Vertical Slice Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the Next.js website and Expo prototype with a pure Kotlin + Jetpack Compose Android Native application delivering the core vertical slice (Auth, Home, Booking, Active Trip + GoSafe SOS/Deviation, Public Live Guardian deep link, Offline Mode + SMS fallback, and Profile/Emergency Contacts) that compiles into a verified `app-debug.apk`.

**Architecture:** Single-module `:app` Gradle project at the repository root using feature-first packages (`domain`, `data`, `di`, `ui`), manual `AppContainer` dependency injection (no Hilt), Room SQLite for offline-first persistence, Supabase-KT v3 (Ktor engine) with graceful local Sandbox Mode fallback, Android Keystore AES-256-GCM encryption for 10-second bounded SOS audio clips, and Material 3 Jetpack Compose styled with *Nusantara Urban Mobility* tokens.

**Tech Stack:** Kotlin 2.1, AGP 8.7+, Jetpack Compose BOM + Material 3, Navigation Compose, Room + KSP, Supabase-KT v3 (`auth-kt`, `postgrest-kt`, `realtime-kt`, `storage-kt`), Ktor Android/OkHttp, Coroutines, JUnit 4.

**Spec:** `docs/superpowers/specs/2026-12-17-android-native-core-design.md`

## Global Constraints

- Platform: `minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`, `applicationId = "com.nusantara.gojekclone"`, deep link `gojekclone://guardian/{shareToken}`.
- Repo hygiene: delete Next.js (`src/`, `next.config.ts`, `package.json`, `package-lock.json`, `postcss.config.mjs`, `tsconfig.json`, `tests/`) and Expo (`mobile/`); keep `supabase/`, `db/`, `docs/`, `design-reference/`.
- Toolchain: user-space JDK 17 via `mise` + Android SDK CLI in `~/Android/Sdk` (no `sudo`); `local.properties` gitignored.
- Security: `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` only via `BuildConfig` (NEVER `service_role`); public routes strictly `login`, `guardian/{shareToken}`, `offline-mode`; plaintext cabin audio deleted immediately after AES-256-GCM encryption; 30-day UU PDP retention timestamp.
- Antislop (`DURING` mode) + `DESIGN.md`: zero em dashes (`—`) in UI copy/docs, WCAG AA >= 4.5:1 on all normal text (`#006E08`/`#00880C` primary filled buttons, `#BA1A1A` SOS filled buttons, `#006E08` on `#E8F7EA` chips, `#92400E` on `#FEF3C7` warning banner), min `48.dp` touch targets, 3-tab bottom bar (`Beranda`, `Offline`, `Profil`) with zero dead controls, explicit Loading/Empty/Error states, TalkBack `contentDescription` on icon controls, Sandbox Mode explicitly labeled.

## Review Focus

1. **Multi-byte UTF-8 offline payload boundary:** Indonesian strings or emojis could exceed 51,200 bytes while `String.length < 51200`; `SafetyAndOfflineRules.enqueueOfflineOrder` must measure `toByteArray(Charsets.UTF_8).size` and reject `>= 51200`.
2. **Duplicate or malformed emergency contacts:** Whitespace-only names/phones, duplicate phone numbers, or adding a 4th contact must be rejected cleanly with clear Indonesian messages.
3. **Empty polyline or negative stop time in telemetry:** `computeRouteDeviationKm` on an empty polyline must return `0.0` (not `Double.POSITIVE_INFINITY`), and negative stop minutes must never trigger a false anomaly.
4. **AES-256-GCM unique IV per encryption:** Encrypting the same audio bytes twice must generate distinct 12-byte IVs and ciphertexts while decrypting back to identical plaintext.
5. **Unauthenticated offline sync handoff:** Queued offline orders created while signed out must keep `userId = null` in Room, remain usable for SMS `3456`, and re-attribute cleanly to `auth.uid()` upon login before Supabase upsert.

---

### Task 1: Provision User-Space Android Toolchain & Scaffold Root Gradle Project

**Files:**
- Delete: `src/`, `next.config.ts`, `package.json`, `package-lock.json`, `postcss.config.mjs`, `tsconfig.json`, `tests/`, `mobile/` (after copying icon PNG to `app/src/main/res/drawable/ic_gojake_launcher.png`)
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradle/wrapper/*`, `gradlew`, `app/build.gradle.kts`, `app/proguard-rules.pro`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/values/strings.xml`, `app/src/main/res/values/themes.xml`, `.gitignore` (updated for Android/Gradle/local.properties)

**Interfaces:**
- Produces: runnable `./gradlew` with `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, `BuildConfig.SUPABASE_URL`, `BuildConfig.SUPABASE_PUBLISHABLE_KEY`, deep link `gojekclone://guardian/{shareToken}` in `AndroidManifest.xml`.

- [ ] **Step 1:** Install JDK 17 via `mise` and Android SDK command-line tools (`platforms;android-35`, `build-tools;35.0.0`, `platform-tools`) into `~/Android/Sdk`, write gitignored `local.properties`.
- [ ] **Step 2:** Copy `mobile/assets/images/icon.png` to `app/src/main/res/drawable/ic_gojake_launcher.png`, then remove Next.js and Expo files from the working tree.
- [ ] **Step 3:** Create Gradle root configuration, version catalog, Gradle wrapper, `app/build.gradle.kts`, `AndroidManifest.xml`, resources, and update `.gitignore`.
- [ ] **Step 4:** Verify `./gradlew tasks --quiet` exits 0.
- [ ] **Step 5:** Commit Gradle scaffold and cleanup of Next.js/Expo.

---

### Task 2: Supabase Public Live Guardian RPC Migration

**Files:**
- Create: `supabase/migrations/20261217000100_public_guardian_rpc.sql`

**Interfaces:**
- Produces: SQL RPC `public.fetch_guardian_by_token(p_share_token text)` returning 0 or 1 row (`alert_id`, `trip_id`, `trigger_type`, `status`, `satgas_ticket_id`, `current_lat`, `current_lng`, `deviation_km`, `encrypted_audio_hash`, `audio_retention_until`, `created_at`, `driver_name`, `vehicle_plate`, `vehicle_model`, `origin_label`, `destination_label`), `SECURITY DEFINER`, `set search_path = ''`, granted to `anon` and `authenticated`.

- [ ] **Step 1:** Create `supabase/migrations/20261217000100_public_guardian_rpc.sql` implementing the read-only token-scoped RPC and revoking public write access.
- [ ] **Step 2:** Verify migration SQL syntax, `SECURITY DEFINER`, `set search_path = ''`, and column alignment with `20261123000100_init_gojek_r2_1_r2_2.sql`.
- [ ] **Step 3:** Commit migration file.

---

### Task 3: Pure Kotlin Domain Models & FR-13/FR-17 Rules (TDD)

**Files:**
- Create: `app/src/main/java/com/nusantara/gojekclone/domain/model/DomainModels.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/domain/rules/SafetyAndOfflineRules.kt`
- Test: `app/src/test/java/com/nusantara/gojekclone/SafetyAndOfflineRulesTest.kt`

**Interfaces:**
- Produces:
  - Models: `LatLng`, `SafetyTriggerType`, `SafetyAlertStatus`, `NetworkQuality`, `FallbackChannel`, `SyncState`, `ServiceType`, `DriverInfo`, `EmergencyContact`, `TripRecord`, `SafetyAlertRecord`, `OfflineOrderItem`, `GuardianSnapshot`, `AuthSessionState`
  - Functions in `SafetyAndOfflineRules`:
    - `haversineDistanceKm(a: LatLng, b: LatLng): Double`
    - `computeRouteDeviationKm(current: LatLng, polyline: List<LatLng>): Double`
    - `evaluateSafetyAnomaly(deviationKm: Double, unplannedStopMinutes: Double): AnomalyVerdict`
    - `validateEmergencyContactAdd(existing: List<EmergencyContact>, name: String, phone: String): ValidationResult`
    - `validateAndBuildOfflineOrder(existing: List<OfflineOrderItem>, idempotencyToken: String, origin: String, destination: String, serviceType: ServiceType, estimatedFare: Int, isOfflineOrSlow: Boolean, userId: String?): OfflineEnqueueResult`
    - `shouldSuggestLiteMode(latencyMs: Int, isConnected: Boolean): Boolean`
    - `buildSmsFallbackBody(orderId: String, serviceType: ServiceType, origin: String, destination: String, idempotencyToken: String): String`

- [ ] **Step 1:** Write failing JUnit tests in `SafetyAndOfflineRulesTest.kt` covering all domain rules and Review Focus cases #1, #2, #3.
- [ ] **Step 2:** Run `./gradlew testDebugUnitTest` and verify compilation/test failure before implementation.
- [ ] **Step 3:** Implement `DomainModels.kt` and `SafetyAndOfflineRules.kt`.
- [ ] **Step 4:** Run `./gradlew testDebugUnitTest` and verify all tests pass.
- [ ] **Step 5:** Commit domain models and tests.

---

### Task 4: AES-256-GCM Audio Encryptor (TDD)

**Files:**
- Create: `app/src/main/java/com/nusantara/gojekclone/data/security/AudioEncryptor.kt`
- Test: `app/src/test/java/com/nusantara/gojekclone/AudioEncryptorTest.kt`

**Interfaces:**
- Produces:
  - `SecretKeyProvider` interface (`getOrCreateAesKey(): SecretKey`) with `AndroidKeyStoreKeyProvider` and `InMemoryKeyProvider` (for JVM tests)
  - `EncryptedAudioResult(algorithm: String, cipherHashSha256: String, encryptedBytes: ByteArray, retentionUntilIso: String)`
  - `AudioEncryptor.encrypt(plainBytes: ByteArray, nowEpochMs: Long): EncryptedAudioResult`
  - `AudioEncryptor.decrypt(encryptedBytes: ByteArray): ByteArray`

- [ ] **Step 1:** Write failing JUnit tests in `AudioEncryptorTest.kt` covering round-trip encrypt/decrypt, unique IV (Review Focus #4), 64-char SHA-256 hex digest, and 30-day retention timestamp.
- [ ] **Step 2:** Run `./gradlew testDebugUnitTest` to verify failure.
- [ ] **Step 3:** Implement `AudioEncryptor.kt`.
- [ ] **Step 4:** Run `./gradlew testDebugUnitTest` to verify pass.
- [ ] **Step 5:** Commit `AudioEncryptor.kt` and its unit test.

---

### Task 5: Data Layer (Room SQLite, SupabaseGateway, Device Services, Repository)

**Files:**
- Create: `app/src/main/java/com/nusantara/gojekclone/data/local/Entities.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/data/local/Daos.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/data/local/GoJakeDatabase.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/data/remote/SupabaseGateway.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/data/device/LocationTracker.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/data/device/NetworkMonitor.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/data/device/CabinAudioRecorder.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/data/device/NativeIntents.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/data/repository/GoJakeRepository.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/di/AppContainer.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/GoJakeApp.kt`
- Test: `app/src/test/java/com/nusantara/gojekclone/OfflineSyncReattributionTest.kt`

**Interfaces:**
- Consumes: Task 3 domain models & rules, Task 4 `AudioEncryptor`.
- Produces: `GoJakeRepository` reactive `StateFlow`s + suspend actions for auth (`signInWithPassword`, `signUp`, `sendEmailOtp`, `verifyEmailOtp`, `enterSandboxMode`, `signOut`), trips (`createTrip`, `updateTelemetry`, `completeTrip`), GoSafe (`triggerSos`, `resolveAlert`, `loadGuardianSnapshot`, `subscribeGuardianLive`), offline (`enqueueOfflineOrder`, `syncPendingOfflineOrders`), and contacts (`addEmergencyContact`, `deleteEmergencyContact`).

- [ ] **Step 1:** Implement Room entities (`userId: String?` on `OfflineOrderEntity` per Review Focus #5), DAOs, and `GoJakeDatabase`.
- [ ] **Step 2:** Implement `SupabaseGateway.kt` (Supabase-KT v3 Auth, PostgREST, `fetch_guardian_by_token` RPC, Realtime Broadcast `guardian:<token>`, Storage `gosafe-audio`, null-safe sandbox fallback).
- [ ] **Step 3:** Implement `LocationTracker`, `NetworkMonitor`, `CabinAudioRecorder` (bounded 10s `MediaRecorder` clip with immediate plaintext deletion), and `NativeIntents` (`smsto:3456`, `tel:1193`, share sheet).
- [ ] **Step 4:** Implement `GoJakeRepository.kt`, `AppContainer.kt`, `GoJakeApp.kt`, and unit test `OfflineSyncReattributionTest.kt` (Review Focus #5).
- [ ] **Step 5:** Run `./gradlew testDebugUnitTest compileDebugKotlin` and verify pass.
- [ ] **Step 6:** Commit data layer.

---

### Task 6: Nusantara Theme, Shared Components, Navigation & 7 Compose Screens

**Files:**
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/theme/Color.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/theme/Type.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/theme/Theme.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/components/RouteVectorCanvas.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/components/NetworkBanner.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/components/RouteDeviationDialog.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/components/StateViews.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/screens/LoginScreen.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/screens/HomeScreen.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/screens/BookingScreen.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/screens/ActiveTripScreen.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/screens/LiveGuardianScreen.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/screens/OfflineModeScreen.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/screens/ProfileScreen.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/ui/navigation/AppNavGraph.kt`
- Create: `app/src/main/java/com/nusantara/gojekclone/MainActivity.kt`

**Interfaces:**
- Consumes: `AppContainer` and `GoJakeRepository`.
- Produces: complete 7-screen Compose UI with WCAG AA Nusantara tokens, 3-tab bottom navigation (`Beranda`, `Offline`, `Profil`), public deep link routing for `gojekclone://guardian/{shareToken}`, and runtime permission launchers (`ACCESS_FINE_LOCATION`, `RECORD_AUDIO`).

- [ ] **Step 1:** Implement Nusantara theme (`Color.kt`, `Type.kt`, `Theme.kt`) with WCAG AA verified color roles and shared components (`RouteVectorCanvas`, `NetworkBanner`, `RouteDeviationDialog`, `StateViews`).
- [ ] **Step 2:** Implement `LoginScreen`, `HomeScreen`, `BookingScreen`, `ProfileScreen`.
- [ ] **Step 3:** Implement `ActiveTripScreen` (live GPS/simulation, 10s deviation countdown modal, GoSafe SOS + 10s bounded audio capture + stop-early button, `tel:1193` dial, Guardian share sheet), `LiveGuardianScreen`, and `OfflineModeScreen`.
- [ ] **Step 4:** Implement `AppNavGraph.kt` (auth guard + 3-tab bottom bar + deep links) and `MainActivity.kt`.
- [ ] **Step 5:** Run `./gradlew compileDebugKotlin` and verify zero errors.
- [ ] **Step 6:** Commit UI layer.

---

### Task 7: Final Build, Unit Tests, Antislop Delivery Gate & Verification

- [ ] **Step 1:** Run `./gradlew testDebugUnitTest assembleDebug` and verify exit 0 and `app/build/outputs/apk/debug/app-debug.apk` exists.
- [ ] **Step 2:** Run Antislop Delivery Gate verification (grep zero em dashes in `app/src/`, verify zero unimplemented click handlers/TODO placeholders, verify zero Next.js/Expo remnants, verify contrast ratios & manifest deep link).
- [ ] **Step 3:** Commit any final polish fixes and report complete evidence.
