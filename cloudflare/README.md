# Cloudflare Worker — Lisensi SERVICE & KASIR HP

Worker ini khusus untuk aplikasi NEXORA DIGITAL – SERVICE & KASIR HP. Jangan gunakan Worker Kasir UMKM Starter.

## Persiapan Cloudflare
1. Buat KV Namespace baru bernama `NEXORA_SERVICE_LICENSES`.
2. Salin Namespace ID lalu ganti nilai `id` pada `wrangler.toml`.
3. Buat Worker bernama `nexora-service-kasir-hp`, unggah isi `worker.js`, lalu deploy.
4. Tambahkan binding KV:
   - Variable name: `LICENSES`
   - KV namespace: `NEXORA_SERVICE_LICENSES`
5. Tambahkan Worker secret:
   - Name: `ADMIN_API_SECRET`
   - Value: buat rahasia panjang acak milik sendiri; jangan masukkan ke GitHub atau bagikan di chat.

## Pemeriksaan
Buka `https://nexora-service-kasir-hp.ancreative-id.workers.dev/health`. Hasil yang diharapkan: JSON `ok: true`. Pastikan domain workers.dev yang tampil pada dashboard Cloudflare memang sama dengan URL yang ditanam di aplikasi.

## Membuat lisensi pelanggan
Kirim POST ke `/admin/licenses` dengan header `Authorization: Bearer <ADMIN_API_SECRET>`, `Content-Type: application/json`, dan body JSON:
`{"store_id":"TOKO-001"}`

Worker mengembalikan kode `NEXO-SERVICE-XXXX-YYYY`. Simpan kode tersebut dengan aman dan berikan kepada pemilik toko. Kode diikat ke satu perangkat saat aktivasi pertama. Jangan membuat lisensi uji sebelum Worker berhasil dideploy.

## Aktivasi aplikasi
Aplikasi mengirim POST ke `/v1/license/activate` dengan `code` dan `device_id`. Respons sukses harus memuat `ok`, `device_token`, `package: "SERVICE"`, `store_id`, dan `role: "owner"`.

## Catatan keamanan
- Jangan pernah menyimpan `ADMIN_API_SECRET` di aplikasi Android.
- Endpoint admin hanya boleh dipanggil dari perangkat/admin yang dipercaya melalui HTTPS.
- Untuk reset perangkat, lakukan prosedur admin terautentikasi dengan mengubah record KV lisensi; jangan menghapus data aplikasi pelanggan tanpa backup.
