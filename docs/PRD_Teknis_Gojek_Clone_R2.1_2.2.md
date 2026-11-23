# Product Requirements Document (PRD)
## Pengembangan Teknis Aplikasi Gojek Clone (Release 2.1–2.2)

- **Versi Dokumen:** 1.0
- **Target Pembaca:** Engineering Team (Mobile, Backend, Data, QA, DevOps/SRE, Security) & AI Coding Assistants
- **Pasangan Dokumen:** `PRD_Gojek_Clone_Stitch_Design.md` (Acuan Desain UI/UX 12 Layar `SCR-01`–`SCR-12`) & `nusantara_urban_mobility/DESIGN.md`
- **Referensi Sumber:** Dokumen Analisis Project Life Cycle & Perancangan Fitur Baru Sistem Informasi Transportasi Gojek (Bab 7, Bab 8 UML Fitur Baru, Bab 9 Scope & Time Management)

---

## 1. Ringkasan Eksekutif dan Ruang Lingkup Pengembangan

PRD ini menetapkan spesifikasi teknis, arsitektur microservices, skema basis data, kontrak API, aturan bisnis, serta kriteria pengujian untuk membangun lima fitur baru aplikasi Gojek Clone pada siklus **Release 2.1–2.2** dengan total baseline **380 Story Points** dalam **16 minggu** (8 Sprint × 2 minggu).

| Aspek | Rincian |
| :--- | :--- |
| **Release 2.1 (Sprint 1–5, Minggu 1–10, 255 SP)** | `FR-13` GoSafe SOS & Live Guardian (85 SP), `FR-14` GoBareng Smart Carpool (110 SP), `FR-17` Mode Sinyal Lemah & SMS Fallback (60 SP) |
| **Release 2.2 (Sprint 6–8, Minggu 11–16, 125 SP)** | `FR-15` GoCommute Langganan & Multi-Stop (75 SP), `FR-16` GoGreen Eco-Route & Carbon Tracker (50 SP) |
| **Dalam Lingkup (In-Scope)** | Implementasi 12 layar UI (`SCR-01`–`SCR-12`), 5 layanan backend baru/perluasan, skema database 9 entitas UML, enkripsi audio AES-256, integrasi SMS Gateway & Maps/EV API, CI/CD, dan `UAT-15` s.d. `UAT-19` |
| **Di Luar Lingkup (Out-of-Scope)** | Pengadaan perangkat keras kendaraan listrik (EV) atau stasiun pengisian daya, perubahan arsitektur inti GoPay/Akun Release 2.0, carpool untuk layanan pengiriman barang (GoSend/GoFood) |

---

## 2. Arsitektur Sistem dan Tech Stack

Pengembangan menerapkan arsitektur event-driven microservices dengan database per service, API Gateway, serta kontrol rilis menggunakan feature flags dan canary release (selaras ADR-01 s.d. ADR-04).

| Layer / Layanan | Teknologi Rekomendasi | Tanggung Jawab Utama | Catatan Skalabilitas & Keamanan |
| :--- | :--- | :--- | :--- |
| **Mobile Client (Pelanggan & Driver)** | Flutter / React Native / Next.js Mobile Web, SQLite/MMKV untuk antrean lokal | Render 12 layar (`SCR-01`–`SCR-12`), deteksi latensi jaringan otomatis, perekaman audio lokal terenkripsi, antrean offline | Android 8+ & iOS 15+; crash-free sessions ≥ 99,5% |
| **Offline Sync Gateway (Perluasan API Gateway)** | Envoy / Kong + Protobuf/gzip + SMS Gateway Failover | Kompresi payload < 50 KB, validasi `Idempotency-Key` anti-duplikasi, pemicu SMS fallback saat klien offline | Rate limiting per pengguna; mendukung jaringan 2G/3G tidak stabil |
| **Safety Service (Baru — FR-13)** | Go + Apache Kafka + PostgreSQL + Encrypted Object Storage (S3/GCS) | Pemicu SOS 1-ketuk, deteksi deviasi rute > 1 km / berhenti > 5 menit, tautan Live Guardian, penyimpanan hash audio | Antrean prioritas tertinggi (SLA < 3 detik); enkripsi AES-256 & auto-delete 30 hari (UU PDP) |
| **Carpool Matching Engine (Perluasan — FR-14)** | Go + Redis Geo + Graph Routing + Maps API | Pencocokan koridor rute searah 2–3 penumpang, batas tambahan ETA ≤ 10 menit, kalkulasi diskon 30%–40% | Auto-scaling independen pada jam sibuk agar tidak membebani antrean matching reguler |
| **Subscription Service (Baru — FR-15)** | Kotlin (Spring Boot) + PostgreSQL + Distributed Cron (Redis Lock) | Manajemen paket langganan komuter, penjadwalan order otomatis, kunci tarif tetap (anti-surge cap), 1–3 titik singgah, prioritas driver favorit | Distributed lock mencegah pemicuan order ganda pada cron |
| **Eco-Analytics Service (Baru — FR-16)** | Python (FastAPI) + Kafka Event Consumer + PostgreSQL | Menghitung estimasi penghematan CO₂ dari perjalanan EV/Carpool, mengkreditkan Eco-Points, mengelola katalog tukar voucher/donasi | Pemrosesan asinkron pasca-order selesai (nol dampak pada latensi pemesanan) |

