# Product Requirements Document (PRD)
## Pengembangan Aplikasi Mobile Gojek Clone (Android & iOS — Release 2.1–2.2)

- **Versi Dokumen:** 2.0 (Fokus Pengembangan Aplikasi Mobile)
- **Target Platform:** Mobile App — Android 8.0+ (API 26+) & iOS 15.0+
- **Stack Implementasi Terpilih:** React Native (Expo + TypeScript, Expo Router, Zustand, Expo SQLite, Expo Location, Expo AV, Expo Crypto, Expo SecureStore, NetInfo) + **Supabase** (PostgreSQL + PostGIS + Realtime + Storage + RLS)
- **Pasangan Dokumen:** `PRD_Gojek_Clone_Stitch_Design.md` (Desain UI/UX 12 Layar `SCR-01`–`SCR-12`) & `nusantara_urban_mobility/DESIGN.md`

---

## 1. Ringkasan Aplikasi Mobile dan Ruang Lingkup

| Rilis | Fitur Mobile yang Dibangun | Layar UI Terkait | Estimasi |
| :--- | :--- | :--- | :--- |
| **Release 2.1 (Sprint 1–5, Minggu 1–10)** | **FR-13** GoSafe SOS & Live Guardian, **FR-14** GoBareng (Carpool), **FR-17** Mode Sinyal Lemah & SMS Fallback | `SCR-01`–`SCR-07`, `SCR-12` | 255 SP |
| **Release 2.2 (Sprint 6–8, Minggu 11–16)** | **FR-15** GoCommute (Langganan & Multi-Stop), **FR-16** GoGreen Eco-Route & Carbon Tracker | `SCR-02`, `SCR-08`–`SCR-11` | 125 SP |

- **Dalam Lingkup:** Implementasi 12 layar interaktif (`SCR-01`–`SCR-12`), navigasi bawah 4 tab (*Beranda, GoCommute, GoGreen, Profil*), pelacakan GPS real-time & deteksi deviasi rute > 1 km / berhenti > 5 mnt, perekaman audio terenkripsi lokal AES-256, deteksi kualitas jaringan & antrean offline SQLite (`OfflineOrderQueue`), serta sinkronisasi ke **Supabase** (PostgreSQL + PostGIS + Realtime + Storage + RLS).
- **Di Luar Lingkup:** Pengadaan perangkat keras EV dan sistem inti GoPay (disimulasikan melalui saldo lokal/sandbox).

---

## 2. Arsitektur Aplikasi Mobile dan Tech Stack

| Komponen Mobile | Implementasi di `mobile/` | Fungsi Utama |
| :--- | :--- | :--- |
| Framework Mobile | **React Native (Expo + TypeScript)** | Single codebase Android 8+ & iOS 15+, UI 60 FPS (*Nusantara Urban Mobility* `#00AA13`, `#EE2737`, `#00A88F`, `#0081A0`, `#F59E0B`) |
| Arsitektur & State | Feature-First Clean Architecture + **Zustand** | Pemisahan UI, logika domain fitur (`src/features/*`), core services (`src/core/*`), dan repository Supabase |
| Navigasi | **Expo Router** (`app/(tabs)/*` + modal/stack screens) | Deep linking (`gojekclone://guardian/:token`) & Bottom Navigation 4 tab |
| Peta & Lokasi GPS | `expo-location` + SVG/Vector Interactive Route Map | Pelacakan GPS real-time, polyline koridor Carpool, titik Multi-Stop, kalkulasi deviasi rute > 1 km (Haversine point-to-segment) |
| Penyimpanan Offline | `expo-sqlite` + `@react-native-community/netinfo` | Antrean pesanan lokal (`offline_order_queues`), cache alamat favorit, deteksi sinyal lemah (> 1500 ms / 2G) |
| Audio & Enkripsi | `expo-av` + `expo-crypto` + `expo-secure-store` | Perekaman audio darurat GoSafe, enkripsi AES-256 & SHA-256 hash, hapus file sementara pasca unggah |
| Backend & Realtime | **Supabase** (`@supabase/supabase-js` + `supabase/migrations/`) | Auth OTP, 9 entitas UML PostgreSQL + PostGIS + RLS, Realtime channel Live Guardian, Storage bucket `gosafe-audio` terenkripsi |
| Notifikasi & SMS | Push Alerts + `expo-linking` (`sms:` / `tel:`) | Fallback konfirmasi driver via SMS zero-rate (3456) dan hotline Satgas 1193 |

---

## 3. Izin Perangkat Native (`mobile/app.json`)

| Fitur | Izin Android | Izin iOS (`Info.plist`) | Penanganan Jika Ditolak |
| :--- | :--- | :--- | :--- |
| Pelacakan & Deviasi Rute | `ACCESS_FINE_LOCATION`, `ACCESS_BACKGROUND_LOCATION`, `FOREGROUND_SERVICE_LOCATION` | `NSLocationWhenInUseUsageDescription`, `NSLocationAlwaysAndWhenInUseUsageDescription` | Dialog edukasi; izinkan input alamat manual |
| Rekaman Audio Darurat | `RECORD_AUDIO` | `NSMicrophoneUsageDescription` | SOS tetap mengirim GPS & tiket Satgas tanpa lampiran audio |
| Sinyal Lemah & SMS Fallback | `ACCESS_NETWORK_STATE`, `INTERNET` | Standar Network Framework | Mode Ringan tetap dapat diaktifkan manual dari Beranda |
| Notifikasi | `POST_NOTIFICATIONS` | `UNUserNotificationCenter` | Banner status in-app saat aplikasi terbuka |

---

## 4. Rencana Pengujian & Checklist Rilis Mobile
1. **Unit Test:** Cakupan penuh logika diskon GoBareng (30%–40%, detour ≤ 10 mnt), deteksi deviasi GPS (> 1 km / > 5 mnt), deduplikasi `OfflineOrderQueue` (< 50 KB), batas 3 kontak darurat, 1–3 titik Multi-Stop, dan perhitungan CO₂ + penukaran Eco-Points atomik.
2. **Keamanan Supabase:** RLS aktif di seluruh 9 tabel publik dengan `(select auth.uid())`, `TO authenticated`, `USING` + `WITH CHECK`, bucket Storage `gosafe-audio` privat dengan retensi 30 hari (UU PDP), dan nol kebocoran `service_role`.
3. **Verifikasi Build:** `tsc --noEmit` & `npm test` pada `mobile/` dan validasi skema `supabase/migrations/`.
