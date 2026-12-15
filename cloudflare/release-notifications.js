const esc = s => String(s ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
async function sha(value) {
  const bytes = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(value));
  return [...new Uint8Array(bytes)].map(b => b.toString(16).padStart(2, "0")).join("");
}
async function send(env, to, subject, html) {
  if (!env.GMAIL_SCRIPT_URL || !env.GMAIL_WEBHOOK_SECRET) throw Error("Gmail mailer belum dikonfigurasi.");
  const response = await fetch(env.GMAIL_SCRIPT_URL, {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ secret: env.GMAIL_WEBHOOK_SECRET, to, subject, html })
  });
  const result = await response.json().catch(() => ({}));
  if (!response.ok || !result.ok) throw Error(result.error || "Pengiriman email gagal.");
}
function updateEmail(order, release, apkUrl) {
  const version = esc(String(release.tag_name || "").replace(/^v/i, ""));
  const notesRaw = String(release.body || "").trim();
  const notes = notesRaw
    ? esc(notesRaw.slice(0, 1800)).replace(/\r?\n/g, "<br>")
    : "Perbaikan bug, peningkatan keamanan dan kompatibilitas, serta penyempurnaan fitur yang sudah tersedia.";
  const safeApk = esc(apkUrl);
  return `<!doctype html>
<html lang="id">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="color-scheme" content="light"></head>
<body style="margin:0;padding:0;background:#eef3fa;font-family:Arial,Helvetica,sans-serif;color:#142b50">
<table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="background:#eef3fa;padding:22px 10px"><tr><td align="center">
<table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="max-width:640px;background:#ffffff;border-radius:18px;overflow:hidden">
<tr><td style="background:#073b91;background-image:linear-gradient(135deg,#062d72,#0878df);padding:25px 26px;color:#ffffff">
<table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0"><tr>
<td valign="middle"><div style="font-size:12px;letter-spacing:2px;font-weight:bold;color:#d9eaff">NEXORA DIGITAL</div><div style="font-size:29px;line-height:1.15;font-weight:800;margin-top:5px">NEXORA</div><div style="font-size:18px;font-weight:bold;color:#ffdc36">SERVICE &amp; KASIR HP</div><div style="font-size:12px;line-height:1.5;color:#e4efff;margin-top:7px">Beli Sekali, Gunakan Terus,<br>dan Dapatkan Pembaruan.</div></td>
<td align="right" valign="middle" style="font-size:30px">📱<br><span style="color:#65e28a;font-size:25px">✓</span></td>
</tr></table></td></tr>
<tr><td style="padding:24px 24px 8px">
<h2 style="font-size:22px;line-height:1.3;color:#092e70;margin:0 0 12px">Halo, Pelanggan NEXORA DIGITAL!</h2>
<p style="font-size:15px;line-height:1.65;color:#18243a;margin:0 0 17px">Terima kasih telah mempercayakan kebutuhan usaha dan layanan service HP Anda kepada NEXORA DIGITAL, <b>${esc(order.name || "Pelanggan NEXORA")}</b>.</p>
<table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="background:#e4f2ff;border:1px solid #a9d5ff;border-radius:14px;margin:10px 0 16px"><tr><td style="padding:19px 18px;text-align:center">
<div style="font-size:12px;letter-spacing:1px;font-weight:bold;color:#2864a7">INFORMASI PEMBARUAN APLIKASI</div>
<div style="font-size:22px;line-height:1.3;font-weight:800;color:#092e70;margin:8px 0 5px">NEXORA SERVICE &amp; KASIR HP</div>
<div style="display:inline-block;background:#ffdc18;color:#142b50;font-size:17px;line-height:1.3;font-weight:800;padding:8px 16px;border-radius:30px">Versi terbaru telah tersedia!</div>
<p style="font-size:14px;color:#23456e;margin:12px 0 0">Versi <b>${version}</b></p>
</td></tr></table>
<p style="font-size:14px;line-height:1.6;text-align:center;color:#18243a;margin:16px 8px 18px">Pembaruan ini merupakan bagian dari komitmen kami untuk terus meningkatkan kualitas, kenyamanan, keamanan, dan kinerja aplikasi.</p>
<table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="margin:18px 0 22px"><tr><td align="center">
<a href="${safeApk}" style="display:block;max-width:490px;margin:0 auto;background:#0874df;background-image:linear-gradient(135deg,#0788f5,#0647b5);border:2px solid #0647b5;border-radius:15px;padding:18px 12px;color:#ffffff;text-decoration:none;font-size:22px;line-height:1.25;font-weight:800;letter-spacing:.3px">⬇ &nbsp; DOWNLOAD APK TERBARU</a>
<div style="font-size:11px;line-height:1.5;color:#64748b;margin-top:8px">Tombol di atas terhubung langsung ke file APK versi terbaru.</div>
</td></tr></table>
<table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="border:1px solid #1769df;border-radius:13px;margin:18px 0"><tr><td style="background:#073b91;color:#fff;padding:11px 15px;font-size:17px;font-weight:bold;border-radius:11px 11px 0 0">ⓘ &nbsp; Informasi Pembaruan</td></tr>
<tr><td style="padding:15px 17px;font-size:14px;line-height:1.75;color:#172b49">
<div>🟢 &nbsp; <b>Versi Terbaru:</b> ${version}</div><div>🟢 &nbsp; <b>Lisensi:</b> Permanen, tetap berlaku</div><div>🟢 &nbsp; <b>Biaya Pembaruan:</b> Gratis untuk perbaikan dan penyempurnaan fitur yang sudah tersedia</div><div>🟢 &nbsp; <b>Koneksi Internet:</b> Diperlukan untuk mengunduh APK pembaruan</div>
</td></tr></table>
<table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="background:#fff0f0;border:1px solid #f04444;border-radius:13px;margin:18px 0"><tr><td style="background:#d92323;color:#fff;padding:11px 15px;font-size:17px;font-weight:bold;border-radius:11px 11px 0 0">⚠ &nbsp; PENTING SEBELUM UPDATE</td></tr>
<tr><td style="padding:15px 17px;font-size:14px;line-height:1.75;color:#172b49">
<b>1.</b> Pastikan data aplikasi sudah dicadangkan (backup).<br><b>2.</b> Jangan menghapus atau uninstall aplikasi versi lama.<br><b>3.</b> Instal APK terbaru langsung di atas aplikasi yang sudah terpasang.<br><b>4.</b> Lisensi Anda tetap berlaku dan tidak perlu melakukan pembelian ulang.
</td></tr></table>
<table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="background:#e7f3ff;border:1px solid #b8dcff;border-radius:13px;margin:18px 0"><tr><td style="padding:17px">
<div style="font-size:17px;font-weight:bold;color:#092e70;margin-bottom:7px">Komitmen NEXORA DIGITAL</div>
<div style="font-size:14px;line-height:1.65;color:#183454">Kami berkomitmen memberikan pembaruan berkala berupa perbaikan bug, peningkatan keamanan, kompatibilitas perangkat, dan penyempurnaan fitur yang sudah tersedia.</div>
<div style="font-size:12px;line-height:1.6;color:#42556e;margin-top:8px"><i>Pengembangan modul atau fitur baru berskala besar dapat memiliki informasi dan ketentuan tersendiri.</i></div>
</td></tr></table>
<table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="background:#f3f6fb;border:1px solid #e0e8f2;border-radius:10px;margin:18px 0"><tr><td style="padding:13px 15px;font-size:12px;line-height:1.6;color:#52647b"><b style="font-size:14px;color:#173b70">Catatan Rilis Versi ${version}</b><br>${notes}</td></tr></table>
<p style="font-size:14px;line-height:1.65;color:#42556e;margin:20px 0 8px">Terima kasih telah menjadi bagian dari pengguna NEXORA DIGITAL.</p>
<p style="font-size:15px;line-height:1.6;color:#173b70;margin:8px 0 20px"><b>Salam hangat,<br>NEXORA DIGITAL</b></p>
</td></tr>
<tr><td style="background:#062d72;padding:18px 20px;text-align:center;color:#ffffff"><div style="font-size:18px;font-weight:bold;letter-spacing:1px">NEXORA DIGITAL</div><div style="font-size:11px;line-height:1.6;color:#dceaff;margin-top:5px">SERVICE &amp; KASIR HP<br>Email pemberitahuan resmi pembaruan aplikasi.</div></td></tr>
</table></td></tr></table></body></html>`;
}

