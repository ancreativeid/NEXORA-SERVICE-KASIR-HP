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
  const version = String(release.tag_name || "").replace(/^v/i, "");
  const notes = esc(String(release.body || "Perbaikan dan penyempurnaan aplikasi.").slice(0, 2500)).replace(/\r?\n/g, "<br>");
  return `<!doctype html><html lang="id"><meta charset="utf-8"><body style="margin:0;padding:24px 10px;background:#eef3fa;font-family:Arial,sans-serif;color:#17304f"><main style="max-width:620px;margin:auto;background:#fff;border-radius:16px;overflow:hidden"><header style="padding:25px;background:#073b91;color:#fff"><div style="font-size:12px;letter-spacing:2px">NEXORA DIGITAL</div><h1 style="margin:8px 0 0;font-size:25px">Pembaruan Aplikasi Tersedia</h1><div style="color:#ffdc36;font-weight:bold">NEXORA SERVICE &amp; KASIR HP</div></header><section style="padding:24px"><p>Halo <b>${esc(order.name)}</b>,</p><p>Pembaruan aplikasi NEXORA SERVICE &amp; KASIR HP versi <b>${esc(version)}</b> sudah tersedia.</p><p style="text-align:center;margin:25px 0"><a href="${esc(apkUrl)}" style="display:inline-block;background:#1769df;color:#fff;text-decoration:none;padding:15px 24px;border-radius:10px;font-weight:bold">DOWNLOAD UPDATE APK</a></p><h3>Informasi pembaruan</h3><div style="padding:14px;background:#f2f6fc;border-radius:10px;line-height:1.6">${notes}</div><div style="margin-top:20px;padding:14px;background:#fff5d8;border:1px solid #ffc83d;border-radius:10px;line-height:1.6"><b>Penting sebelum memperbarui:</b><br>• Lisensi permanen Anda tetap berlaku. Tidak perlu membeli atau mengaktifkan lisensi ulang.<br>• Jangan uninstall aplikasi lama. Pasang APK langsung di atas aplikasi yang sudah ada.<br>• Buat backup data terlebih dahulu untuk berjaga-jaga.<br>• Pastikan proses instalasi menggunakan aplikasi NEXORA yang sama.</div><p style="line-height:1.6">Pembaruan perbaikan dan peningkatan fitur yang sudah ada diberikan tanpa biaya tambahan.</p><p>Salam sukses,<br><b>NEXORA DIGITAL</b></p></section><footer style="padding:16px;background:#073b91;color:#dceaff;text-align:center;font-size:12px">Email pemberitahuan resmi pembaruan NEXORA DIGITAL.</footer></main></body></html>`;
}
export async function notifyLatestRelease(env) {
  if (!env.LICENSES) throw Error("KV binding LICENSES tidak tersedia.");
  const response = await fetch("https://api.github.com/repos/ancreativeid/NEXORA-SERVICE-KASIR-HP/releases/latest", {
    headers: { "Accept": "application/vnd.github+json", "User-Agent": "NEXORA-DIGITAL-Release-Notifier" }
  });
  if (!response.ok) throw Error("GitHub Releases tidak dapat diperiksa: HTTP " + response.status);
  const release = await response.json();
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
