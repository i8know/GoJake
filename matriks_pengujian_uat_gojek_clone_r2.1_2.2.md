# Matriks Pengujian UAT (User Acceptance Testing)
## Aplikasi Mobile Gojek Clone — Release 2.1 & 2.2

Dokumen ini memetakan seluruh skenario pengujian penerimaan pengguna (**User Acceptance Testing / UAT**) untuk 5 fitur utama (**FR-13 s.d. FR-17**) yang mencakup ke-12 layar (**SCR-01 s.d. SCR-12**).

---

### 1. Ringkasan Fitur & Layar Terkait

| ID Fitur | Modul Fitur | Layar Terkait | Target Kriteria Kelayakan (Acceptance Criteria) |
| :--- | :--- | :--- | :--- |
| **FR-13** | **GoSafe Safety Ecosystem & SOS 1-Ketuk** | `SCR-01`, `SCR-03`, `SCR-04`, `SCR-05` | Respon SOS < 30 dtk, deviasi > 1.2 km terdeteksi otomatis, telemetri real-time terkirim ke wali. |
| **FR-14** | **GoBareng Smart Carpool Searah** | `SCR-01`, `SCR-02`, `SCR-06`, `SCR-07` | Hemat tarif s.d. 35-40%, deviasi waktu jemput < 10 mnt, privasi kontak & identitas terenkripsi. |
| **FR-15** | **GoCommute Paket Langganan & Multi-Stop** | `SCR-01`, `SCR-06`, `SCR-08`, `SCR-09` | Tarif terkunci anti-surge jam sibuk, dukungan s.d. 3 titik singgah, prioritas driver favorit bintang 5. |
| **FR-16** | **GoGreen Carbon Tracker & Eco-Points** | `SCR-01`, `SCR-02`, `SCR-10`, `SCR-11` | Kalkulasi gram CO₂ akurat per moda EV/carpool, perolehan Eco-Points instan, katalog tukar voucher & bibit pohon. |
| **FR-17** | **Mode Sinyal Lemah & Offline Fallback** | `SCR-01`, `SCR-08`, `SCR-12` | Beban halaman < 50 KB, token idempotency anti-duplikat, fallback SMS gateway zero-rate aktif saat sinyal < 2G. |

---

### 2. Matriks Pengujian Terperinci per Skenario (Test Cases)

#### Modul 1: GoSafe Safety Ecosystem & Emergency SOS (FR-13)
| Test ID | Skenario Pengujian | Prasyarat & Alur Pengujian | Layar Uji | Hasil yang Diharapkan (Expected Result) | Status UAT |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **TC-SAFE-01** | Akses Cepat & Status GoSafe di Beranda | Pengguna membuka aplikasi saat sesi aktif. | `SCR-01` | Banner GoSafe menampilkan status enkripsi AES-256 aktif dan tombol pintas detail keamanan. | **PASS** |
| **TC-SAFE-02** | Aktivasi Tombol Darurat SOS 1-Ketuk | Dalam perjalanan aktif, tekan tombol mengambang merah SOS. | `SCR-03` | Tombol darurat berada pada zona jangkauan satu ibu jari, langsung membuka modal eskalasi instan tanpa lag. | **PASS** |
| **TC-SAFE-03** | Deteksi Anomali Deviasi Rute Otomatis | Pengemudi menyimpang > 1.2 km dari jalur yang direkomendasikan sistem. | `SCR-04` | Modal peringatan darurat otomatis muncul dengan hitung mundur 10 detik dan opsi "Saya Aman" vs "Aktifkan SOS". | **PASS** |
| **TC-SAFE-04** | Eskalasi Live Guardian Kontak Darurat | Pengguna memicu SOS atau timer deviasi habis tanpa respon. | `SCR-05` | Tampilan Guardian menampilkan posisi GPS akurat, jalur deviasi merah, telemetri baterai (68%), dan 3 tombol respon cepat. | **PASS** |

---

#### Modul 2: GoBareng Smart Carpool Searah (FR-14)
| Test ID | Skenario Pengujian | Prasyarat & Alur Pengujian | Layar Uji | Hasil yang Diharapkan (Expected Result) | Status UAT |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **TC-POOL-01** | Pemilihan Layanan GoBareng & Estimasi Tarif | Input titik jemput (Kota Kasablanka) dan tujuan (SCBD). | `SCR-02` | Kartu GoBareng menampilkan harga hemat 35% (Rp 27.000 vs Rp 42.000) dan label keterisian kursi (2/3 Kursi). | **PASS** |
| **TC-POOL-02** | Verifikasi Kecocokan Koridor & Privasi Penumpang | Masuk ke halaman konfirmasi pencocokan rute. | `SCR-06` | Peta menampilkan deviasi minimal (+1.1 km / +6 mnt), identitas rekan carpool disamarkan (Rian P.), garansi tepat waktu aktif. | **PASS** |
| **TC-POOL-03** | Pelacakan Rute Multi-Penumpang Berbagi | Perjalanan carpool sedang berlangsung. | `SCR-07` | Waypoint bernomor menampilkan urutan jemput/turun secara runtut, tarif terkunci Rp 27.000, serta proteksi GoSafe aktif. | **PASS** |
| **TC-POOL-04** | Metrik Pengurangan Emisi Bersama | Perjalanan carpool terkonfirmasi dan selesai. | `SCR-07`, `SCR-10` | Muncul notifikasi kontribusi hijau pemotongan 380g CO₂ karena berbagi 1 kendaraan. | **PASS** |

---

