# Cloudflare Worker — NEXORA SERVICE & KASIR HP

Worker ini melayani aktivasi lisensi aplikasi SERVICE dan formulir pembelian/pengiriman email. Proyek ini terpisah dari NEXORA KASIR UMKM STARTER.

## Resource yang dipakai
- Worker: `nexora-service-kasir-hp`
- KV binding: `LICENSES` (namespace yang sudah dipakai sistem lisensi)
- Data pesanan memakai prefix KV `order:`; data lisensi tetap memakai prefix `license:`. Jangan menghapus namespace atau mengganti ID yang sudah terpasang.

## URL
- Form pelanggan: `/order`
- Panel admin pesanan: `/admin/orders`
- Panduan pelanggan: `/panduan`
- Health check: `/health`

## Cloudflare Variables dan Secrets
Pertahankan secret yang sudah ada:
- `ADMIN_API_SECRET` — rahasia admin yang sudah dipakai panel lisensi.
- `GMAIL_SCRIPT_URL` — URL Google Apps Script Web App berakhiran /exec.
- `GMAIL_WEBHOOK_SECRET` — rahasia webhook Gmail yang sama dengan Script Property `NEXORA_MAILER_SECRET`.

Tambahkan/atur:
- Variable `OWNER_EMAIL` = `ancreative.id@gmail.com` (alamat notifikasi admin yang sebelumnya dipakai).
- Variable `SERVICE_APK_URL` = URL publik unduhan APK SERVICE release yang sudah diterbitkan.
- Variable `SERVICE_GUIDE_URL` = `https://nexora-service-kasir-hp.ancreative-id.workers.dev/panduan`.

Jangan masukkan secret ke source code, GitHub file, APK, atau chat. Jangan menghapus/mengganti GMAIL_SCRIPT_URL maupun GMAIL_WEBHOOK_SECRET dari Worker lama.

## Deploy
Dari root repository:
```bash
npx wrangler deploy --config cloudflare/wrangler.toml
```
Pastikan Wrangler memakai akun Cloudflare yang benar dan API token memiliki izin deploy Worker.

## Alur pembelian
1. Pelanggan membuka `/order` dan mengisi data.
2. Pesanan tersimpan di KV dengan status `pending_payment`.
3. Admin menerima notifikasi email jika integrasi Gmail aktif.
4. Admin membuka `/admin/orders`, memasukkan `ADMIN_API_SECRET`, dan memeriksa bukti pembayaran secara manual.
5. Hanya setelah pembayaran benar-benar diterima, admin menekan verifikasi/penerbitan.
6. Sistem menerbitkan kode lisensi SERVICE permanen untuk satu perangkat.
7. Sistem mengirim email ke pelanggan berisi kode aktivasi, URL APK, dan panduan.
8. Jika email gagal, panel menampilkan kode yang sama dan tombol kirim ulang. Pengiriman ulang tidak membuat lisensi baru.

## Harga
- Launching: Rp179.000.
- Harga normal: Rp279.000.
- Harga yang tampil pada form saat ini adalah harga launching.

## Penting sebelum penjualan dibuka
- Isi `SERVICE_APK_URL` dengan URL unduhan APK yang benar-benar publik dan dapat diakses pelanggan. Jangan gunakan URL artifact Actions privat/yang memerlukan login.
- Pastikan Google Apps Script Mailer sudah di-deploy sebagai Web App dan Script Property `NEXORA_MAILER_SECRET` masih cocok dengan `GMAIL_WEBHOOK_SECRET`.
- Pastikan `OWNER_EMAIL` benar dan Gmail Mailer dapat mengirim.
- Deploy Worker, lalu uji `/health`, `/order`, `/admin/orders`, notifikasi email admin, verifikasi pembayaran, dan email pelanggan.
- Uji dengan order dan alamat email milik sendiri terlebih dahulu. Jangan menjual atau mengirim kode ke pelanggan sampai email APK/panduan benar-benar teruji.

## Keamanan dan batasan
- Jangan pernah menerbitkan lisensi sebelum pembayaran diverifikasi.
- Lisensi permanen, sekali bayar, satu perangkat.
- Aktivasi pertama membutuhkan internet; setelah aktif, aplikasi dapat digunakan offline.
- Pesanan dan lisensi menggunakan prefix terpisah pada KV yang sama. Pertahankan namespace KV tersebut.