export async function fetchLatestRelease() {
  const response = await fetch("https://github.com/ancreativeid/NEXORA-SERVICE-KASIR-HP/releases.atom", {
    headers: { "User-Agent": "NEXORA-DIGITAL-Release-Notifier", "Accept": "application/atom+xml" }
  });
  if (!response.ok) throw Error("Feed rilis GitHub tidak dapat diperiksa: HTTP " + response.status);
  const xml = await response.text();
  const entry = xml.match(/<entry>([\\s\\S]*?)<\\/entry>/i)?.[1];
  if (!entry) throw Error("Belum ada rilis aplikasi yang tersedia.");
  const link = entry.match(/<link[^>]+href=["']([^"']+\/releases\/tag\/([^"'?]+))["']/i);
  if (!link) throw Error("Tag rilis terbaru tidak ditemukan.");
  const tag = link[2];
  const updated = entry.match(/<updated>([^<]+)<\\/updated>/i)?.[1] || "";
  const title = entry.match(/<title>([\\s\\S]*?)<\\/title>/i)?.[1] || "";
  return {
    tag_name: tag,
    name: title.replace(/&amp;/g, "&").trim(),
    body: "Pembaruan aplikasi NEXORA SERVICE & KASIR HP versi " + tag + ".",
    published_at: updated,
    assets: [{ name: "NEXORA-SERVICE-KASIR-HP.apk", browser_download_url: "https://github.com/ancreativeid/NEXORA-SERVICE-KASIR-HP/releases/download/" + encodeURIComponent(tag) + "/NEXORA-SERVICE-KASIR-HP.apk" }]
  };
}