---

## 3. Desain Skema Basis Data (Selaras Class Diagram Bab 8.5)

Seluruh 9 kelas domain pada Class Diagram dipetakan ke tabel basis data berikut (tersedia sebagai migrasi PostgreSQL/PostGIS di `db/schema.postgres.sql` dan runtime SQLite di `src/lib/db.ts`):

| Tabel / Entitas | Service Pemilik | Kolom Kunci dan Tipe Data | Indeks & Aturan Integritas |
| :--- | :--- | :--- | :--- |
| `safety_alerts` | Safety Service | `alert_id` (UUID PK), `trip_id` (UUID FK), `trigger_type` (ENUM: `SOS`, `DEV`, `STOP`), `live_share_url` (TEXT), `encrypted_audio_hash` (VARCHAR 128), `status` (ENUM: `OPEN`, `RESOLVED`), `created_at` (TIMESTAMPTZ) | Index pada `(trip_id, status)`; TTL retensi objek audio 30 hari |
| `emergency_contacts` | Safety Service | `contact_id` (UUID PK), `user_id` (UUID), `name` (VARCHAR 100), `phone` (VARCHAR 20), `is_verified` (BOOLEAN) | Maksimal 3 baris aktif per `user_id` (enforced di aplikasi & DB) |
| `offline_order_queues` | Offline Sync Gateway | `queue_id` (UUID PK), `user_id` (UUID), `idempotency_token` (VARCHAR 64 UNIQUE), `compressed_payload` (BYTEA), `fallback_channel` (ENUM: `DATA`, `SMS`), `sync_state` (ENUM: `PEND`, `SYNCED`, `FAILED`), `created_at` (TIMESTAMPTZ) | Unique index pada `idempotency_token` untuk menjamin anti-duplikasi |
| `carpool_pools` | Carpool Matching | `pool_id` (UUID PK), `driver_id` (UUID), `corridor_polyline` (GEOGRAPHY LINESTRING), `max_seats` (SMALLINT CHECK 2..3), `max_detour_min` (SMALLINT DEFAULT 10), `status` (VARCHAR 20) | GiST spatial index pada `corridor_polyline` (PostGIS) |
| `carpool_bookings` | Carpool Matching | `booking_id` (UUID PK), `pool_id` (UUID FK), `passenger_id` (UUID), `discount_pct` (NUMERIC 4,2 CHECK 30..40), `split_fare` (NUMERIC 12,2), `pickup_seq` (SMALLINT) | Composite index pada `(pool_id, pickup_seq)` |
| `commute_subscriptions` | Subscription Service | `sub_id` (UUID PK), `user_id` (UUID), `schedule_cron` (VARCHAR 50), `fixed_fare_cap` (NUMERIC 12,2), `preferred_driver_id` (UUID NULL), `valid_until` (DATE), `status` (ENUM: `ACTIVE`, `PAUSED`, `EXPIRED`) | Index pada `(status, valid_until)` untuk eksekusi cron batch |
| `multi_stop_waypoints` | Subscription Service | `stop_id` (UUID PK), `sub_id` (UUID FK), `sequence_order` (SMALLINT CHECK 1..3), `lat` (DOUBLE), `lng` (DOUBLE), `address_label` (TEXT), `wait_limit_sec` (INT DEFAULT 300) | Unique constraint pada `(sub_id, sequence_order)` |
| `eco_trip_records` | Eco-Analytics | `record_id` (UUID PK), `trip_id` (UUID UNIQUE), `user_id` (UUID), `vehicle_power` (ENUM: `EV`, `CARPOOL`), `distance_km` (NUMERIC 8,2), `co2_saved_gram` (NUMERIC 10,2), `points_earned` (INT), `created_at` (TIMESTAMPTZ) | Unique index pada `trip_id` agar poin tidak dikreditkan dua kali |
| `eco_point_wallets` | Eco-Analytics | `wallet_id` (UUID PK), `user_id` (UUID UNIQUE), `point_balance` (INT CHECK >= 0), `total_co2_kg` (NUMERIC 10,3), `updated_at` (TIMESTAMPTZ) | Optimistic locking (`version INT`) saat penukaran poin |

