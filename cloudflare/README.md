# Cloudflare Worker — Lisensi SERVICE & KASIR HP

Worker ini khusus untuk aplikasi NEXORA DIGITAL – SERVICE & KASIR HP. Jangan gunakan Worker Kasir UMKM Starter.

## Konfigurasi Cloudflare

1. Pastikan Worker bernama `nexora-service-kasir-hp` sudah terhubung ke KV namespace.
2. Binding KV:
   - Variable name: `LICENSES`
   - KV namespace: `NEXORA_SERVICE_LICENSES`
3. Pertahankan Worker secret yang sudah ada:
   - `ADMIN_API_SECRET` — kata sandi admin API.
4. Tambahkan satu Worker secret baru:
   - Name: `LICENSE_PRIVATE_KEY_PKCS8`
   - Value: seluruh isi file private key PKCS#8 yang diberikan terpisah kepada pemilik proyek.
   - Jangan unggah private key ke GitHub, APK, atau chat publik. Jangan mengganti key setelah lisensi pelanggan diterbitkan karena lisensi yang sudah terbit diverifikasi menggunakan public key pasangannya yang tertanam di APK.

## Deploy

1. Buka file `cloudflare/worker.js` di repository.
2. Salin seluruh isinya ke Worker Cloudflare `nexora-service-kasir-hp`.
3. Klik Save and Deploy.
4. Pastikan secret `ADMIN_API_SECRET`, `LICENSE_PRIVATE_KEY_PKCS8`, dan binding `LICENSES` masih terpasang.
5. Periksa `/health` dan buka `/admin` untuk halaman penerbitan lisensi.

## Cara menerbitkan lisensi

1. Buka `https://nexora-service-kasir-hp.ancreative-id.workers.dev/admin`.
2. Masukkan nilai secret `ADMIN_API_SECRET` pada kolom Admin API Secret.
3. Masukkan ID toko/nama toko.
4. Minta pelanggan membuka APK yang menampilkan layar Aktivasi Lisensi, lalu salin **ID Perangkat**.
5. Tempel ID Perangkat pelanggan ke halaman Admin, lalu tekan **Buat Kode Lisensi**.
6. Salin seluruh kode digital yang dihasilkan dan kirim ke pelanggan.
7. Pelanggan menempelkan seluruh kode tersebut ke kolom lisensi APK. Verifikasi dilakukan lokal/offline.

## Arsitektur lisensi

- Lisensi ditandatangani oleh Worker menggunakan RSA SHA-256.
- Private key hanya berada di Worker secret `LICENSE_PRIVATE_KEY_PKCS8`.
- APK hanya menyimpan public key untuk memverifikasi tanda tangan; tidak ada private key atau admin secret di APK.
- Payload lisensi memuat package SERVICE, store_id, device_id, permanent=true, license_id, dan waktu penerbitan.
- Lisensi terikat pada satu ID perangkat dan bersifat permanen.
- Aktivasi di APK tidak melakukan HTTP request dan tidak membutuhkan internet.
- Token lisensi yang sudah diverifikasi disimpan terenkripsi menggunakan Android Keystore.

## Pemindahan perangkat

Untuk perangkat pengganti, ambil ID Perangkat dari APK baru dan terbitkan lisensi baru melalui halaman Admin untuk ID perangkat tersebut. Catatan penting: karena lisensi offline bersifat permanen, lisensi lama tidak dapat dinonaktifkan dari jarak jauh pada perangkat lama yang tetap offline. Penggantian perangkat harus mengikuti kebijakan pemilik lisensi dan pelanggan.

## Catatan keamanan

- Jangan pernah menyimpan `ADMIN_API_SECRET` atau private key di APK atau repository.
- Jangan membagikan file private key. Simpan cadangan di tempat aman.
- Jika private key hilang, lisensi baru tidak dapat diterbitkan dengan pasangan public key yang tertanam di APK. Jika key harus diganti, APK baru dengan public key baru perlu dirilis; lisensi lama tetap hanya dapat diverifikasi oleh public key lama.
- Lisensi yang telah diterbitkan tetap dapat diverifikasi offline tanpa layanan Worker.
