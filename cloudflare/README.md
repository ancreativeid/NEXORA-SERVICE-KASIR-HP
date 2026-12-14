# Cloudflare Worker — NEXORA SERVICE & KASIR HP

Worker ini khusus untuk aplikasi NEXORA DIGITAL SERVICE & KASIR HP. Proses lisensi mengikuti pola NEXORA KASIR UMKM STARTER: kode pendek, aktivasi online, token perangkat disimpan aman di aplikasi, lalu aplikasi dapat dipakai offline.

## Pengaturan Cloudflare

Pertahankan konfigurasi yang sudah ada:
- Worker: `nexora-service-kasir-hp`
- KV binding variable: `LICENSES`
- KV namespace: `NEXORA_SERVICE_LICENSES`
- Worker secret: `ADMIN_API_SECRET`

Tidak diperlukan private key atau secret tanda tangan lisensi. Jangan menambahkan secret `LICENSE_PRIVATE_KEY_PKCS8`.

## Deploy Worker

Salin seluruh isi `cloudflare/worker.js` ke Cloudflare Worker `nexora-service-kasir-hp`, lalu klik Save and Deploy. Pastikan binding `LICENSES` dan secret `ADMIN_API_SECRET` tetap terpasang.

Tes endpoint:
- `GET /health`
- Halaman Admin: `GET /admin/license-tool`

## Terbitkan kode lisensi

1. Buka `https://nexora-service-kasir-hp.ancreative-id.workers.dev/admin/license-tool`.
2. Masukkan nilai secret `ADMIN_API_SECRET`.
3. Masukkan ID/Nama Toko.
4. Klik Buat Kode Otomatis. Format kode: `NEXO-SERVICE-XXXX-YYYY`.
5. Klik Terbitkan Lisensi SERVICE.
6. Simpan dan kirim kode yang ditampilkan kepada pelanggan. Server menyimpan hash kode, sehingga kode asli tidak dapat ditampilkan ulang.

## Aktivasi pelanggan

1. Pelanggan membuka APK dan memasukkan kode `NEXO-SERVICE-XXXX-YYYY`.
2. APK mengirim kode dan ID perangkat ke `POST /v1/license/activate` melalui internet.
3. Worker memvalidasi lisensi, mengikat kode pada satu perangkat, dan mengembalikan device token.
4. APK menyimpan token terenkripsi menggunakan Android Keystore.
5. Setelah aktivasi berhasil, fitur aplikasi berjalan offline; internet hanya dibutuhkan untuk proses aktivasi awal.

## Pindah perangkat

Buka halaman Admin Lisensi, masukkan secret dan kode lisensi, lalu pilih Reset Ikatan Perangkat. Setelah berhasil, kode dapat diaktivasi kembali pada satu perangkat pengganti. Reset harus dilakukan admin sebelum pelanggan mengaktifkan perangkat baru.

## Keamanan dan ketentuan

- Lisensi permanen, sekali bayar, satu perangkat aktif.
- Jangan menaruh `ADMIN_API_SECRET` di APK atau repository.
- Kode lisensi asli hanya ditampilkan saat diterbitkan; simpan catatan penjualan dan kode pelanggan secara aman.
- KV menyimpan hash kode, identitas perangkat, dan hash token aktivasi.
- Sistem ini terpisah dari Worker dan database NEXORA KASIR UMKM STARTER.
