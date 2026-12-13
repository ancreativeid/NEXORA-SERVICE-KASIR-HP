# NEXORA DIGITAL – SERVICE & KASIR HP

Aplikasi Android untuk usaha servis HP dan penjualan sparepart/aksesori. Dirancang dengan penyimpanan lokal SQLite agar operasional utama dapat berjalan offline.

## Status pengembangan
Repository ini TERPISAH dari NEXORA-KASIR-UMKM-STARTER. Fondasi Android dan komponen UI/SQLite NEXORA digunakan sebagai titik awal. Modul servis HP, dashboard servis, database pelanggan/perangkat, status pengerjaan, pembayaran, garansi, laporan, dan ekspor akan dikembangkan khusus di repository ini.

## Prinsip proyek
- Repository sumber bersifat private.
- Data operasional disimpan lokal menggunakan SQLite.
- Fitur servis dan penjualan sparepart/aksesori berada dalam satu aplikasi.
- Konfigurasi lisensi dan backend akan dibuat terpisah; tidak menggunakan Worker atau kredensial aplikasi Kasir UMKM.
- Repository NEXORA-KASIR-UMKM-STARTER tidak diubah.

## Tahap
1. Pemindahan fondasi Android.
2. Identitas aplikasi dan konfigurasi build terpisah.
3. Dashboard khusus servis HP.
4. Modul pelanggan, perangkat, pesanan servis, diagnosa, sparepart, pembayaran, dan garansi.
5. Pengujian build dan alur data offline.