export async function notifyLatestRelease(env) {
  if (!env.LICENSES) throw Error("KV binding LICENSES tidak tersedia.");
  const release = await fetchLatestRelease();
  const apk = (release.assets || []).find(a => a.name === "NEXORA-SERVICE-KASIR-HP.apk");
  if (!release.tag_name || !apk?.browser_download_url) throw Error("Rilis terbaru belum memiliki APK.");
  const version = String(release.tag_name);
  const publishedAt = Date.parse(release.published_at || "");
  let cursor, sent = 0, skipped = 0, failed = 0, processed = 0;
  do {
    const page = await env.LICENSES.list({ prefix: "order:", limit: 100, ...(cursor ? { cursor } : {}) });
    for (const key of page.keys) {
      if (sent >= 10) break;
      const order = await env.LICENSES.get(key.name, "json");
      if (!order || order.status !== "issued" || !order.email || !order.license_code_hash) { skipped++; continue; }
      const issuedAt = Date.parse(order.approved_at || order.created_at || "");
      if (Number.isFinite(publishedAt) && Number.isFinite(issuedAt) && issuedAt >= publishedAt) { skipped++; continue; }
      const versions = Array.isArray(order.update_email_versions) ? order.update_email_versions : [];
      if (versions.includes(version)) { skipped++; continue; }
      const license = await env.LICENSES.get("license:" + order.license_code_hash, "json");
      if (!license || license.status !== "active") { skipped++; continue; }
      processed++;
      try {
        await send(env, order.email, "Update NEXORA SERVICE & KASIR HP " + version, updateEmail(order, release, apk.browser_download_url));
        order.update_email_versions = [...versions, version];
        order.last_update_email_sent_at = new Date().toISOString();
        order.last_update_email_error = "";
        await env.LICENSES.put(key.name, JSON.stringify(order));
        sent++;
      } catch (error) {
        order.last_update_email_error = String(error?.message || error).slice(0, 240);
        order.last_update_email_attempt_at = new Date().toISOString();
        await env.LICENSES.put(key.name, JSON.stringify(order));
        failed++;
      }
    }
    if (sent >= 10 || page.list_complete || !page.cursor) break;
    cursor = page.cursor;
  } while (cursor);
  return { ok: true, version, sent, failed, skipped, processed };
}

export async function sendUpdateToOrder(env, order, orderKey) {
  if (!env.LICENSES) throw Error("KV binding LICENSES tidak tersedia.");
  if (!order || order.status !== "issued" || !order.email || !order.license_code_hash)
    throw Error("Pesanan belum memiliki lisensi aktif yang terbit.");
  const license = await env.LICENSES.get("license:" + order.license_code_hash, "json");
  if (!license || license.status !== "active")
    throw Error("Lisensi pelanggan tidak aktif. Email update tidak dikirim.");
  const release = await fetchLatestRelease();
  const apk = (release.assets || []).find(a => a.name === "NEXORA-SERVICE-KASIR-HP.apk");
  if (!release.tag_name || !apk?.browser_download_url) throw Error("Rilis terbaru belum memiliki APK.");
  const version = String(release.tag_name);
  await send(env, order.email, "Update NEXORA SERVICE & KASIR HP " + version,
    updateEmail(order, release, apk.browser_download_url));
  const versions = Array.isArray(order.update_email_versions) ? order.update_email_versions : [];
  order.update_email_versions = versions.includes(version) ? versions : [...versions, version];
  order.last_update_email_sent_at = new Date().toISOString();
  order.last_update_email_error = "";
  order.last_update_email_version = version;
  await env.LICENSES.put(orderKey, JSON.stringify(order));
  return { version };
}