---

## 4. Kontrak API dan Alur Event

### 4.1 Endpoint REST / gRPC Utama

| Method & Endpoint | Service | Header / Parameter Kunci | Response Kunci & SLA |
| :--- | :--- | :--- | :--- |
| `POST /v2/orders/offline-sync` | Offline Sync Gateway | `Idempotency-Key`, `Accept-Encoding: gzip`, payload ringkas (< 50 KB) | `202 Accepted` / `200 OK` `{ queueId, orderId, syncState, smsFallbackTriggered }` — SLA p95 < 500 ms |
| `POST /v2/carpool/match` | Carpool Matching | `{ origin, destination, passengerCount, isEVOnly }` | `{ poolId, regularFare, splitFare, discountPct, estimatedDetourMin, seatsFilled }` — SLA < 30 dtk |
| `POST /v2/commute/subscriptions` | Subscription Service | `{ scheduleCron, fixedFareCap, waypoints[1..3], preferredDriverId, validUntil }` | `201 Created` `{ subId, nextScheduledRun, status }` — SLA p95 < 400 ms |
| `PATCH /v2/commute/subscriptions/{subId}` | Subscription Service | `{ status: "PAUSED" \| "ACTIVE", preferredDriverId }` | `200 OK` `{ subId, status }` |
| `POST /v2/safety/alerts/sos` | Safety Service | `{ tripId, triggerType, currentLat, currentLng, audioCipherHash }` | `201 Created` `{ alertId, liveShareUrl, satgasTicketId, contactsNotified }` — SLA < 3 dtk |
| `GET /v2/safety/guardian/{shareToken}` | Safety Service | Token publik berbatas waktu sesi perjalanan | `{ liveCoords, driverName, vehiclePlate, routeStatus, satgasStatus }` |
| `GET /v2/eco/wallet` | Eco-Analytics | Bearer Auth (`userId`) | `{ pointBalance, totalCo2Kg, weeklyTrend[], recentRecords[] }` |
| `POST /v2/eco/wallet/redeem` | Eco-Analytics | `Idempotency-Key`, `{ rewardId, pointsRequired }` | `200 OK` `{ voucherCode, remainingPoints }` |

### 4.2 Topik Event Asinkron (Kafka)

| Nama Topik | Producer | Consumer | Payload Inti |
| :--- | :--- | :--- | :--- |
| `trip.telemetry.gps` | Location Service | Safety Service | `tripId, lat, lng, speed, expectedPolylineId, timestamp` |
| `safety.sos.triggered` | Safety Service | Satgas Dashboard, Notification Service | `alertId, tripId, triggerType, liveShareUrl, contacts[]` |
| `trip.completed.v2` | Order Service | Eco-Analytics Service, Carpool Engine | `tripId, userId, distanceKm, isEV, isCarpool, finalFare` |
| `order.offline.fallback` | Offline Sync Gateway | SMS Gateway Adapter | `queueId, phone, driverName, vehiclePlate, etaMinutes` |

---

## 5. Spesifikasi Fungsional, Aturan Bisnis, dan Acceptance Criteria

### 5.1 FR-13: GoSafe SOS & Live Guardian Tracking (85 SP — Release 2.1)
- Pengguna dapat menyimpan 1–3 kontak darurat terverifikasi (`emergency_contacts`).
- Deteksi anomali otomatis aktif selama status perjalanan `ON_TRIP`: memicu modal konfirmasi jika jarak dari rute rencana > 1 km atau kendaraan berhenti di luar titik macet > 5 menit.
- Jika pengguna menekan tombol SOS atau tidak merespons hitung mundur 10 detik, sistem mengirim tautan Live Guardian, memulai unggahan potongan audio terenkripsi AES-256, dan membuat tiket prioritas tinggi di Satgas (< 5 detik).

