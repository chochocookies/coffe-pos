# CoffeePOS - Cafe Management System

Aplikasi kasir & manajemen cafe berbasis Java Swing (NetBeans 8.2, Java 8).

## Arsitektur

Single-window: `DashboardForm` adalah satu-satunya jendela utama (sidebar +
area konten). Semua menu (Master Data, Transaksi, Laporan, Pengaturan)
tampil dengan mengganti isi area konten -- **tidak ada popup/jendela baru**
untuk navigasi. Satu-satunya jendela terpisah adalah `PembayaranDialog`
(modal, untuk menyelesaikan satu transaksi).

```
config/     - koneksi database, tema (FlatLaf + AppTheme)
controller/ - penghubung view <-> model
dao/        - akses database (JDBC murni)
entity/     - model data
model/      - business logic
component/  - komponen UI reusable (IconPainter, StatCard, StatusBadge,
              DatePickerField, RoundedPanel, PanelHeader)
utils/      - helper (AppConstants, UIStyler, DateHelper, dst)
view/
  auth/       - Login/Register/ForgotPassword (dibuat via GUI Builder Matisse,
                punya pasangan .form yang sinkron)
  splash/     - Splash screen (juga via Matisse)
  dashboard/  - Shell utama + halaman Dashboard
  master/     - Produk (galeri kartu+foto), Kategori, Pegawai, Customer,
                Meja (denah visual)
  transaksi/  - Order (cari produk + keranjang), Riwayat Penjualan, dialog
                Pembayaran
  laporan/    - 4 laporan dengan preview tabel di layar + ekspor PDF
  setting/    - Pengaturan cafe
```

## Soal file .form

Form di `view/auth/` dan `view/splash/` dibuat lewat NetBeans GUI Builder
(Matisse) dan punya pasangan `.form` yang sinkron -- bisa dibuka lewat tab
Design tanpa error.

Form-form LAIN (`master/`, `transaksi/`, `laporan/`, `setting/`,
`dashboard/`) ditulis manual di tab Source. Ini bukan kelalaian: beberapa
di antaranya (misalnya form Master Data) memakai satu class dasar yang
dipakai ulang untuk 5 layar berbeda dengan field yang dibentuk saat
runtime -- pola seperti ini secara fundamental tidak bisa direpresentasikan
GUI Builder drag-and-drop, yang hanya memahami komponen statis satu per
satu. Memaksakan pasangan `.form` untuk form semacam ini akan menghasilkan
file yang di atas kertas "ada" tapi tidak benar-benar sinkron dengan
kodenya -- dan berisiko rusak/salah timpa kalau tab Design dibuka lalu
disimpan.

Kalau Design View dibutuhkan untuk form-form ini, jalan yang benar adalah
menulis ulang jadi komponen statis per-form terlebih dahulu (bukan sekadar
menambahkan file .form) -- ini pekerjaan tersendiri yang cukup besar,
belum dikerjakan di iterasi ini.

## Setup

Lihat `SETUP_NOTES.txt` untuk daftar library yang perlu ditambahkan
(mysql-connector, flatlaf, openpdf) dan cara importnya.

## Kredensial demo

Lihat halaman Login untuk akun demo yang tersedia setelah `sql/coffee_pos.sql`
di-import.
