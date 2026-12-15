import { sendUpdateToOrder } from "./release-notifications.js";
const esc = s => String(s ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const json = (data,status=200)=>new Response(JSON.stringify(data),{status,headers:{"content-type":"application/json; charset=utf-8","cache-control":"no-store"}});
const html = (body)=>new Response(body,{headers:{"content-type":"text/html; charset=utf-8","cache-control":"no-store","x-content-type-options":"nosniff","referrer-policy":"no-referrer"}});
const id = ()=>"NXS-"+new Date().toISOString().slice(0,10).replace(/-/g,"")+"-"+[...crypto.getRandomValues(new Uint8Array(3))].map(x=>x.toString(16).padStart(2,"0")).join("").toUpperCase();
const sha = async s => [...new Uint8Array(await crypto.subtle.digest("SHA-256",new TextEncoder().encode(s)))].map(x=>x.toString(16).padStart(2,"0")).join("");
async function send(env,to,subject,body){
 if(!env.GMAIL_SCRIPT_URL||!env.GMAIL_WEBHOOK_SECRET) throw Error("GMAIL_SCRIPT_URL atau GMAIL_WEBHOOK_SECRET belum dikonfigurasi.");
 const r=await fetch(env.GMAIL_SCRIPT_URL,{method:"POST",headers:{"content-type":"application/json"},body:JSON.stringify({secret:env.GMAIL_WEBHOOK_SECRET,to,subject,html:body})});
 const d=await r.json().catch(()=>({}));
 if(!r.ok||!d.ok) throw Error(d.error||"Gmail Mailer gagal mengirim email.");
}
function licenseEmail(order,code,apk,guide,resend=false){
 const money=Number(order.price||179000).toLocaleString("id-ID");
 const title=resend?"Email lisensi Anda dikirim kembali":"Terima kasih atas pembelian Anda";
 const safeApk=esc(apk), safeGuide=esc(guide);
 return `<!doctype html><html lang="id"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"></head>
 <body style="margin:0;padding:0;background:#eef3fa;font-family:Arial,Helvetica,sans-serif;color:#142b50">
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="background:#eef3fa;padding:22px 10px"><tr><td align="center">
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="max-width:640px;background:#ffffff;border-radius:18px;overflow:hidden">
 <tr><td style="background:#073b91;background-image:linear-gradient(135deg,#062d72,#0878df);padding:27px 28px 25px;color:#ffffff">
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0"><tr><td valign="middle">
 <div style="font-size:12px;letter-spacing:2px;font-weight:bold;color:#d9eaff">NEXORA DIGITAL</div>
 <div style="font-size:27px;line-height:1.2;font-weight:800;margin-top:7px">NEXORA</div>
 <div style="font-size:19px;line-height:1.3;font-weight:bold;color:#ffdc36">SERVICE &amp; KASIR HP</div>
 <div style="font-size:13px;line-height:1.6;color:#e4efff;margin-top:9px">Solusi Lengkap untuk Layanan<br>dan Transaksi di HP Anda</div>
 </td><td align="right" valign="middle" style="font-size:13px;line-height:2;color:#ffffff">✓ Service HP<br>✓ Kasir Digital<br>✓ Laporan Lengkap<br>✓ Mudah Digunakan</td></tr></table>
 </td></tr>
 <tr><td style="padding:25px 24px 10px">
 <h1 style="font-size:25px;line-height:1.3;margin:0 0 12px;color:#092e70">👋 Halo, Pelanggan Setia!</h1>
 <p style="font-size:15px;line-height:1.65;margin:0 0 18px;color:#18243a">Terima kasih <b>${title.toLowerCase()}</b>, <b>${esc(order.name)}</b>. Pembayaran Anda telah diverifikasi. Berikut kode lisensi dan tautan untuk mulai menggunakan NEXORA SERVICE &amp; KASIR HP.</p>
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background:#eaf3ff;border:1px solid #72aaff;border-radius:14px;margin:16px 0 20px"><tr><td style="padding:18px 18px 17px">
 <div style="font-size:12px;font-weight:bold;letter-spacing:1px;color:#24589b">✓ LISENSI AKTIF</div>
 <div style="font-size:19px;font-weight:bold;color:#092e70;margin:8px 0 10px">Kode Lisensi Anda:</div>
 <div style="background:#083b91;color:#ffffff;border-radius:10px;padding:15px 10px;text-align:center;font-size:21px;line-height:1.4;font-weight:bold;letter-spacing:.5px;word-break:break-word">${esc(code)}</div>
 <div style="font-size:12px;line-height:1.6;color:#34527b;margin-top:10px">Simpan kode lisensi ini untuk aktivasi aplikasi. Lisensi permanen untuk 1 perangkat.</div>
 </td></tr></table>
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="margin:16px 0 8px"><tr><td>
 <a href="${safeApk}" style="display:block;text-align:center;text-decoration:none;background:#eaf3ff;border:2px solid #1769df;border-radius:13px;padding:17px 12px;color:#0756c8;font-size:20px;line-height:1.35;font-weight:800;letter-spacing:.3px">⬇ DOWNLOAD APLIKASI</a>
 </td></tr><tr><td style="height:12px;font-size:1px;line-height:1px">&nbsp;</td></tr><tr><td>
 <a href="${safeGuide}" style="display:block;text-align:center;text-decoration:none;background:#eaf3ff;border:2px solid #1769df;border-radius:13px;padding:17px 12px;color:#0756c8;font-size:20px;line-height:1.35;font-weight:800;letter-spacing:.3px">▤ DOWNLOAD PANDUAN</a>
 </td></tr></table>
 <div style="font-size:12px;line-height:1.5;text-align:center;color:#60738d;margin:8px 0 20px">Klik tulisan biru di atas untuk membuka tautan aplikasi atau panduan.</div>
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="border:1px solid #a8c9ff;border-radius:12px;margin:18px 0 18px"><tr><td colspan="5" style="background:#0b3c91;color:#ffffff;padding:11px 14px;border-radius:10px 10px 0 0;font-size:16px;font-weight:bold">⭐ Keunggulan Aplikasi</td></tr><tr>
 <td width="20%" align="center" style="padding:13px 4px;font-size:11px;line-height:1.5;color:#17345f">🏪<br><b>Kasir<br>UMKM</b></td>
 <td width="20%" align="center" style="padding:13px 4px;font-size:11px;line-height:1.5;color:#17345f">🔧<br><b>Layanan<br>Service HP</b></td>
 <td width="20%" align="center" style="padding:13px 4px;font-size:11px;line-height:1.5;color:#17345f">📊<br><b>Laporan<br>Lengkap</b></td>
 <td width="20%" align="center" style="padding:13px 4px;font-size:11px;line-height:1.5;color:#17345f">💾<br><b>Data Lokal<br>(Offline)</b></td>
 <td width="20%" align="center" style="padding:13px 4px;font-size:11px;line-height:1.5;color:#17345f">🛡️<br><b>Lisensi<br>Permanen</b></td>
 </tr></table>
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background:#fff5d8;border:1px solid #ffc83d;border-radius:12px;margin:18px 0"><tr><td style="padding:15px 16px">
 <div style="font-size:16px;font-weight:bold;color:#17345f">Butuh Bantuan?</div>
 <div style="font-size:13px;line-height:1.6;color:#3e4c60;margin-top:5px">Tim NEXORA DIGITAL siap membantu jika ada kendala instalasi, aktivasi, atau penggunaan aplikasi. Hubungi kami melalui kontak resmi tempat Anda melakukan pembelian.</div>
 </td></tr></table>
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background:#f5f8fc;border:1px solid #e0e8f2;border-radius:10px;margin:18px 0"><tr><td style="padding:14px 16px;font-size:12px;line-height:1.8;color:#52647b">
 <b style="font-size:14px;color:#173b70">Ringkasan Pesanan</b><br>
 Nomor pesanan: <b>${esc(order.id)}</b><br>Nama usaha: <b>${esc(order.store)}</b><br>
 Produk: NEXORA SERVICE &amp; KASIR HP<br>Lisensi: Permanen • 1 perangkat<br>
 Total pembayaran: <b>Rp${money}</b><br>Status: <b style="color:#16834b">LUNAS / TERVERIFIKASI</b>
 </td></tr></table>
 <p style="font-size:13px;line-height:1.7;color:#42556e;margin:20px 0 0">Terima kasih telah memilih NEXORA. Semoga sukses selalu dalam bisnis dan layanan Anda!</p>
 <p style="font-size:13px;line-height:1.7;color:#173b70;margin:12px 0 20px"><b>Salam sukses,<br>NEXORA DIGITAL</b></p>
 </td></tr>
 <tr><td style="background:#073b91;padding:19px 20px;text-align:center;color:#ffffff">
 <div style="font-size:18px;font-weight:bold;letter-spacing:1px">NEXORA DIGITAL</div>
 <div style="font-size:11px;line-height:1.6;color:#dceaff;margin-top:5px">Terima kasih atas kepercayaan Anda.<br>Email otomatis pengiriman lisensi NEXORA SERVICE &amp; KASIR HP.</div>
 </td></tr></table></td></tr></table></body></html>`;
}

async function isAdmin(req,env){
 const got=(req.headers.get("authorization")||"").replace(/^Bearer\s+/i,"").trim(), want=String(env.ADMIN_API_SECRET||"").trim();
 return !!got&&!!want&&(await sha(got))===(await sha(want));
}

function orderResultPage(title,message,success=false,orderId=""){
 const color=success?"#167447":"#b42318";
 return html(`<!doctype html><html lang="id"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="robots" content="noindex,nofollow"><title>${esc(title)} — NEXORA DIGITAL</title><style>body{font:16px Arial;background:#f1f5fa;color:#172b49;padding:20px}main{max-width:560px;margin:35px auto;background:white;padding:25px;border-radius:16px}h2{color:${color}}.id{padding:12px;background:#edf3ff;border-radius:9px;font-weight:bold}a{display:inline-block;margin-top:16px;background:#244b80;color:white;text-decoration:none;padding:12px 18px;border-radius:8px}</style><main><h2>${esc(title)}</h2><p>${esc(message)}</p>${orderId?`<p class="id">Nomor pesanan: ${esc(orderId)}</p>`:""}<a href="/order">KEMBALI KE FORM PEMBELIAN</a></main></html>`);
}

function formPage(){
return `<!doctype html><html lang="id"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="robots" content="noindex,nofollow"><title>Pemesanan NEXORA SERVICE</title><style>*{box-sizing:border-box}body{margin:0;background:#f1f5fa;color:#172b49;font:15px Arial;padding:18px}main{max-width:560px;margin:20px auto;background:#fff;padding:24px;border-radius:18px;box-shadow:0 8px 30px #142d4a18}h1{color:#233d68;margin:0 0 5px}.sub{color:#66758b;line-height:1.5}.price{background:#edf3ff;border-radius:12px;padding:14px;margin:18px 0}.old{text-decoration:line-through;color:#8994a5}.now{font-size:27px;font-weight:bold;color:#1e5ca7}label{display:block;font-weight:bold;margin:14px 0 6px}input,select,textarea{width:100%;padding:12px;border:1px solid #cbd5e1;border-radius:9px;font-size:16px}button{width:100%;border:0;border-radius:9px;padding:14px;background:#244b80;color:white;font-size:16px;font-weight:bold;margin-top:18px}#msg{white-space:pre-wrap;line-height:1.5;margin-top:15px}.small{font-size:12px;color:#68778c}.hp{position:absolute;left:-9999px}</style><main><h1>NEXORA DIGITAL</h1><b>SERVICE & KASIR HP</b><p class="sub">Formulir pembelian aplikasi kasir dan manajemen servis HP. Lisensi permanen untuk satu perangkat.</p><div class="price"><div><span class="old">Rp279.000</span> &nbsp; HARGA NORMAL</div><div class="now">Rp179.000</div><b>HARGA LAUNCHING</b><p class="small">Sekali bayar • Lisensi permanen • 1 perangkat • Offline setelah aktivasi</p></div><form id="f" method="post" action="/v1/orders"><label>Nama lengkap</label><input name="name" required maxlength="100"><label>Nama toko / usaha</label><input name="store" required maxlength="100"><label>Email aktif</label><input name="email" type="email" required maxlength="160"><label>Nomor WhatsApp</label><input name="phone" required maxlength="30"><label>Asal pembelian</label><select name="source" required><option value="">Pilih</option><option>WhatsApp</option><option>Instagram</option><option>TikTok</option><option>Shopee</option><option>Tokopedia</option><option>Facebook</option><option>Lainnya</option></select><label>Nomor transaksi (jika ada)</label><input name="transaction" maxlength="100"><label>Catatan (opsional)</label><textarea name="note" rows="3" maxlength="500"></textarea><input class="hp" name="website" tabindex="-1" autocomplete="off"><label style="font-weight:normal"><input type="checkbox" required style="width:auto"> Saya memastikan data email dan WhatsApp benar serta memahami lisensi berlaku untuk satu perangkat.</label><button id="b">KIRIM FORM PEMBELIAN</button></form><div id="msg" role="status"></div><p class="small">Setelah formulir diterima, admin akan menghubungi Anda untuk konfirmasi pembayaran. Kode lisensi dikirim setelah pembayaran diverifikasi.</p></main><script>(function(){const f=document.getElementById('f'),b=document.getElementById('b'),m=document.getElementById('msg');if(!f||!b||!m)return;f.addEventListener('submit',async function(e){e.preventDefault();if(!f.reportValidity())return;b.disabled=true;b.textContent='MENGIRIM...';m.textContent='Mengirim formulir, mohon tunggu...';try{const data=Object.fromEntries(new FormData(f).entries());const response=await fetch('/v1/orders',{method:'POST',headers:{'content-type':'application/json','accept':'application/json'},body:JSON.stringify(data)});const raw=await response.text();let result={};try{result=JSON.parse(raw)}catch(_){throw Error('Server memberikan respons yang tidak dikenali. Data formulir tidak dihapus.')}if(!response.ok||!result.ok)throw Error(result.error||'Pesanan gagal dikirim. Data formulir masih tersedia; silakan coba lagi.');f.reset();m.textContent='Pesanan diterima. Nomor pesanan: '+result.order_id+'. Status: MENUNGGU PEMBAYARAN. Admin akan menghubungi Anda.'+(result.email_notice?'\\nNotifikasi pesanan juga telah dikirim ke admin.':'\\nNotifikasi email admin belum terkirim; pesanan tetap tersimpan.');}catch(err){m.textContent=err.message||'Koneksi gagal. Data formulir tidak dihapus.';}finally{b.disabled=false;b.textContent='KIRIM FORM PEMBELIAN';}});})();</script></html>`;
}
function adminPage(){
return `<!doctype html><html lang="id"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="robots" content="noindex,nofollow"><title>Admin Pesanan NEXORA</title><style>*{box-sizing:border-box}body{font:15px Arial;background:#f1f5fa;color:#18304f;padding:16px}main{max-width:900px;margin:auto;background:white;padding:20px;border-radius:14px}input,button{padding:11px;border-radius:8px;border:1px solid #ccd5df;font-size:15px}input{width:100%;margin:6px 0 12px}button{background:#244b80;color:white;border:0;margin:4px;cursor:pointer}.card{border:1px solid #dce3eb;padding:14px;border-radius:10px;margin:12px 0;overflow-wrap:anywhere}.muted{font-size:12px;color:#64748b}#msg{white-space:pre-wrap}</style><main><h2>NEXORA DIGITAL — ADMIN PESANAN</h2><p class="muted">Rahasia admin hanya dimasukkan di halaman ini. Jangan dibagikan kepada pembeli.</p><label>ADMIN_API_SECRET</label><input id="secret" type="password" autocomplete="off"><button id="load">MUAT PESANAN</button><div id="msg">Masukkan secret admin.</div><section id="list"></section></main><script>const $=x=>document.getElementById(x),headers=()=>({'content-type':'application/json','authorization':'Bearer '+$('secret').value.trim()}),esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));$('load').onclick=load;async function load(){ $('msg').textContent='Memuat...';try{const r=await fetch('/v1/admin/orders',{headers:headers()}),j=await r.json();if(!r.ok||!j.ok)throw Error(j.error||'Gagal');$('list').innerHTML=j.orders.map(o=>'<article class="card"><b>'+esc(o.id)+'</b> — '+esc(o.status)+'<p>'+esc(o.name)+' / '+esc(o.store)+'<br>'+esc(o.email)+' / '+esc(o.phone)+'<br>'+esc(o.source)+' | '+esc(o.transaction||'-')+'<br>Harga: Rp'+Number(o.price).toLocaleString('id-ID')+'<br>'+esc(o.created_at)+'<br>Catatan: '+esc(o.note||'-')+'</p>'+(o.status==='pending_payment'?'<button data-notify="'+esc(o.id)+'">KIRIM ULANG NOTIFIKASI ADMIN</button><button data-approve="'+esc(o.id)+'">VERIFIKASI PEMBAYARAN & TERBITKAN LISENSI</button>':'<p class="muted">Lisensi sudah diterbitkan. Email lisensi: '+esc(o.email_status||'-')+'<br>Update terakhir: '+esc(o.last_update_email_version||'-')+'<br>Waktu kirim: '+esc(o.last_update_email_sent_at||'-')+'</p><button data-update="'+esc(o.id)+'" style="background:#0874df">KIRIM EMAIL UPDATE TERBARU</button><label class="muted" for="code-'+esc(o.id)+'">Untuk kirim ulang email lisensi, masukkan kode lisensi lama</label><input id="code-'+esc(o.id)+'" type="password" autocomplete="off" placeholder="Kode lisensi lama"><button data-resend="'+esc(o.id)+'">KIRIM ULANG EMAIL LISENSI</button>')+'<div id="res-'+esc(o.id)+'"></div></article>').join('')||'Belum ada pesanan.';$('list').querySelectorAll('[data-approve]').forEach(b=>b.onclick=()=>approve(b.dataset.approve));$('list').querySelectorAll('[data-notify]').forEach(b=>b.onclick=()=>notifyAdmin(b.dataset.notify));$('list').querySelectorAll('[data-update]').forEach(b=>b.onclick=()=>sendUpdate(b.dataset.update));$('list').querySelectorAll('[data-resend]').forEach(b=>b.onclick=()=>{const id=b.dataset.resend,code=$('code-'+id).value.trim();if(!code){$('res-'+id).textContent='Masukkan kode lisensi yang sudah diterbitkan.';return;}if(!confirm('Kirim ulang email dengan lisensi yang sama? Tidak ada lisensi baru yang dibuat.'))return;resend(id,code);});$('msg').textContent='Jumlah pesanan: '+j.orders.length;}catch(e){$('msg').textContent=e.message;}}async function sendUpdate(id){const box=$('res-'+id);if(!confirm('Kirim email pemberitahuan update APK terbaru ke email pelanggan ini? Kode dan status lisensi tidak akan diubah.'))return;box.textContent='Mengirim email update...';try{const r=await fetch('/v1/admin/orders/send-update',{method:'POST',headers:headers(),body:JSON.stringify({order_id:id})}),j=await r.json();if(!r.ok||!j.ok)throw Error(j.error||'Gagal mengirim email update');box.textContent='Permintaan email update versi '+j.version+' berhasil dikirim ke layanan email.';await load();}catch(e){box.textContent='Email update belum terkirim: '+e.message;}}async function notifyAdmin(id){const box=$('res-'+id);if(!confirm('Kirim ulang pemberitahuan pesanan ini ke email admin?'))return;box.textContent='Mengirim notifikasi admin...';try{const r=await fetch('/v1/admin/orders/notify-admin',{method:'POST',headers:headers(),body:JSON.stringify({order_id:id})}),j=await r.json();if(!r.ok||!j.ok)throw Error(j.error||'Gagal mengirim notifikasi');box.textContent='Notifikasi admin berhasil dikirim.';}catch(e){box.textContent='Notifikasi belum terkirim: '+e.message;}}function code(){const a=new Uint8Array(4);crypto.getRandomValues(a);return 'NEXO-SERVICE-'+[...a].map(x=>x.toString(16).padStart(2,'0')).join('').toUpperCase().slice(0,4)+'-'+[...crypto.getRandomValues(new Uint8Array(2))].map(x=>x.toString(16).padStart(2,'0')).join('').toUpperCase();}async function resend(id,c){const box=$('res-'+id);box.textContent='Mengirim ulang email...';try{const r=await fetch('/v1/admin/orders/resend-email',{method:'POST',headers:headers(),body:JSON.stringify({order_id:id,code:c})}),j=await r.json();if(!r.ok||!j.ok)throw Error(j.error||'Gagal mengirim ulang');box.textContent='Email berhasil dikirim. Kode lisensi tetap sama.';}catch(e){box.textContent=e.message;}}async function approve(id){if(!confirm('Pastikan pembayaran Rp179.000 sudah diterima. Terbitkan lisensi permanen satu perangkat dan kirim email?'))return;const c=code(),box=$('res-'+id);box.textContent='Memproses...';try{const r=await fetch('/v1/admin/orders/approve',{method:'POST',headers:headers(),body:JSON.stringify({order_id:id,code:c})}),j=await r.json();if(!r.ok||!j.ok)throw Error(j.error||'Gagal');if(j.email_sent){box.textContent='Pembayaran disetujui. Lisensi diterbitkan dan email terkirim.';await load();}else{box.innerHTML='Lisensi diterbitkan, tetapi email gagal: '+esc(j.email_error||'Periksa konfigurasi Gmail.')+'<p>Kode lisensi (simpan): <b>'+esc(c)+'</b></p><button id="retry-'+esc(id)+'">KIRIM ULANG EMAIL</button>';document.getElementById('retry-'+id).onclick=()=>resend(id,c);}}catch(e){box.textContent=e.message;}};</script></html>`;
}
export async function handleOrderRoutes(request,env,url){
 const p=url.pathname;
 if(request.method==="GET"&&(p==="/order"||p==="/order/"))return html(formPage());
 if(request.method==="GET"&&(p==="/admin/orders"||p==="/admin/orders/"))return html(adminPage());
 if(request.method==="GET"&&(p==="/panduan"||p==="/panduan/"))return html(`<!doctype html>
<html lang="id"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Panduan Lengkap NEXORA SERVICE &amp; KASIR HP</title>
<style>
:root{--navy:#082f70;--blue:#075fc8;--pale:#edf5ff;--ink:#243650;--muted:#60718a;--line:#d8e5f5;--green:#137b50;--gold:#fff4d6}
*{box-sizing:border-box}body{margin:0;background:#f2f6fc;color:var(--ink);font:15px/1.72 Arial,Helvetica,sans-serif}
.wrap{max-width:920px;margin:24px auto;padding:0 14px 40px}.hero{background:linear-gradient(130deg,#082f70,#0877dc);color:#fff;padding:30px 26px;border-radius:20px;box-shadow:0 8px 26px #082f7022}
.brand{font-size:12px;letter-spacing:2px;font-weight:bold;color:#d9eaff}.hero h1{font-size:27px;line-height:1.25;margin:9px 0}.hero p{margin:7px 0 0;color:#e5f0ff}
.panel{background:#fff;border:1px solid var(--line);border-radius:16px;padding:20px;margin-top:16px;box-shadow:0 3px 14px #193c7010}
h2{color:var(--navy);font-size:21px;line-height:1.35;margin:0 0 10px}h3{color:#124b96;font-size:17px;margin:19px 0 6px}p{margin:7px 0 11px}ul,ol{padding-left:23px;margin:7px 0 12px}li{margin:4px 0}
a{color:#075fc8;font-weight:bold}.toc{display:grid;grid-template-columns:repeat(auto-fit,minmax(210px,1fr));gap:8px}.toc a{display:block;background:var(--pale);padding:10px 12px;border-radius:10px;text-decoration:none}
.note{background:#edf5ff;border-left:4px solid var(--blue);padding:12px 14px;border-radius:8px;margin:12px 0}.warn{background:var(--gold);border-left:4px solid #e2a900;padding:12px 14px;border-radius:8px;margin:12px 0}.ok{background:#eaf8f0;border-left:4px solid var(--green);padding:12px 14px;border-radius:8px;margin:12px 0}
table{width:100%;border-collapse:collapse;margin:10px 0;font-size:14px}th,td{border:1px solid var(--line);padding:9px;text-align:left;vertical-align:top}th{background:var(--pale);color:var(--navy)}
.tag{display:inline-block;background:#e8f2ff;color:#075fc8;border-radius:30px;padding:2px 9px;font-size:12px;font-weight:bold}
footer{text-align:center;color:var(--muted);font-size:12px;padding:22px 8px}
@media(max-width:600px){.wrap{margin:10px auto}.hero{padding:23px 18px}.hero h1{font-size:23px}.panel{padding:16px}table{font-size:12px}th,td{padding:7px}}
</style></head><body><main class="wrap">
<header class="hero"><div class="brand">NEXORA DIGITAL</div><h1>PANDUAN LENGKAP<br>SERVICE &amp; KASIR HP</h1><p>Panduan instalasi, aktivasi, penggunaan fitur, pengelolaan data, dan pencadangan.</p><p><span class="tag">Android</span> <span class="tag">Offline setelah aktivasi</span> <span class="tag">Database lokal SQLite</span></p></header>
<section class="panel"><h2>Selamat Datang di NEXORA</h2><p>NEXORA SERVICE &amp; KASIR HP membantu usaha servis ponsel dan penjualan sparepart/aksesori dalam satu aplikasi. Aplikasi menyediakan pencatatan tiket servis, data pelanggan, katalog barang, transaksi kasir, stok, pembayaran, laporan, serta backup dan pemulihan data.</p><div class="note"><b>Prinsip penyimpanan:</b> data operasional disimpan di database SQLite pada perangkat Android yang digunakan. Data tidak otomatis tersinkron ke cloud atau ke HP lain. Karena itu, backup berkala sangat penting.</div></section>
<section class="panel"><h2>Daftar Isi</h2><div class="toc">
<a href="#mulai">1. Instalasi &amp; aktivasi</a><a href="#akun">2. Akun Admin &amp; Kasir</a><a href="#beranda">3. Beranda / Dashboard</a><a href="#servis">4. Manajemen Servis HP</a><a href="#pelanggan">5. Data Pelanggan</a><a href="#barang">6. Kasir &amp; manajemen barang</a><a href="#produk">7. Produk &amp; kategori</a><a href="#stok">8. Stok &amp; pemeriksaan barang</a><a href="#transaksi">9. Transaksi &amp; struk</a><a href="#keuangan">10. Keuangan &amp; riwayat</a><a href="#laporan">11. Laporan &amp; ekspor</a><a href="#pengaturan">12. Identitas toko &amp; printer</a><a href="#backup">13. Backup &amp; restore</a><a href="#simpan">14. Penyimpanan data</a><a href="#masalah">15. Kendala umum &amp; keamanan</a></div></section>
<section class="panel" id="mulai"><h2>1. Instalasi &amp; Aktivasi</h2>
<h3>Instalasi aplikasi</h3><ol><li>Tekan tautan <b>DOWNLOAD APLIKASI</b> pada email resmi NEXORA.</li><li>Tunggu file APK selesai diunduh.</li><li>Buka file APK dari notifikasi unduhan atau folder Download.</li><li>Jika Android meminta izin memasang aplikasi dari sumber tersebut, aktifkan izin untuk aplikasi yang sedang digunakan, lalu lanjutkan pemasangan.</li><li>Buka aplikasi NEXORA SERVICE &amp; KASIR HP.</li></ol>
<h3>Aktivasi lisensi</h3><ol><li>Pastikan HP terhubung ke internet.</li><li>Masukkan kode lisensi yang dikirim melalui email. Perhatikan huruf, angka, dan tanda hubung.</li><li>Tekan <b>AKTIFKAN LISENSI</b> dan tunggu verifikasi server.</li><li>Jika berhasil, aplikasi akan melanjutkan ke halaman pembuatan akun atau login.</li></ol>
<div class="ok"><b>Jenis lisensi:</b> permanen, satu kali aktivasi, dan terikat pada satu perangkat. Aktivasi pertama memerlukan internet. Setelah aktivasi berhasil, fitur operasional dirancang dapat digunakan offline.</div>
<div class="warn">Jangan membagikan kode lisensi kepada orang lain. Jika berganti HP atau perlu melepas ikatan perangkat, hubungi layanan NEXORA. Jangan mencoba menerbitkan lisensi baru sendiri.</div></section>
<section class="panel" id="akun"><h2>2. Akun Admin &amp; Kasir</h2>
<p><b>Akun</b> adalah identitas pengguna yang dipakai untuk masuk ke aplikasi. <b>Admin</b> adalah pengelola utama, sedangkan <b>Kasir</b> adalah pengguna operasional dengan akses menu yang dibatasi.</p>
<table><tr><th>Peran</th><th>Kegunaan / akses</th></tr><tr><td>Admin</td><td>Mengelola data usaha, servis, barang, stok, keuangan, laporan, akun kasir, pengaturan, backup dan restore.</td></tr><tr><td>Kasir</td><td>Menggunakan menu operasional yang diizinkan, seperti Beranda, Kasir, Kasir Barang, Riwayat, Profil, dan Pemeriksaan Barang.</td></tr></table>
<h3>Membuat akun pertama</h3><p>Pada penggunaan pertama setelah lisensi aktif, buat akun admin dengan username, nama lengkap, dan kata sandi. Simpan kata sandi dengan aman.</p>
<h3>Membuat akun kasir</h3><p>Admin membuka menu <b>User &amp; Hak Akses</b>, lalu menambahkan akun kasir. Admin sebaiknya memberikan username dan kata sandi secara langsung kepada pegawai yang berwenang.</p>
<h3>Login / keluar</h3><p>Masukkan username dan kata sandi. Gunakan menu Keluar untuk mengakhiri sesi atau berganti akun. Keluar dari akun tidak menghapus database usaha.</p></section>
<section class="panel" id="beranda"><h2>3. Beranda / Dashboard</h2>
<p><b>Dashboard</b> berarti halaman ringkasan utama. Halaman ini membantu pemilik usaha melihat aktivitas servis dan pintasan menu tanpa membuka satu per satu.</p>
<ul><li><b>Identitas toko:</b> menampilkan nama/logo usaha yang sudah disimpan.</li><li><b>Servis Selesai / Siap Diambil:</b> menampilkan unit yang statusnya siap diambil dan ringkasan pekerjaan.</li><li><b>Pintasan menu:</b> akses cepat ke kasir, servis, pelanggan, laporan, dan pengaturan sesuai hak akses.</li><li><b>Ringkasan aktivitas:</b> membantu memantau servis yang selesai hari ini dan unit yang siap diambil.</li></ul>
<p>Dashboard membaca data dari database lokal. Angka dan daftar akan berubah mengikuti data yang dicatat di aplikasi.</p></section>
<section class="panel" id="servis"><h2>4. Manajemen Servis HP</h2>
<p><b>Manajemen Servis</b> adalah pencatatan perjalanan unit sejak diterima dari pelanggan sampai selesai dan diambil kembali.</p>
<h3>Istilah pada formulir servis</h3>
<table><tr><th>Istilah</th><th>Arti &amp; kegunaan</th></tr>
<tr><td>Tiket Servis</td><td>Nomor identitas pekerjaan servis agar unit mudah dicari dan dilacak.</td></tr>
<tr><td>Data Pelanggan</td><td>Nama dan nomor HP/WhatsApp pemilik unit untuk identifikasi dan komunikasi.</td></tr>
<tr><td>Data Unit</td><td>Jenis perangkat, merek, model, serta IMEI/serial bila diperlukan.</td></tr>
<tr><td>Keluhan</td><td>Masalah yang disampaikan pelanggan sebelum pemeriksaan.</td></tr>
<tr><td>Diagnosa / Hasil Pemeriksaan</td><td>Catatan teknisi mengenai penyebab atau kondisi perangkat. Isi hasil akhir sebelum unit dinyatakan siap diambil.</td></tr>
<tr><td>Teknisi</td><td>Nama petugas yang menangani pekerjaan.</td></tr>
<tr><td>Biaya Jasa</td><td>Ongkos pekerjaan teknisi, di luar harga sparepart.</td></tr>
<tr><td>Sparepart</td><td>Komponen pengganti. Komponen dari stok aplikasi dipilih dari daftar barang; komponen di luar stok dapat dicatat sebagai biaya manual.</td></tr>
<tr><td>DP / Uang Muka</td><td>Pembayaran awal dari pelanggan sebelum seluruh tagihan dilunasi.</td></tr>
<tr><td>Garansi (hari)</td><td>Durasi garansi servis yang dicatat pada tiket. Pastikan ketentuan garansi dijelaskan kepada pelanggan.</td></tr>
<tr><td>Foto Kondisi Unit</td><td>Dokumentasi foto perangkat saat diterima.</td></tr>
</table>
<h3>Alur kerja servis</h3><ol><li>Pilih <b>TERIMA UNIT SERVIS BARU</b>.</li><li>Isi data pelanggan dan perangkat dengan benar.</li><li>Catat keluhan, pemeriksaan awal, teknisi, biaya, DP, garansi, dan catatan tambahan.</li><li>Tambahkan foto kondisi unit bila diperlukan.</li><li>Simpan tiket, lalu buka detail tiket untuk memperbarui status dan informasi pekerjaan.</li><li>Perbarui status sesuai perkembangan pekerjaan.</li><li>Isi diagnosa/hasil akhir sebelum mengubah status menjadi <b>SIAP DIAMBIL</b>.</li><li>Catat pembayaran berikutnya pada detail tiket. Pastikan sisa tagihan sudah sesuai sebelum unit diserahkan.</li><li>Setelah pelanggan mengambil unit, ubah status menjadi <b>SUDAH DIAMBIL</b>.</li></ol>
<h3>Arti status servis</h3><table><tr><th>Status</th><th>Penjelasan</th></tr><tr><td>DITERIMA</td><td>Unit baru dicatat dan diterima toko.</td></tr><tr><td>DIPERIKSA</td><td>Unit sedang diperiksa untuk mengetahui kerusakan.</td></tr><tr><td>MENUNGGU SPAREPART</td><td>Pengerjaan menunggu komponen yang dibutuhkan.</td></tr><tr><td>DALAM PENGERJAAN</td><td>Teknisi sedang memperbaiki unit.</td></tr><tr><td>SIAP DIAMBIL</td><td>Perbaikan selesai dan hasil pemeriksaan akhir telah dicatat.</td></tr><tr><td>SUDAH DIAMBIL</td><td>Unit telah diserahkan kembali kepada pelanggan.</td></tr><tr><td>BATAL</td><td>Pekerjaan dibatalkan. Periksa catatan dan pembayaran sebelum menutup tiket.</td></tr></table>
<div class="note"><b>Penyimpanan:</b> tiket, data pelanggan yang dicatat pada tiket, perangkat, keluhan, diagnosa, teknisi, biaya, pembayaran, status, garansi, catatan, dan referensi foto disimpan dalam database lokal. Foto unit disalin ke penyimpanan internal aplikasi dan ikut disertakan dalam backup.</div></section>
<section class="panel" id="pelanggan"><h2>5. Data Pelanggan</h2>
<p><b>Data Pelanggan</b> merupakan daftar identitas pelanggan yang membantu toko menemukan dan menghubungi pemilik unit. Gunakan pencarian untuk menemukan catatan pelanggan yang tersedia.</p><p>Masukkan nama dan nomor kontak secara teliti saat menerima unit. Hindari memasukkan data yang tidak diperlukan. Riwayat servis tetap dapat dicari melalui nomor tiket, nama, nomor HP, atau informasi perangkat pada menu Manajemen Servis.</p>
<div class="note">Data pelanggan dan tiket servis tersimpan secara lokal di perangkat. Tidak ada sinkronisasi otomatis ke perangkat lain.</div></section>
<section class="panel" id="barang"><h2>6. Kasir &amp; Manajemen Barang</h2>
<p><b>Kasir</b> adalah menu untuk mencatat penjualan barang. <b>Katalog</b> adalah daftar produk yang bisa dipilih untuk dimasukkan ke keranjang.</p>
<h3>Langkah transaksi barang</h3><ol><li>Pastikan produk, harga jual, dan stok sudah dimasukkan oleh Admin.</li><li>Buka menu <b>Kasir &amp; Manajemen Barang</b>, lalu pilih Kasir.</li><li>Pilih kategori atau cari/pilih produk dari katalog bergambar.</li><li>Ketuk produk untuk menambahkannya ke keranjang. Jumlah dapat ditambah, dikurangi, atau dihapus.</li><li>Periksa total belanja, lalu tekan <b>Bayar / Selesaikan Transaksi</b>.</li><li>Masukkan uang yang diterima. Aplikasi menghitung kembalian; pastikan pembayaran mencukupi.</li><li>Selesaikan transaksi dan tampilkan/cetak struk jika diperlukan.</li></ol>
<h3>Barcode</h3><p><b>Barcode</b> adalah kode garis pada kemasan barang. Gunakan tombol Scan Barcode dengan Kamera dan arahkan kamera ke kode. Jika kamera tidak dapat membaca, pilih input barcode manual. Barcode harus lebih dahulu disimpan pada data produk agar dikenali. Jika belum terdaftar, Admin dapat mendaftarkan produk tersebut.</p>
<div class="note"><b>Penyimpanan:</b> transaksi yang telah diselesaikan, rincian barang, jumlah, harga, total, uang diterima, kembalian, waktu, dan nama kasir disimpan ke database lokal. Keranjang yang belum diselesaikan bukan transaksi final; selesaikan pembayaran agar transaksi tercatat.</div></section>
<section class="panel" id="produk"><h2>7. Produk &amp; Kategori</h2>
<p><b>Produk</b> adalah barang yang dijual atau digunakan sebagai sparepart. <b>Kategori</b> adalah kelompok untuk merapikan katalog, misalnya Makanan, Minuman, Sparepart, Aksesoris, atau Hardware.</p>
<table><tr><th>Kolom</th><th>Arti &amp; kegunaan</th></tr><tr><td>Nama Produk</td><td>Nama barang yang tampil di katalog dan transaksi.</td></tr><tr><td>Kategori</td><td>Kelompok produk agar mudah disaring.</td></tr><tr><td>Barcode</td><td>Kode unik untuk pencarian atau pemindaian barang.</td></tr><tr><td>Harga Modal</td><td>Biaya perolehan barang bagi usaha.</td></tr><tr><td>Harga Jual</td><td>Harga yang dibebankan kepada pelanggan.</td></tr><tr><td>Stok</td><td>Jumlah barang yang tersedia.</td></tr><tr><td>Foto Produk</td><td>Gambar untuk memudahkan identifikasi barang di katalog.</td></tr></table>
<p>Admin dapat menambah, mengedit, mencari, menghapus produk, mengelola kategori, dan mengekspor data produk ke Excel. Pastikan harga dan stok diperiksa sebelum transaksi.</p>
<div class="note"><b>Penyimpanan:</b> nama, kategori, barcode, harga modal, harga jual, jumlah stok, dan lokasi foto produk disimpan secara lokal. Foto disimpan pada penyimpanan internal aplikasi dan termasuk dalam file backup.</div></section>
<section class="panel" id="stok"><h2>8. Stok &amp; Pemeriksaan Barang</h2>
<h3>Stok</h3><p><b>Stok</b> adalah jumlah persediaan barang yang masih tersedia. Menu stok dipakai untuk mencatat barang masuk, barang keluar, dan penyesuaian/pemeriksaan persediaan. Catat alasan dan jumlah secara benar agar riwayat perubahan dapat ditelusuri.</p>
<p><b>Stok Masuk</b> menambah jumlah persediaan, misalnya saat toko membeli barang. <b>Stok Keluar</b> mengurangi persediaan untuk pemakaian atau keperluan lain. Penjualan melalui kasir juga memengaruhi stok sesuai barang yang terjual.</p>
<h3>Pemeriksaan Barang / Barang Tidak Layak Jual</h3><p>Menu ini digunakan untuk mencatat barang rusak, cacat, atau tidak layak dijual. Kasir dapat mengajukan jumlah dan alasan. Pengurangan stok menunggu persetujuan Admin. Admin memeriksa catatan lalu menyetujui atau menolak pengajuan.</p>
<div class="note"><b>Penyimpanan:</b> saldo stok, catatan pergerakan masuk/keluar, jumlah sebelum dan sesudah, alasan, tanggal, pengguna, serta catatan pemeriksaan disimpan pada database lokal.</div></section>
<section class="panel" id="transaksi"><h2>9. Transaksi, Pembayaran &amp; Struk</h2>
<p><b>Transaksi</b> adalah catatan penjualan yang sudah diselesaikan. <b>Invoice</b> adalah nomor bukti transaksi. <b>Uang diterima</b> merupakan nominal pembayaran pelanggan, sedangkan <b>kembalian</b> adalah selisih uang diterima dengan total belanja.</p>
<p>Periksa nama barang, kuantitas, harga, dan total sebelum menyelesaikan pembayaran. Setelah transaksi tersimpan, buka riwayat untuk melihat detail transaksi.</p>
<h3>Cetak struk</h3><p>Struk adalah bukti ringkas transaksi. Aplikasi menyediakan pratinjau dan layanan cetak Android. Untuk printer Bluetooth, pasangkan printer melalui pengaturan Bluetooth Android terlebih dahulu, kemudian pilih perangkat yang tersedia pada menu printer. Hasil cetak bergantung pada kompatibilitas printer, ukuran kertas, dan layanan cetak perangkat.</p>
<div class="warn">Printer Bluetooth tidak otomatis terhubung hanya dengan menyalakan Bluetooth. Pastikan printer mendukung koneksi dan bahasa/perintah cetak yang digunakan aplikasi. Lakukan uji cetak sebelum melayani pelanggan.</div></section>
<section class="panel" id="keuangan"><h2>10. Keuangan &amp; Riwayat</h2>
<h3>Riwayat Transaksi</h3><p>Riwayat adalah daftar transaksi yang telah disimpan. Gunakan untuk meninjau invoice, waktu transaksi, barang, nilai pembayaran, dan nama kasir.</p>
<h3>Pengeluaran</h3><p>Pengeluaran adalah uang usaha yang digunakan untuk biaya operasional, misalnya pembelian perlengkapan atau biaya toko. Catat nominal dan keterangan agar arus uang lebih mudah dipantau.</p>
<h3>Saldo Laci</h3><p>Saldo Laci adalah catatan uang tunai yang masuk atau keluar dari laci kas. Fitur ini membantu mencatat setoran, pengambilan, atau penyesuaian uang kas. Isi jenis, nominal, keterangan, dan pengguna dengan benar.</p>
<div class="note">Catatan pengeluaran dan saldo laci merupakan catatan terpisah dari transaksi penjualan. Cocokkan secara rutin dengan uang fisik dan bukti transaksi.</div></section>
<section class="panel" id="laporan"><h2>11. Laporan &amp; Ekspor Data</h2>
<p><b>Laporan</b> merangkum aktivitas penjualan menurut periode hari, bulan, dan tahun. Admin dapat mengekspor data untuk pengarsipan atau pengolahan lebih lanjut.</p>
<ul><li><b>Excel (.xlsx):</b> format lembar kerja yang dapat dibuka pada aplikasi spreadsheet yang kompatibel. Tersedia ekspor laporan dan data produk.</li><li><b>CSV:</b> format teks bertabel yang dapat dibuka dengan aplikasi spreadsheet atau editor teks.</li><li><b>PDF:</b> format dokumen untuk dibaca, dicetak, atau dibagikan.</li><li><b>Ekspor pemeriksaan:</b> Admin dapat mengekspor data pemeriksaan barang sesuai menu yang tersedia.</li></ul>
<h3>Cara menyimpan hasil ekspor</h3><ol><li>Buka menu Laporan atau menu ekspor terkait.</li><li>Pilih format yang tersedia, misalnya Excel, CSV, atau PDF.</li><li>Pilih folder tujuan melalui pemilih file Android.</li><li>Berikan nama file yang mudah dikenali dan simpan.</li><li>Buka file hasil ekspor untuk memastikan isinya sesuai.</li></ol>
<div class="note">File ekspor adalah salinan laporan pada saat ekspor dilakukan. Jika ada transaksi baru, ekspor ulang agar file laporan terbaru ikut memuat data tersebut. File ekspor tidak menggantikan backup database lengkap.</div></section>
<section class="panel" id="pengaturan"><h2>12. Identitas Toko, Printer &amp; Tentang Aplikasi</h2>
<h3>Identitas Toko</h3><p>Identitas toko berisi nama usaha, alamat, nomor telepon, dan logo. Informasi ini membantu menampilkan identitas usaha pada bagian aplikasi dan struk yang mendukungnya. Periksa ejaan dan nomor kontak sebelum menyimpan.</p>
<h3>Printer</h3><p>Pengaturan printer membantu memilih atau menguji perangkat cetak. Printer Android menggunakan layanan cetak sistem; printer Bluetooth harus sudah dipasangkan dan kompatibel.</p>
<h3>Tentang Aplikasi</h3><p>Menampilkan identitas produk NEXORA DIGITAL dan informasi paket/lisensi aplikasi.</p>
<h3>Profil &amp; Lisensi</h3><p>Menampilkan akun yang sedang masuk, peran pengguna, informasi penyimpanan lokal, serta status lisensi aktif.</p></section>
<section class="panel" id="backup"><h2>13. Backup &amp; Restore Database</h2>
<p><b>Backup</b> berarti membuat salinan cadangan data. <b>Restore</b> berarti memulihkan data dari file cadangan. Gunakan fitur ini secara berkala, terutama sebelum mengganti HP, memperbaiki sistem, atau melakukan reset perangkat.</p>
<h3>Cara membuat backup</h3><ol><li>Masuk sebagai Admin.</li><li>Buka menu Pengaturan.</li><li>Pilih <b>Backup Database Teknis</b>.</li><li>Pilih lokasi penyimpanan file melalui pemilih dokumen Android.</li><li>Buat kata sandi backup minimal 8 karakter dan masukkan ulang dengan sama.</li><li>Tekan Enkripsi &amp; Simpan.</li><li>Simpan file backup berekstensi <b>.nxb</b> di lokasi aman, sebaiknya salin ke media lain yang terlindungi.</li></ol>
<div class="ok"><b>Perlindungan backup:</b> file backup dienkripsi menggunakan AES-256-GCM. Kata sandi diproses dengan PBKDF2-HMAC-SHA256 (dengan fallback kompatibilitas bila algoritma tersebut tidak tersedia). Tanpa kata sandi yang benar, backup tidak dapat dipulihkan.</div>
<h3>Data apa yang ikut dicadangkan?</h3><ul><li>Database operasional SQLite, termasuk data produk, kategori, transaksi, pelanggan/tiket servis, pembayaran, stok, pengeluaran, akun lokal, dan pengaturan toko yang tersimpan di database.</li><li>File foto yang dikelola dalam folder gambar internal aplikasi, seperti foto produk, logo toko, dan foto unit servis.</li></ul>
<h3>Cara melakukan restore</h3><ol><li>Pastikan file backup NEXORA (.nxb) tersedia dan kata sandinya diketahui.</li><li>Masuk sebagai Admin, buka Pengaturan, lalu pilih <b>Restore Database Teknis</b>.</li><li>Baca peringatan bahwa restore akan mengganti database lokal saat ini.</li><li>Jika belum memiliki backup terbaru, batalkan dan buat backup terlebih dahulu.</li><li>Pilih file .nxb, masukkan kata sandi yang digunakan saat backup, lalu pilih Dekripsi &amp; Pulihkan.</li><li>Tunggu proses selesai dan periksa beberapa data penting.</li></ol>
<div class="warn"><b>Perhatian:</b> Restore mengganti database lokal saat ini dengan isi backup. Data yang dibuat setelah tanggal backup dapat hilang. Selalu buat backup baru sebelum restore. Jangan menghapus aplikasi atau folder data sebelum backup dipastikan tersimpan dan dapat diakses. Jangan lupa kata sandi backup karena NEXORA tidak dapat membukanya tanpa kata sandi tersebut.</div>
<p><b>Backup bukan sinkronisasi:</b> membuat file cadangan tidak otomatis mengirim data ke NEXORA atau menyinkronkannya ke HP lain. Pengguna bertanggung jawab menyimpan file backup dan kata sandinya dengan aman.</p></section>
<section class="panel" id="simpan"><h2>14. Penjelasan Penyimpanan Data</h2>
<table><tr><th>Jenis data</th><th>Lokasi / cara penyimpanan</th><th>Catatan penting</th></tr>
<tr><td>Produk, kategori, harga, stok</td><td>Database SQLite lokal pada perangkat</td><td>Masuk dalam backup database.</td></tr>
<tr><td>Transaksi &amp; detail pembayaran</td><td>Database SQLite lokal</td><td>Transaksi tercatat setelah diselesaikan.</td></tr>
<tr><td>Tiket servis &amp; pembayaran servis</td><td>Database SQLite lokal</td><td>Foto terkait ikut backup jika tersimpan di folder gambar aplikasi.</td></tr>
<tr><td>Foto produk, foto unit, logo</td><td>File pada penyimpanan internal aplikasi; referensinya dicatat di database</td><td>Ikut backup melalui fitur Backup Database Teknis.</td></tr>
<tr><td>Akun pengguna</td><td>Database lokal; kata sandi disimpan sebagai hash dan salt</td><td>Jangan membagikan kata sandi.</td></tr>
<tr><td>Status aktivasi lisensi</td><td>Penyimpanan privat aplikasi dan verifikasi server saat aktivasi</td><td>Aktivasi pertama membutuhkan internet; lisensi satu perangkat.</td></tr>
<tr><td>File Excel / CSV / PDF</td><td>Folder yang dipilih pengguna saat ekspor</td><td>Salinan laporan, bukan database aktif.</td></tr>
<tr><td>File backup .nxb</td><td>Lokasi yang dipilih pengguna pada Android</td><td>Terenkripsi dan memerlukan kata sandi.</td></tr></table>
<div class="note"><b>Apakah data tersimpan saat offline?</b> Ya. Operasional yang menyimpan data ke database dilakukan pada perangkat, sehingga internet tidak diperlukan untuk pencatatan harian setelah lisensi aktif. Internet diperlukan saat aktivasi lisensi awal. Data lokal tidak otomatis masuk ke cloud.</div>
<div class="warn"><b>Jika HP hilang/rusak, aplikasi dihapus, atau perangkat di-reset:</b> data lokal dapat ikut hilang. Backup .nxb yang tersimpan di luar perangkat menjadi cara pemulihan utama. Buat backup rutin dan simpan salinannya di tempat aman.</div></section>
<section class="panel" id="masalah"><h2>15. Kendala Umum &amp; Keamanan</h2>
<h3>Aktivasi gagal</h3><p>Periksa koneksi internet, format kode lisensi, dan pastikan tidak ada salah ketik. Jika muncul pesan bahwa lisensi sudah terikat pada perangkat lain, hubungi NEXORA untuk pemeriksaan.</p>
<h3>Barcode tidak terbaca</h3><p>Pastikan izin kamera diberikan, pencahayaan cukup, barcode tidak rusak, dan kode sudah didaftarkan pada produk. Alternatifnya, masukkan barcode secara manual.</p>
<h3>Printer tidak mencetak</h3><p>Periksa daya dan kertas printer, koneksi/pairing Bluetooth, izin perangkat, serta kompatibilitas layanan cetak. Coba cetak halaman uji atau gunakan layanan cetak Android bila tersedia.</p>
<h3>Foto tidak tampil</h3><p>Pastikan foto berhasil dipilih dan disimpan pada formulir. Bila ada foto lama yang bermasalah, pilih ulang foto tersebut lalu buat backup baru.</p>
<h3>Ekspor atau backup gagal</h3><p>Pastikan ruang penyimpanan cukup, folder tujuan dapat ditulis, dan proses penyimpanan tidak dibatalkan. Coba lokasi lain yang tersedia.</p>
<h3>Praktik keamanan</h3><ul><li>Gunakan kata sandi akun yang tidak mudah ditebak.</li><li>Jangan berikan akses Admin kepada semua pegawai.</li><li>Jangan membagikan kode lisensi, kata sandi akun, atau kata sandi backup.</li><li>Periksa kembali nominal transaksi, pembayaran servis, dan stok sebelum menyimpan.</li><li>Buat backup rutin dan setelah perubahan data penting.</li><li>Simpan backup di tempat aman yang terpisah dari HP operasional.</li></ul>
<div class="ok"><b>Butuh bantuan?</b> Hubungi NEXORA DIGITAL melalui kontak resmi tempat pembelian. Sertakan penjelasan kendala dan tangkapan layar yang tidak menampilkan kode lisensi, kata sandi, atau data pribadi pelanggan.</div></section>
<footer><b>NEXORA DIGITAL</b><br>Teknologi Mudah, Bisnis Lebih Maju.<br>Panduan pengguna NEXORA SERVICE &amp; KASIR HP</footer>
</main></body></html>`);


 if(request.method==="POST"&&p==="/v1/orders"){
  if(!env.LICENSES)return json({ok:false,error:"Penyimpanan Cloudflare KV LICENSES belum tersedia."},503);
  const contentType=request.headers.get("content-type")||"";
  const wantsHtml=!contentType.toLowerCase().includes("application/json");
  const reply=(data,status=200)=>wantsHtml?orderResultPage(status<400?"Formulir diterima":"Formulir belum berhasil",data.error||"Pesanan Anda telah diterima dan disimpan. Admin akan menghubungi Anda.",status<400,data.order_id||""):json(data,status);
  let d=null;
  try{
   if(contentType.toLowerCase().includes("application/json"))d=await request.json();
   else if(contentType.toLowerCase().includes("application/x-www-form-urlencoded")||contentType.toLowerCase().includes("multipart/form-data"))d=Object.fromEntries((await request.formData()).entries());
  }catch(_){d=null;}
  if(!d)return reply({ok:false,error:"Data formulir tidak valid. Silakan kembali dan periksa isian."},400);
  const name=String(d.name||"").trim(),store=String(d.store||"").trim(),email=String(d.email||"").trim().toLowerCase(),phone=String(d.phone||"").trim(),source=String(d.source||"").trim();
  if(d.website)return reply({ok:false,error:"Permintaan tidak valid."},400);
  if(!name||!store||name.length>100||store.length>100||email.length>160||!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)||phone.replace(/\D/g,"").length<8||phone.length>30||!["WhatsApp","Instagram","TikTok","Shopee","Tokopedia","Facebook","Lainnya"].includes(source))return reply({ok:false,error:"Mohon periksa nama, email, nomor WhatsApp, dan asal pembelian."},400);
  const order={id:id(),name,store,email,phone,source,transaction:String(d.transaction||"").slice(0,100),note:String(d.note||"").slice(0,500),price:179000,status:"pending_payment",created_at:new Date().toISOString(),email_status:"not_sent"};
  await env.LICENSES.put("order:"+order.id,JSON.stringify(order));
  let email_notice=false,email_error="";
  if(env.OWNER_EMAIL){try{await send(env,env.OWNER_EMAIL,"Pesanan Baru NEXORA SERVICE — "+order.id,`<h2>Pesanan baru NEXORA SERVICE & KASIR HP</h2><p>Nomor: <b>${esc(order.id)}</b><br>Nama: ${esc(name)}<br>Usaha: ${esc(store)}<br>Email: ${esc(email)}<br>WhatsApp: ${esc(phone)}<br>Sumber: ${esc(source)}<br>No. transaksi: ${esc(order.transaction||"-")}<br>Harga: Rp179.000</p><p>Verifikasi pembayaran di panel admin sebelum menerbitkan lisensi.</p>`);email_notice=true;}catch(e){email_error=String(e.message||e).slice(0,200);}}
  order.email_status=email_notice?"sent":"failed";order.email_error=email_error;order.email_notice_attempted_at=new Date().toISOString();await env.LICENSES.put("order:"+order.id,JSON.stringify(order));
  return reply({ok:true,order_id:order.id,status:order.status,email_notice,email_error},201);
 }
 if(request.method==="GET"&&p==="/v1/admin/orders"){
  if(!await isAdmin(request,env))return json({ok:false,error:"Akses ditolak."},401);
  const keys=await env.LICENSES.list({prefix:"order:",limit:100}),orders=[];
  for(const k of keys.keys){const o=await env.LICENSES.get(k.name,"json");if(o)orders.push(o);}
  orders.sort((a,b)=>b.created_at.localeCompare(a.created_at));return json({ok:true,orders});
 }
 if(request.method==="POST"&&p==="/v1/admin/orders/notify-admin"){
  if(!await isAdmin(request,env))return json({ok:false,error:"Akses ditolak."},401);
  const d=await request.json().catch(()=>null),orderId=String(d?.order_id||"");
  const order=await env.LICENSES.get("order:"+orderId,"json");
  if(!order||order.status!=="pending_payment")return json({ok:false,error:"Pesanan menunggu pembayaran tidak ditemukan."},404);
  try{
   if(!env.OWNER_EMAIL)throw Error("OWNER_EMAIL belum dikonfigurasi.");
   const body="<h2>Pesanan menunggu pembayaran</h2><p>Nomor: <b>"+esc(order.id)+"</b><br>Nama: "+esc(order.name)+"<br>Usaha: "+esc(order.store)+"<br>Email: "+esc(order.email)+"<br>WhatsApp: "+esc(order.phone)+"<br>Harga: Rp179.000<br>Status: MENUNGGU PEMBAYARAN</p><p>Silakan hubungi pelanggan untuk konfirmasi pembayaran. Jangan terbitkan lisensi sebelum pembayaran diterima.</p>";
   await send(env,env.OWNER_EMAIL,"Pengingat Pesanan NEXORA SERVICE — "+order.id,body);
   order.email_status="sent";order.email_error="";order.email_notice_attempted_at=new Date().toISOString();await env.LICENSES.put("order:"+order.id,JSON.stringify(order));
   return json({ok:true,email_sent:true,order_id:order.id});
  }catch(e){order.email_status="failed";order.email_error=String(e.message||e).slice(0,250);order.email_notice_attempted_at=new Date().toISOString();await env.LICENSES.put("order:"+order.id,JSON.stringify(order));return json({ok:false,error:order.email_error},502);}
 }
 if(request.method==="POST"&&p==="/v1/admin/orders/send-update"){
  if(!await isAdmin(request,env))return json({ok:false,error:"Akses ditolak."},401);
  const d=await request.json().catch(()=>null),orderId=String(d?.order_id||"");
  if(!/^NXS-[0-9]{8}-[A-F0-9]{6}$/.test(orderId))return json({ok:false,error:"Nomor pesanan tidak valid."},400);
  const key="order:"+orderId,order=await env.LICENSES.get(key,"json");
  if(!order)return json({ok:false,error:"Pesanan tidak ditemukan."},404);
  try{
   const result=await sendUpdateToOrder(env,order,key);
   return json({ok:true,email_sent:true,version:result.version,message:"Email pemberitahuan update berhasil diserahkan ke layanan email."});
  }catch(e){
   order.last_update_email_error=String(e?.message||e).slice(0,240);
   order.last_update_email_attempt_at=new Date().toISOString();
   await env.LICENSES.put(key,JSON.stringify(order));
   return json({ok:false,error:order.last_update_email_error},502);
  }
 }
 if(request.method==="POST"&&p==="/v1/admin/orders/resend-email"){if(!await isAdmin(request,env))return json({ok:false,error:"Akses ditolak."},401);const d=await request.json().catch(()=>null),orderId=String(d?.order_id||""),code=String(d?.code||"").toUpperCase();const order=await env.LICENSES.get("order:"+orderId,"json");if(!order||order.status!=="issued"||!order.license_code_hash)return json({ok:false,error:"Lisensi pesanan tidak ditemukan."},404);if(await sha(code)!==order.license_code_hash)return json({ok:false,error:"Kode lisensi tidak cocok."},403);try{const apk=String(env.SERVICE_APK_URL||"").trim(),guide=String(env.SERVICE_GUIDE_URL||"").trim();if(!apk||!guide)throw Error("SERVICE_APK_URL dan SERVICE_GUIDE_URL belum dikonfigurasi.");await send(env,order.email,"Pengiriman Ulang — Lisensi NEXORA SERVICE "+order.id,licenseEmail(order,code,apk,guide,true));order.email_status="sent";order.email_error="";order.email_sent_at=new Date().toISOString();await env.LICENSES.put("order:"+order.id,JSON.stringify(order));return json({ok:true,email_sent:true});}catch(e){order.email_status="failed";order.email_error=String(e.message||e).slice(0,250);await env.LICENSES.put("order:"+order.id,JSON.stringify(order));return json({ok:false,error:order.email_error},502);}}
 if(request.method==="POST"&&p==="/v1/admin/orders/approve"){
  if(!await isAdmin(request,env))return json({ok:false,error:"Akses ditolak."},401);
  const d=await request.json().catch(()=>null),orderId=String(d?.order_id||""),code=String(d?.code||"").toUpperCase();
  if(!/^NEXO-SERVICE-[A-F0-9]{4}-[A-F0-9]{4}$/.test(code))return json({ok:false,error:"Format kode lisensi tidak valid."},400);
  const order=await env.LICENSES.get("order:"+orderId,"json");if(!order)return json({ok:false,error:"Pesanan tidak ditemukan."},404);
  if(order.status!=="pending_payment")return json({ok:false,error:"Pesanan sudah diproses atau bukan menunggu pembayaran."},409);
  const licenseKey="license:"+await sha(code);if(await env.LICENSES.get(licenseKey))return json({ok:false,error:"Kode lisensi sudah digunakan."},409);
  const storeId=order.store.toUpperCase().replace(/[^A-Z0-9_-]/g,"-").slice(0,40)||"NEXORA-SERVICE";
  const license={code_hash:await sha(code),store_id:storeId,package:"SERVICE",status:"active",permanent:true,max_devices:1,device_id:null,device_token_hash:null,created_at:new Date().toISOString(),order_id:order.id};
  await env.LICENSES.put(licenseKey,JSON.stringify(license));
  order.status="issued";order.approved_at=new Date().toISOString();order.email_status="failed";order.license_code_hash=await sha(code);
  await env.LICENSES.put("order:"+order.id,JSON.stringify(order));
  let email_sent=false,email_error="";
  try{
   const apk=String(env.SERVICE_APK_URL||"").trim(),guide=String(env.SERVICE_GUIDE_URL||"").trim();
   if(!apk||!guide)throw Error("SERVICE_APK_URL dan SERVICE_GUIDE_URL belum dikonfigurasi.");
   await send(env,order.email,"Lisensi NEXORA SERVICE & KASIR HP — "+order.id,licenseEmail(order,code,apk,guide,false));
   email_sent=true;order.email_status="sent";
  }catch(e){email_error=String(e.message||e).slice(0,250);order.email_error=email_error;}
  order.email_sent_at=email_sent?new Date().toISOString():null;await env.LICENSES.put("order:"+order.id,JSON.stringify(order));
  return json({ok:true,order_id:order.id,email_sent,email_error,license_issued:true});
 }
 return null;
}
