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
 return \`<!doctype html><html lang="id"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"></head>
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
 <p style="font-size:15px;line-height:1.65;margin:0 0 18px;color:#18243a">Terima kasih <b>\${title.toLowerCase()}</b>, <b>\${esc(order.name)}</b>. Pembayaran Anda telah diverifikasi. Berikut kode lisensi dan tautan untuk mulai menggunakan NEXORA SERVICE &amp; KASIR HP.</p>
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background:#eaf3ff;border:1px solid #72aaff;border-radius:14px;margin:16px 0 20px"><tr><td style="padding:18px 18px 17px">
 <div style="font-size:12px;font-weight:bold;letter-spacing:1px;color:#24589b">✓ LISENSI AKTIF</div>
 <div style="font-size:19px;font-weight:bold;color:#092e70;margin:8px 0 10px">Kode Lisensi Anda:</div>
 <div style="background:#083b91;color:#ffffff;border-radius:10px;padding:15px 10px;text-align:center;font-size:21px;line-height:1.4;font-weight:bold;letter-spacing:.5px;word-break:break-word">\${esc(code)}</div>
 <div style="font-size:12px;line-height:1.6;color:#34527b;margin-top:10px">Simpan kode lisensi ini untuk aktivasi aplikasi. Lisensi permanen untuk 1 perangkat.</div>
 </td></tr></table>
 <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="margin:16px 0 8px"><tr><td>
 <a href="\${safeApk}" style="display:block;text-align:center;text-decoration:none;background:#eaf3ff;border:2px solid #1769df;border-radius:13px;padding:17px 12px;color:#0756c8;font-size:20px;line-height:1.35;font-weight:800;letter-spacing:.3px">⬇ DOWNLOAD APLIKASI</a>
 </td></tr><tr><td style="height:12px;font-size:1px;line-height:1px">&nbsp;</td></tr><tr><td>
 <a href="\${safeGuide}" style="display:block;text-align:center;text-decoration:none;background:#eaf3ff;border:2px solid #1769df;border-radius:13px;padding:17px 12px;color:#0756c8;font-size:20px;line-height:1.35;font-weight:800;letter-spacing:.3px">▤ DOWNLOAD PANDUAN</a>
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
 Nomor pesanan: <b>\${esc(order.id)}</b><br>Nama usaha: <b>\${esc(order.store)}</b><br>
 Produk: NEXORA SERVICE &amp; KASIR HP<br>Lisensi: Permanen • 1 perangkat<br>
 Total pembayaran: <b>Rp\${money}</b><br>Status: <b style="color:#16834b">LUNAS / TERVERIFIKASI</b>
 </td></tr></table>
 <p style="font-size:13px;line-height:1.7;color:#42556e;margin:20px 0 0">Terima kasih telah memilih NEXORA. Semoga sukses selalu dalam bisnis dan layanan Anda!</p>
 <p style="font-size:13px;line-height:1.7;color:#173b70;margin:12px 0 20px"><b>Salam sukses,<br>NEXORA DIGITAL</b></p>
 </td></tr>
 <tr><td style="background:#073b91;padding:19px 20px;text-align:center;color:#ffffff">
 <div style="font-size:18px;font-weight:bold;letter-spacing:1px">NEXORA DIGITAL</div>
 <div style="font-size:11px;line-height:1.6;color:#dceaff;margin-top:5px">Terima kasih atas kepercayaan Anda.<br>Email otomatis pengiriman lisensi NEXORA SERVICE &amp; KASIR HP.</div>
 </td></tr></table></td></tr></table></body></html>\`;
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
return `<!doctype html><html lang="id"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="robots" content="noindex,nofollow"><title>Admin Pesanan NEXORA</title><style>*{box-sizing:border-box}body{font:15px Arial;background:#f1f5fa;color:#18304f;padding:16px}main{max-width:900px;margin:auto;background:white;padding:20px;border-radius:14px}input,button{padding:11px;border-radius:8px;border:1px solid #ccd5df;font-size:15px}input{width:100%;margin:6px 0 12px}button{background:#244b80;color:white;border:0;margin:4px;cursor:pointer}.card{border:1px solid #dce3eb;padding:14px;border-radius:10px;margin:12px 0;overflow-wrap:anywhere}.muted{font-size:12px;color:#64748b}#msg{white-space:pre-wrap}</style><main><h2>NEXORA DIGITAL — ADMIN PESANAN</h2><p class="muted">Rahasia admin hanya dimasukkan di halaman ini. Jangan dibagikan kepada pembeli.</p><label>ADMIN_API_SECRET</label><input id="secret" type="password" autocomplete="off"><button id="load">MUAT PESANAN</button><div id="msg">Masukkan secret admin.</div><section id="list"></section></main><script>const $=x=>document.getElementById(x),headers=()=>({'content-type':'application/json','authorization':'Bearer '+$('secret').value.trim()}),esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));$('load').onclick=load;async function load(){ $('msg').textContent='Memuat...';try{const r=await fetch('/v1/admin/orders',{headers:headers()}),j=await r.json();if(!r.ok||!j.ok)throw Error(j.error||'Gagal');$('list').innerHTML=j.orders.map(o=>'<article class="card"><b>'+esc(o.id)+'</b> — '+esc(o.status)+'<p>'+esc(o.name)+' / '+esc(o.store)+'<br>'+esc(o.email)+' / '+esc(o.phone)+'<br>'+esc(o.source)+' | '+esc(o.transaction||'-')+'<br>Harga: Rp'+Number(o.price).toLocaleString('id-ID')+'<br>'+esc(o.created_at)+'<br>Catatan: '+esc(o.note||'-')+'</p>'+(o.status==='pending_payment'?'<button data-notify="'+esc(o.id)+'">KIRIM ULANG NOTIFIKASI ADMIN</button><button data-approve="'+esc(o.id)+'">VERIFIKASI PEMBAYARAN & TERBITKAN LISENSI</button>':'<p class="muted">Lisensi sudah diterbitkan. Email: '+esc(o.email_status||'-')+'</p>')+'<div id="res-'+esc(o.id)+'"></div></article>').join('')||'Belum ada pesanan.';$('list').querySelectorAll('[data-approve]').forEach(b=>b.onclick=()=>approve(b.dataset.approve));$('list').querySelectorAll('[data-notify]').forEach(b=>b.onclick=()=>notifyAdmin(b.dataset.notify));$('msg').textContent='Jumlah pesanan: '+j.orders.length;}catch(e){$('msg').textContent=e.message;}}async function notifyAdmin(id){const box=$('res-'+id);if(!confirm('Kirim ulang pemberitahuan pesanan ini ke email admin?'))return;box.textContent='Mengirim notifikasi admin...';try{const r=await fetch('/v1/admin/orders/notify-admin',{method:'POST',headers:headers(),body:JSON.stringify({order_id:id})}),j=await r.json();if(!r.ok||!j.ok)throw Error(j.error||'Gagal mengirim notifikasi');box.textContent='Notifikasi admin berhasil dikirim.';}catch(e){box.textContent='Notifikasi belum terkirim: '+e.message;}}function code(){const a=new Uint8Array(4);crypto.getRandomValues(a);return 'NEXO-SERVICE-'+[...a].map(x=>x.toString(16).padStart(2,'0')).join('').toUpperCase().slice(0,4)+'-'+[...crypto.getRandomValues(new Uint8Array(2))].map(x=>x.toString(16).padStart(2,'0')).join('').toUpperCase();}async function resend(id,c){const box=$('res-'+id);box.textContent='Mengirim ulang email...';try{const r=await fetch('/v1/admin/orders/resend-email',{method:'POST',headers:headers(),body:JSON.stringify({order_id:id,code:c})}),j=await r.json();if(!r.ok||!j.ok)throw Error(j.error||'Gagal mengirim ulang');box.textContent='Email berhasil dikirim. Kode lisensi tetap sama.';}catch(e){box.textContent=e.message;}}async function approve(id){if(!confirm('Pastikan pembayaran Rp179.000 sudah diterima. Terbitkan lisensi permanen satu perangkat dan kirim email?'))return;const c=code(),box=$('res-'+id);box.textContent='Memproses...';try{const r=await fetch('/v1/admin/orders/approve',{method:'POST',headers:headers(),body:JSON.stringify({order_id:id,code:c})}),j=await r.json();if(!r.ok||!j.ok)throw Error(j.error||'Gagal');if(j.email_sent){box.textContent='Pembayaran disetujui. Lisensi diterbitkan dan email terkirim.';await load();}else{box.innerHTML='Lisensi diterbitkan, tetapi email gagal: '+esc(j.email_error||'Periksa konfigurasi Gmail.')+'<p>Kode lisensi (simpan): <b>'+esc(c)+'</b></p><button id="retry-'+esc(id)+'">KIRIM ULANG EMAIL</button>';document.getElementById('retry-'+id).onclick=()=>resend(id,c);}}catch(e){box.textContent=e.message;}};</script></html>`;
}
export async function handleOrderRoutes(request,env,url){
 const p=url.pathname;
 if(request.method==="GET"&&(p==="/order"||p==="/order/"))return html(formPage());
 if(request.method==="GET"&&(p==="/admin/orders"||p==="/admin/orders/"))return html(adminPage());
 if(request.method==="GET"&&(p==="/panduan"||p==="/panduan/"))return html(`<!doctype html><html lang="id"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Panduan NEXORA SERVICE</title><style>body{font:16px Arial;line-height:1.6;max-width:760px;margin:30px auto;padding:18px;color:#203653}h1,h2{color:#244b80}.box{background:#eef4fc;padding:14px;border-radius:10px}</style><h1>NEXORA DIGITAL — SERVICE & KASIR HP</h1><p>Panduan awal penggunaan aplikasi.</p><h2>Instalasi</h2><p>Unduh APK dari tautan resmi pada email pembelian. Buka file APK, izinkan pemasangan jika Android meminta, lalu instal.</p><h2>Aktivasi</h2><p>Hubungkan perangkat ke internet, masukkan kode lisensi dari email, lalu tunggu verifikasi. Lisensi permanen untuk satu perangkat.</p><h2>Penggunaan offline</h2><p>Setelah aktivasi berhasil, operasional aplikasi dan data SQLite lokal dapat digunakan tanpa internet. Aktivasi awal membutuhkan internet.</p><h2>Backup data</h2><p>Data tersimpan di perangkat. Lakukan backup berkala dan sebelum mengganti perangkat, menghapus aplikasi, atau mereset HP.</p><div class="box"><b>Bantuan:</b> Hubungi NEXORA DIGITAL melalui kontak resmi tempat pembelian. Jangan bagikan kode lisensi atau kata sandi.</div></html>`);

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