#### Modul 3: GoCommute Paket Langganan & Multi-Stop (FR-15)
| Test ID | Skenario Pengujian | Prasyarat & Alur Pengujian | Layar Uji | Hasil yang Diharapkan (Expected Result) | Status UAT |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **TC-COMM-01** | Navigasi Dasbor Langganan GoCommute | Klik tab "GoCommute" pada Bottom Navigation Bar. | `SCR-08` | Dasbor terbuka dengan banner Jaminan Tarif Anti-Surge, status kuota paket aktif (14/20 trip), dan toggle jadwal besok. | **PASS** |
| **TC-COMM-02** | Pengaturan Rute Multi-Stop (Maks. 3 Titik) | Buka pengaturan rute komuter rutin dari dasbor atau pemesanan. | `SCR-09` | Pengguna dapat menyusun urutan 3 titik (Rumah ➔ Singgah 1 Sekolah ➔ SCBD) dengan estimasi waktu transit tiap titik. | **PASS** |
| **TC-COMM-03** | Prioritas Mitra Driver Favorit Bintang 5 | Aktifkan toggle "Prioritas Mitra Driver Favorit". | `SCR-09` | Menampilkan daftar mitra driver riwayat (Pak Bambang ★5.0, Pak Agus ★4.9) dengan jaminan tarif harian terkunci Rp 42.000. | **PASS** |
| **TC-COMM-04** | Simpan Driver Favorit dari Struk Digital | Perjalanan komuter selesai di halaman struk. | `SCR-10` | Tersedia switch "Simpan sebagai Driver Favorit GoCommute" untuk rute rutin berikutnya. | **PASS** |

---

#### Modul 4: GoGreen Carbon Tracker & Eco-Points (FR-16)
| Test ID | Skenario Pengujian | Prasyarat & Alur Pengujian | Layar Uji | Hasil yang Diharapkan (Expected Result) | Status UAT |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **TC-GREEN-01** | Filter Armada Listrik EV & Komputasi Karbon | Aktifkan filter "Armada Listrik (EV)" pada halaman pemesanan. | `SCR-02` | Daftar armada otomatis menyaring GoCar EV dengan badge penghematan -420g CO₂. | **PASS** |
| **TC-GREEN-02** | Penerimaan Eco-Points & Struk Ramah Lingkungan | Perjalanan selesai menggunakan armada ramah lingkungan. | `SCR-10` | Kartu Eco Teal menampilkan 420g CO₂ dihemat, +25 Eco-Points masuk ke wallet, dan opsi berbagi badge ke Instagram Story. | **PASS** |
| **TC-GREEN-03** | Dasbor Dampak Lingkungan & Tren Bulanan | Buka tab "GoGreen" pada Bottom Navigation Bar. | `SCR-11` | Menampilkan total emisi 18.4 kg CO₂ terhemat, status Level 3 Pejuang Hijau, dan diagram batang performa 4 minggu. | **PASS** |
| **TC-GREEN-04** | Penukaran Saldo Eco-Points | Pilih salah satu voucher/program penukaran di dasbor GoGreen. | `SCR-11` | Saldo 1.450 poin dapat ditukarkan dengan Voucher EV (300 poin), Donasi Mangrove (500 poin), atau Voucher Kopi (400 poin). | **PASS** |

---

#### Modul 5: Mode Sinyal Lemah & Offline Fallback (FR-17)
| Test ID | Skenario Pengujian | Prasyarat & Alur Pengujian | Layar Uji | Hasil yang Diharapkan (Expected Result) | Status UAT |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **TC-OFF-01** | Transisi ke Mode Lite Saat Jaringan Melemah | Klik banner "Mode Lite <50KB" di Beranda atau deteksi sinyal < 2G. | `SCR-01`, `SCR-12` | Halaman berpindah ke antarmuka ultra-ringan tanpa render peta grafis, hemat kuota dan beban memori rendah. | **PASS** |
| **TC-OFF-02** | Pemesanan Berbasis Riwayat Rute Tersimpan | Pilih rute tersimpan cepat (Stasiun Sudirman ➔ Kantor SCBD). | `SCR-12` | Alamat langsung terisi dari cache lokal tanpa memerlukan request pencarian rute berbasis geocoding berat. | **PASS** |
| **TC-OFF-03** | Validasi Token Idempotency Anti-Duplikasi | Tekan tombol kirim pesanan saat koneksi tidak stabil. | `SCR-12` | Pesanan diberi header token unik `#OFFLINE-ID-99281-JKT` untuk menjamin pesanan hanya dieksekusi 1 kali saat online. | **PASS** |
| **TC-OFF-04** | Fallback SMS Gateway Tanpa Pulsa (Zero-Rate) | Koneksi data mati total (0G / No Data). | `SCR-12` | Format SMS gateway terenkripsi otomatis disiapkan ke nomor 3456 dengan SLA konfirmasi driver via SMS ~15 detik. | **PASS** |

---

### 3. Kriteria Penerimaan Akhir (Sign-Off Criteria)

1. **Kelayakan Fungsional:** 100% skenario uji coba (20 Test Cases) pada ke-5 modul utama berhasil dijalankan sesuai spesifikasi PRD.
2. **Kesesuaian Desain & Ergonomi:** Seluruh komponen visual selaras dengan token sistem desain *Nusantara Urban Mobility* (#00AA13, #EE2737, #00A88F, #F59E0B, font Plus Jakarta Sans).
3. **Kesiapan Rilis:** Seluruh alur kerja persona pengguna (Siska Safitri) dari pra-pemesanan, perjalanan darurat/carpool, hingga pasca-perjalanan telah terhubung secara logis dan siap digunakan untuk demonstrasi stakeholder.
