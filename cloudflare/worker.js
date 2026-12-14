const json = (data, status = 200) => new Response(JSON.stringify(data), {
  status, headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" }
});
const cors = (response) => {
  const h = new Headers(response.headers);
  h.set("access-control-allow-origin", "*");
  h.set("access-control-allow-methods", "POST, GET, OPTIONS");
  h.set("access-control-allow-headers", "content-type, authorization");
  return new Response(response.body, { status: response.status, headers: h });
};
const enc = new TextEncoder();
const b64url = (bytes) => btoa(String.fromCharCode(...new Uint8Array(bytes)))
  .replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/g, "");
function pemBytes(pem) {
  const clean = String(pem || "").replace(/-----BEGIN PRIVATE KEY-----|-----END PRIVATE KEY-----|\s/g, "");
  const raw = atob(clean);
  return Uint8Array.from(raw, c => c.charCodeAt(0));
}
async function digest(value) {
  const hash = await crypto.subtle.digest("SHA-256", enc.encode(value));
  return [...new Uint8Array(hash)].map(b => b.toString(16).padStart(2, "0")).join("");
}
function randomId() {
  return [...crypto.getRandomValues(new Uint8Array(16))].map(b => b.toString(16).padStart(2, "0")).join("").toUpperCase();
}
function adminPage() {
  return `<!doctype html><html lang="id"><meta name="viewport" content="width=device-width,initial-scale=1">
  <title>Admin Lisensi | NEXORA DIGITAL</title><style>
  *{box-sizing:border-box}body{margin:0;background:#f5f6f2;color:#1d3e3b;font:15px Arial,sans-serif;padding:22px}
  main{max-width:560px;margin:28px auto;background:white;padding:24px;border-radius:18px;box-shadow:0 8px 30px #173b3218}
  h2{margin:0 0 8px}p{color:#60736e;line-height:1.5}label{display:block;margin:16px 0 6px;font-weight:700}
  input,textarea{width:100%;padding:13px;border:1px solid #cbd8d2;border-radius:10px;font-size:15px}
  button{margin-top:16px;background:#2d746e;color:white;border:0;border-radius:10px;padding:14px 18px;font-weight:700;width:100%;font-size:15px}
  #result{white-space:pre-wrap;overflow-wrap:anywhere;background:#f0f5f1;padding:14px;border-radius:10px;margin-top:16px;display:none}
  small{color:#71827d}</style><main><h2>NEXORA DIGITAL</h2><strong>ADMIN PENERBITAN LISENSI SERVICE</strong>
  <p>Terbitkan lisensi permanen yang terikat pada satu perangkat. Kode yang dihasilkan dapat ditempel di APK tanpa internet.</p>
  <label>ADMIN API SECRET</label><input id="secret" type="password" autocomplete="off" placeholder="Masukkan secret Cloudflare">
  <label>ID Toko / Nama Toko</label><input id="store" maxlength="80" placeholder="Contoh: TOKO-001">
  <label>ID Perangkat dari APK</label><textarea id="device" rows="3" placeholder="Tempel ID perangkat pelanggan"></textarea>
  <button id="create">BUAT KODE LISENSI</button><div id="result"></div>
  <small>Secret hanya digunakan di sesi halaman ini dan tidak disimpan oleh halaman.</small></main>
  <script>
  const $=id=>document.getElementById(id), btn=$("create"), result=$("result");
  btn.onclick=async()=>{result.style.display="block";result.textContent="Memproses...";
    const secret=$("secret").value.trim(),store_id=$("store").value.trim(),device_id=$("device").value.trim();
    if(!secret||store_id.length<3||device_id.length<8){result.textContent="Lengkapi secret, ID toko, dan ID perangkat.";return}
    btn.disabled=true;
    try{const r=await fetch("/admin/licenses",{method:"POST",headers:{"content-type":"application/json","authorization":"Bearer "+secret},body:JSON.stringify({store_id,device_id})});
      const d=await r.json();if(!r.ok||!d.ok)throw new Error(d.error||"Penerbitan gagal");
      result.textContent="LISENSI BERHASIL DIBUAT\\n\\nToko: "+d.store_id+"\\nID Lisensi: "+d.license_id+"\\n\\nKODE UNTUK DITEMPEL KE APK:\\n"+d.license_code;
      const copy=document.createElement("button");copy.textContent="SALIN KODE LISENSI";copy.onclick=()=>navigator.clipboard.writeText(d.license_code).then(()=>copy.textContent="TERSALIN");result.appendChild(copy);
    }catch(e){result.textContent="Gagal: "+e.message}finally{btn.disabled=false}
  };</script></html>`;
}
export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") return cors(new Response(null, { status: 204 }));
    const url = new URL(request.url);
    if (request.method === "GET" && url.pathname === "/health")
      return cors(json({ ok: true, service: "NEXORA SERVICE & KASIR HP", status: "online" }));
    if (request.method === "GET" && url.pathname === "/admin")
      return new Response(adminPage(), { headers: { "content-type": "text/html; charset=utf-8", "cache-control": "no-store" } });
    if (request.method !== "POST") return cors(json({ ok: false, error: "Metode tidak didukung." }, 405));
    if (!env.LICENSES) return cors(json({ ok: false, error: "KV LICENSES belum dikonfigurasi." }, 503));

    if (url.pathname === "/admin/licenses") {
      const supplied = request.headers.get("authorization") || "";
      if (!env.ADMIN_API_SECRET || supplied !== "Bearer " + env.ADMIN_API_SECRET)
        return cors(json({ ok: false, error: "Tidak diizinkan. Periksa ADMIN_API_SECRET." }, 401));
      if (!env.LICENSE_PRIVATE_KEY_PKCS8)
        return cors(json({ ok: false, error: "Secret LICENSE_PRIVATE_KEY_PKCS8 belum dipasang di Worker." }, 503));
      let body;
      try { body = await request.json(); } catch { return cors(json({ ok: false, error: "Data lisensi tidak valid." }, 400)); }
      const storeId = String(body.store_id || "").trim();
      const deviceId = String(body.device_id || "").trim();
      if (storeId.length < 3 || storeId.length > 80 || deviceId.length < 8 || deviceId.length > 160)
        return cors(json({ ok: false, error: "ID toko (3–80 karakter) dan ID perangkat (8–160 karakter) wajib diisi." }, 400));
      try {
        const licenseId = randomId();
        const payload = {
          license_id: licenseId, package: "SERVICE", store_id: storeId,
          role: "owner", device_id: deviceId, permanent: true,
          issued_at: new Date().toISOString(), issuer: "NEXORA DIGITAL"
        };
        const payloadBytes = enc.encode(JSON.stringify(payload));
        const privateKey = await crypto.subtle.importKey(
          "pkcs8", pemBytes(env.LICENSE_PRIVATE_KEY_PKCS8),
          { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" }, false, ["sign"]);
        const signature = await crypto.subtle.sign("RSASSA-PKCS1-v1_5", privateKey, payloadBytes);
        const licenseCode = b64url(payloadBytes) + "." + b64url(signature);
        await env.LICENSES.put("signed:" + licenseId, JSON.stringify({
          status: "issued", license_id: licenseId, store_id: storeId,
          device_id_hash: await digest(deviceId), created_at: payload.issued_at
        }));
        return cors(json({ ok: true, license_id: licenseId, package: "SERVICE",
          store_id: storeId, permanent: true, device_limit: 1, license_code: licenseCode }, 201));
      } catch (e) {
        return cors(json({ ok: false, error: "Penandatanganan lisensi gagal. Periksa format private key PKCS#8." }, 500));
      }
    }
    return cors(json({ ok: false, error: "Endpoint tidak ditemukan." }, 404));
  }
};
