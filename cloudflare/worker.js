const json = (data, status = 200) => new Response(JSON.stringify(data), {
  status,
  headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" }
});

const cors = (response) => {
  const headers = new Headers(response.headers);
  headers.set("access-control-allow-origin", "*");
  headers.set("access-control-allow-methods", "POST, GET, OPTIONS");
  headers.set("access-control-allow-headers", "content-type, authorization");
  return new Response(response.body, { status: response.status, headers });
};

async function digest(value) {
  const bytes = new TextEncoder().encode(value);
  const hash = await crypto.subtle.digest("SHA-256", bytes);
  return [...new Uint8Array(hash)].map((b) => b.toString(16).padStart(2, "0")).join("");
}

function randomHex(bytes = 24) {
  const data = new Uint8Array(bytes);
  crypto.getRandomValues(data);
  return [...data].map((b) => b.toString(16).padStart(2, "0")).join("").toUpperCase();
}

function cleanCode(value) {
  return String(value || "").trim().toUpperCase().replace(/\s+/g, "");
}

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") return cors(new Response(null, { status: 204 }));

    const url = new URL(request.url);
    if (request.method === "GET" && url.pathname === "/health") {
      return cors(json({ ok: true, service: "NEXORA SERVICE & KASIR HP", status: "online" }));
    }

    if (request.method !== "POST") return cors(json({ ok: false, error: "Metode tidak didukung." }, 405));
    if (!env.LICENSES) return cors(json({ ok: false, error: "Penyimpanan lisensi belum dikonfigurasi." }, 503));

    if (url.pathname === "/v1/license/activate") {
      let body;
      try { body = await request.json(); } catch { return cors(json({ ok: false, error: "Data aktivasi tidak valid." }, 400)); }
      const code = cleanCode(body.code);
      const deviceId = String(body.device_id || "").trim();
      if (!/^NEXO-SERVICE-[A-Z0-9]{4}-[A-Z0-9]{4}$/.test(code) || deviceId.length < 8 || deviceId.length > 160) {
        return cors(json({ ok: false, error: "Format kode lisensi atau identitas perangkat tidak valid." }, 400));
      }

      const key = "license:" + await digest(code);
      const record = await env.LICENSES.get(key, "json");
      if (!record || record.status !== "active") return cors(json({ ok: false, error: "Kode lisensi tidak ditemukan atau tidak aktif." }, 404));
      if (record.device_id && record.device_id !== deviceId) {
        return cors(json({ ok: false, error: "Lisensi sudah terikat pada perangkat lain. Hubungi NEXORA DIGITAL untuk reset perangkat." }, 409));
      }

      if (!record.device_id) {
        record.device_id = deviceId;
        record.device_token = randomHex(32);
        record.activated_at = new Date().toISOString();
        await env.LICENSES.put(key, JSON.stringify(record));
      }
      return cors(json({
        ok: true,
        device_token: record.device_token,
        package: "SERVICE",
        store_id: record.store_id,
        role: record.role || "owner"
      }));
    }

    if (url.pathname === "/admin/licenses") {
      const supplied = request.headers.get("authorization") || "";
      if (!env.ADMIN_API_SECRET || supplied !== "Bearer " + env.ADMIN_API_SECRET) {
        return cors(json({ ok: false, error: "Tidak diizinkan." }, 401));
      }
      let body;
      try { body = await request.json(); } catch { return cors(json({ ok: false, error: "Data lisensi tidak valid." }, 400)); }
      const storeId = String(body.store_id || "").trim();
      if (storeId.length < 3 || storeId.length > 80) {
        return cors(json({ ok: false, error: "store_id wajib diisi (3–80 karakter)." }, 400));
      }

      let code;
      let key;
      for (let attempt = 0; attempt < 5; attempt++) {
        code = "NEXO-SERVICE-" + randomHex(2) + "-" + randomHex(2);
        key = "license:" + await digest(code);
        if (!(await env.LICENSES.get(key))) break;
        code = null;
      }
      if (!code) return cors(json({ ok: false, error: "Gagal membuat kode unik. Coba lagi." }, 500));

      await env.LICENSES.put(key, JSON.stringify({
        status: "active",
        package: "SERVICE",
        store_id: storeId,
        role: "owner",
        device_id: null,
        device_token: null,
        created_at: new Date().toISOString()
      }));
      return cors(json({ ok: true, code, package: "SERVICE", store_id: storeId, device_limit: 1 }, 201));
    }

    return cors(json({ ok: false, error: "Endpoint tidak ditemukan." }, 404));
  }
};
