# NEXORA DIGITAL – SERVICE & KASIR HP

Aplikasi Android untuk usaha servis HP dan penjualan sparepart/aksesori. Dirancang dengan penyimpanan lokal SQLite agar operasional utama dapat berjalan offline.

## Identitas aplikasi
- Nama aplikasi: NEXORA DIGITAL – SERVICE & KASIR HP.
- Application ID: `id.nexoradigital.servicekasirhp`.
- Produk lisensi: `SERVICE` (terpisah dari produk KASIR UMKM STARTER).
- Format kode aktivasi yang ditampilkan: `NEXO-SERVICE-XXXX-YYYY` (contoh format, bukan kode aktif).
- Aktivasi membutuhkan internet; setelah aktivasi, penggunaan lokal dirancang tetap offline.

## Status lisensi — perlu penyelesaian backend
Aplikasi Android saat ini mengirim permintaan aktivasi ke:
`https://nexora-service-kasir-hp.ancreative-id.workers.dev/v1/license/activate`

Alamat tersebut masih menunggu deployment Cloudflare Worker khusus proyek ini. Belum ada kode lisensi aktif yang dapat digunakan sampai Worker dan penyimpanan lisensinya dibuat, dikonfigurasi, serta diuji. Jangan gunakan kode lisensi dari aplikasi KASIR UMKM STARTER.

## Pemisahan proyek
Repository ini TERPISAH dari `NEXORA-KASIR-UMKM-STARTER`. Repository Kasir UMKM tidak diubah. Backend lisensi, data aktivasi, dan pengaturan perangkat untuk aplikasi ini harus dibuat terpisah juga.

## Prinsip proyek
- Repository sumber bersifat private.
- Data operasional disimpan lokal menggunakan SQLite.
- Fitur servis dan penjualan sparepart/aksesori dikembangkan khusus di repository ini.
- Jangan menganggap build APK berhasil sebagai bukti aktivasi lisensi atau seluruh fitur telah diuji.
