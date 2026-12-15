import { handleOrderRoutes } from "./orders.js";
import { notifyLatestRelease } from "./release-notifications.js";
const json = (data, status = 200, extra = {}) => new Response(JSON.stringify(data), {
  status, headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store", ...extra }
});
const cors = (response) => {
  const h = new Headers(response.headers);
  h.set("access-control-allow-origin", "*");
  h.set("access-control-allow-methods", "GET, POST, OPTIONS");
  h.set("access-control-allow-headers", "content-type, authorization");
  return new Response(response.body, { status: response.status, headers: h });
};
const enc = new TextEncoder();
async function sha256(value) {
  const hash = await crypto.subtle.digest("SHA-256", enc.encode(value));
  return [...new Uint8Array(hash)].map(b => b.toString(16).padStart(2, "0")).join("");
}
function randomHex(bytes = 2) {
  return [...crypto.getRandomValues(new Uint8Array(bytes))].map(b => b.toString(16).padStart(2, "0")).join("").toUpperCase();
}
function randomToken(bytes = 36) {
  const data = crypto.getRandomValues(new Uint8Array(bytes));
  return btoa(String.fromCharCode(...data)).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/g, "");
}
async function readBody(request) {
  try { return await request.json(); } catch (_) { return null; }
}
async function adminAllowed(request, env) {
  const supplied = (request.headers.get("authorization") || "").replace(/^Bearer\s+/i, "").trim();
  const expected = String(env.ADMIN_API_SECRET || "").trim();
  if (!supplied || !expected) return false;
  return (await sha256(supplied)) === (await sha256(expected));
}
function adminPage() {
  return `<!doctype html><html lang="id"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="robots" content="noindex,nofollow"><title>NEXORA SERVICE - Admin Lisensi</title>
  <style>*{box-sizing:border-box}body{font-family:Arial,sans-serif;background:#f1f5f2;color:#173b35;margin:0;padding:20px}main{max-width:540px;margin:24px auto;background:#fff;padding:22px;border-radius:16px;box-shadow:0 5px 22px #0001}h1{font-size:23px;margin:0 0 8px}p{line-height:1.5;color:#53645c}.note{font-size:13px}label{display:block;font-weight:bold;margin:16px 0 7px}input{width:100%;padding:13px;border:1px solid #bdc9c0;border-radius:9px;font-size:16px}button{width:100%;margin-top:14px;padding:14px;border:0;border-radius:9px;background:#28746c;color:white;font-weight:bold;font-size:15px}button:disabled{opacity:.6}#result{white-space:pre-wrap;overflow-wrap:anywhere;margin-top:18px;padding:12px;border-radius:8px;background:#f0f4f1;min-height:45px}</style></head>
  <body><main><h1>NEXORA DIGITAL</h1><p><b>Admin Penerbitan Lisensi — SERVICE & KASIR HP</b></p>
  <p class="note">Kode lisensi permanen. Satu lisensi hanya dapat diaktifkan pada satu perangkat. Aktivasi pelanggan membutuhkan internet; setelah aktif, aplikasi dapat digunakan offline.</p>
  <form id="form"><label>ADMIN_API_SECRET</label><input id="secret" type="password" autocomplete="off" required>
  <label>ID Toko / Nama Toko</label><input id="store" maxlength="80" placeholder="Contoh: TOKO-001" required>
  <label>Kode Lisensi</label><input id="code" maxlength="40" placeholder="NEXO-SERVICE-XXXX-YYYY" required>
  <button id="generate" type="button" style="background:#536d8a">BUAT KODE OTOMATIS</button>
  <button id="submit" type="submit">TERBITKAN LISENSI SERVICE</button></form>
  <button id="reset" type="button" style="background:#a34b43">RESET IKATAN PERANGKAT</button>
  <p class="note">Salin kode segera setelah berhasil diterbitkan. Server menyimpan hash kode, bukan kode aslinya. Reset hanya dilakukan jika pelanggan pindah perangkat.</p>
  <div id="result" role="status">Siap menerbitkan lisensi.</div></main>
  <script>
  const $=id=>document.getElementById(id),form=$("form"),out=$("result"),submit=$("submit");
  function makeCode(){return "NEXO-SERVICE-"+randomPart()+"-"+randomPart()}
  function randomPart(){const b=new Uint8Array(2);crypto.getRandomValues(b);return [...b].map(x=>x.toString(16).padStart(2,"0").toUpperCase()).join("")}
  function newCode(){$("code").value=makeCode()}
  $("generate").onclick=newCode;newCode();
  form.onsubmit=async e=>{e.preventDefault();const secret=$("secret").value.trim(),store_id=$("store").value.trim(),code=$("code").value.trim().toUpperCase();if(!/^NEXO-SERVICE-[A-F0-9]{4}-[A-F0-9]{4}$/.test(code)){out.textContent="Format kode harus NEXO-SERVICE-XXXX-YYYY (X/Y berupa 0-9 atau A-F).";return}submit.disabled=true;out.textContent="Menghubungi server lisensi...";
    try{const r=await fetch("/v1/admin/licenses",{method:"POST",headers:{"content-type":"application/json","authorization":"Bearer "+secret},body:JSON.stringify({code,store_id,package:"SERVICE"})});const d=await r.json();if(!r.ok||!d.ok)throw new Error(d.error||"Penerbitan gagal.");out.textContent="LISENSI BERHASIL DITERBITKAN\\n\\nKode: "+code+"\\nID Toko: "+d.store_id+"\\nPaket: "+d.package+"\\nMasa berlaku: PERMANEN\\nBatas perangkat: 1\\n\\nSimpan dan kirim kode ini kepada pelanggan.";const copy=document.createElement("button");copy.textContent="SALIN KODE LISENSI";copy.onclick=()=>navigator.clipboard.writeText(code).then(()=>copy.textContent="TERSALIN");out.appendChild(copy);$("secret").value="";
    }catch(err){out.textContent="Gagal: "+err.message}finally{submit.disabled=false}};
  $("reset").onclick=async()=>{const secret=$("secret").value.trim(),code=$("code").value.trim().toUpperCase();if(!secret||!code){out.textContent="Isi secret dan kode lisensi terlebih dahulu.";return}if(!confirm("Reset ikatan perangkat lisensi ini? Perangkat lama akan dilepas."))return;try{const r=await fetch("/v1/admin/licenses/reset-device",{method:"POST",headers:{"content-type":"application/json","authorization":"Bearer "+secret},body:JSON.stringify({code,confirm:"RESET_DEVICE_BINDING"})});const d=await r.json();out.textContent="HTTP "+r.status+"\\n"+JSON.stringify(d,null,2)}catch(e){out.textContent="Gagal menghubungi Worker: "+e.message}};
  </script></body></html>`;
}
export default {
  async scheduled(controller, env, ctx) {
    ctx.waitUntil(notifyLatestRelease(env).catch(error => console.error("NEXORA release email notifier:", error)));
  },
  async fetch(request, env) {
    if (request.method === "OPTIONS") return cors(new Response(null, { status: 204 }));
    const url = new URL(request.url);
    const orderResponse = await handleOrderRoutes(request, env, url);
    if (orderResponse) return cors(orderResponse);
    if (request.method === "GET" && url.pathname === "/v1/app-version") {
      try {
        const releaseResponse = await fetch("https://api.github.com/repos/ancreativeid/NEXORA-SERVICE-KASIR-HP/releases/latest", {
          headers: { "Accept": "application/vnd.github+json", "User-Agent": "NEXORA-DIGITAL-App-Updater" }
        });
        if (!releaseResponse.ok) return cors(json({ ok: false, error: "Informasi update belum tersedia." }, 502));
        const release = await releaseResponse.json();
        const apk = (release.assets || []).find(asset => asset.name === "NEXORA-SERVICE-KASIR-HP.apk");
        if (!apk || !release.tag_name) return cors(json({ ok: false, error: "APK update belum dipublikasikan." }, 404));
        return cors(json({
          ok: true,
          latestVersionName: String(release.tag_name).replace(/^v/i, ""),
          downloadUrl: apk.browser_download_url,
          releaseNotes: String(release.body || "").slice(0, 3000),
          publishedAt: release.published_at || ""
        }));
      } catch (_) {
        return cors(json({ ok: false, error: "Gagal memeriksa versi terbaru." }, 502));
      }
    }
    if (request.method === "GET" && url.pathname === "/health")
      return cors(json({ ok: true, service: "NEXORA SERVICE & KASIR HP License API", version: 1 }));
    if (request.method === "GET" && (url.pathname === "/admin" || url.pathname === "/admin/license-tool"))
      return new Response(adminPage(), { headers: { "content-type": "text/html; charset=utf-8", "cache-control": "no-store", "x-content-type-options": "nosniff", "referrer-policy": "no-referrer" } });
    if (!env.LICENSES) return cors(json({ ok: false, error: "KV binding LICENSES belum dikonfigurasi." }, 503));

    if (request.method === "POST" && url.pathname === "/v1/admin/licenses") {
      if (!await adminAllowed(request, env)) return cors(json({ ok: false, error: "Tidak diizinkan. Periksa ADMIN_API_SECRET." }, 401));
      const data = await readBody(request);
      if (!data) return cors(json({ ok: false, error: "Data lisensi tidak valid." }, 400));
      const code = String(data.code || "").trim().toUpperCase();
      const storeId = String(data.store_id || "").trim();
      const pkg = String(data.package || "SERVICE").trim().toUpperCase();
      if (!/^NEXO-SERVICE-[A-F0-9]{4}-[A-F0-9]{4}$/.test(code))
        return cors(json({ ok: false, error: "Format kode harus NEXO-SERVICE-XXXX-YYYY." }, 400));
      if (storeId.length < 3 || storeId.length > 80)
        return cors(json({ ok: false, error: "ID toko wajib 3–80 karakter." }, 400));
      if (pkg !== "SERVICE") return cors(json({ ok: false, error: "Paket lisensi tidak dikenal." }, 400));
      const key = "license:" + await sha256(code);
      if (await env.LICENSES.get(key)) return cors(json({ ok: false, error: "Kode lisensi sudah digunakan. Buat kode baru." }, 409));
      const record = { code_hash: await sha256(code), store_id: storeId, package: "SERVICE",
        status: "active", permanent: true, max_devices: 1, device_id: null, device_token_hash: null,
        created_at: new Date().toISOString() };
      await env.LICENSES.put(key, JSON.stringify(record));
      return cors(json({ ok: true, message: "Lisensi SERVICE berhasil diterbitkan.", store_id: storeId,
        package: "SERVICE", status: "active", validity: "permanen", max_devices: 1 }, 201));
    }

    if (request.method === "POST" && url.pathname === "/v1/admin/licenses/reset-device") {
      if (!await adminAllowed(request, env)) return cors(json({ ok: false, error: "Tidak diizinkan." }, 401));
      const data = await readBody(request);
      const code = String(data?.code || "").trim().toUpperCase();
      if (data?.confirm !== "RESET_DEVICE_BINDING") return cors(json({ ok: false, error: "Konfirmasi reset tidak valid." }, 400));
      const key = "license:" + await sha256(code);
      const record = await env.LICENSES.get(key, "json");
      if (!record || record.status !== "active") return cors(json({ ok: false, error: "Lisensi aktif tidak ditemukan." }, 404));
      record.device_id = null; record.device_token_hash = null; record.reset_at = new Date().toISOString();
      await env.LICENSES.put(key, JSON.stringify(record));
      return cors(json({ ok: true, message: "Ikatan perangkat lama dilepas. Kode dapat diaktivasi pada satu perangkat pengganti.", store_id: record.store_id, package: record.package }));
    }

    if (request.method === "POST" && url.pathname === "/v1/license/activate") {
      const data = await readBody(request);
      if (!data || typeof data.code !== "string" || typeof data.device_id !== "string")
        return cors(json({ ok: false, error: "Data aktivasi tidak lengkap." }, 400));
      const code = data.code.trim().toUpperCase(), deviceId = data.device_id.trim();
      if (deviceId.length < 8 || deviceId.length > 160)
        return cors(json({ ok: false, error: "Identitas perangkat tidak valid." }, 400));
      const key = "license:" + await sha256(code);
      const record = await env.LICENSES.get(key, "json");
      if (!record || record.status !== "active" || record.package !== "SERVICE")
        return cors(json({ ok: false, error: "Kode lisensi tidak valid atau tidak aktif." }, 403));
      if (record.device_id && record.device_id !== deviceId)
        return cors(json({ ok: false, error: "Lisensi ini sudah terikat pada perangkat lain. Hubungi admin untuk pemindahan perangkat." }, 409));
      const token = randomToken();
      record.device_id = deviceId;
      record.device_token_hash = await sha256(token);
      record.activated_at = record.activated_at || new Date().toISOString();
      record.last_activation_at = new Date().toISOString();
      await env.LICENSES.put(key, JSON.stringify(record));
      return cors(json({ ok: true, device_token: token, store_id: record.store_id,
        package: record.package, role: "owner", max_devices: 1 }));
    }
    return cors(json({ ok: false, error: "Endpoint tidak ditemukan." }, 404));
  }
};