### 5.2 FR-14: GoBareng — Smart Ride-Sharing / Carpool (110 SP — Release 2.1)
- Maksimal 3 penumpang dalam satu `CarpoolPool`; tambahan waktu tempuh (detour) tidak boleh melebihi 10 menit.
- Rentang potongan tarif 30%–40% dari estimasi tarif GoCar reguler; apabila tidak ditemukan kecocokan koridor dalam 45 detik, sistem menawarkan perpindahan cepat ke GoCar reguler.
- Identitas pribadi (nama lengkap, nomor telepon) antar-penumpang tidak ditampilkan pada aplikasi pelanggan.

### 5.3 FR-15: GoCommute — Langganan Komuter & Multi-Stop (75 SP — Release 2.2)
- Paket langganan mendukung jadwal rutin (`schedule_cron`) dengan batas tarif terkunci (anti-surge cap) selama periode langganan aktif.
- Setiap pesanan mendukung 1 hingga 3 titik singgah (`multi_stop_waypoints`) dengan batas tunggu per titik 5 menit (`wait_limit_sec = 300`).
- Jika opsi Prioritaskan Driver Favorit aktif, sistem memberi jendela penawaran eksklusif 10 detik pertama kepada driver ber-rating 5.0 yang tersedia dalam radius 3 km sebelum jatuh ke antrean reguler.

### 5.4 FR-16: GoGreen Eco-Route & Carbon Tracker (50 SP — Release 2.2)
- Saat toggle Filter Armada EV aktif, query pencocokan hanya menyertakan driver dengan `vehicleType = EV`.
- Perhitungan estimasi penghematan emisi CO₂ (`distanceKm × emissionFactorGramPerKm`) diproses secara asinkron melalui event `trip.completed.v2`.
- Penukaran Eco-Points wajib bersifat atomik (menggunakan optimistic locking dan `Idempotency-Key`) agar saldo poin tidak pernah negatif.

### 5.5 FR-17: Mode Sinyal Lemah & Offline Fallback Booking (60 SP — Release 2.1)
- Klien memantau latensi ping/tipe jaringan; jika latensi > 1.500 ms selama 3 detik atau terdeteksi 2G/EDGE, banner pengalihan ke Mode Ringan muncul.
- Ukuran respons API pada Mode Ringan wajib < 50 KB dengan menonaktifkan muatan vector map tiles.
- Setiap permintaan pemesanan menyertakan `idempotency_token` unik dari klien. Jika koneksi data terputus saat pengiriman, pesanan masuk ke `offline_order_queues` lokal dan dapat memicu pengiriman status driver via SMS Gateway.

---

## 6. Rencana Pengujian (UAT) dan KPI Keberhasilan

| ID UAT | Fitur | Skenario Uji Inti | Target KPI Pasca-Rilis (30–60 Hari) |
| :--- | :--- | :--- | :--- |
| `UAT-15` | GoSafe SOS & Live Guardian | Tekan SOS & simulasi deviasi rute > 1 km; cek alert Satgas < 5 dtk, link Guardian, dan enkripsi audio | Waktu respons awal Satgas < 30 dtk; skor rasa aman ≥ 4,7/5 |
| `UAT-16` | GoBareng (Carpool) | 2 order searah jam sibuk digabung 1 armada, diskon 30%–40%, tambahan ETA ≤ 10 mnt | Pembatalan jam sibuk turun ≥ 15%; match rate koridor ≥ 70% |
| `UAT-17` | GoCommute & Multi-Stop | Paket komuter harian 2 titik singgah + driver favorit; cek order otomatis & tarif tetap | Retention rate langganan bulanan ≥ 65% |
| `UAT-18` | GoGreen Eco-Route | Filter EV hanya cocokkan driver EV; cek penambahan CO₂ tersimpan & Eco-Points | Adopsi fitur EV / penukaran Eco-Points ≥ 20% di kota EV |
| `UAT-19` | Mode Sinyal Lemah | Simulasi jaringan 2G/putus-nyambung; cek payload < 50 KB, nol duplikasi order, SMS masuk | Kegagalan order akibat network timeout turun ≥ 40% |
