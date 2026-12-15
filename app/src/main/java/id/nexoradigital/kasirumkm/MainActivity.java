package id.nexoradigital.kasirumkm;

import android.app.*;
import android.Manifest;
import android.content.pm.PackageManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.print.PrintManager;
import android.print.PrintAttributes;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.zip.*;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class MainActivity extends Activity {
    private static final int GREEN=Color.rgb(0,84,190), DARK=Color.rgb(10,28,75), MUTED=Color.rgb(95,112,145), BG=Color.rgb(239,245,255);
    private DatabaseHelper database;
    private LinearLayout root,content;
    private String currentPage="Beranda";
    private final ArrayList<String> pageHistory=new ArrayList<>();
    private final ArrayList<String[]> cart=new ArrayList<>();
    private String selectedProductImage="";
    private String selectedStoreLogo="";
    private String selectedServicePhoto="";
    private String currentUserName="";
    private String currentUsername="";
    private String currentUserRole="cashier";
    private ImageView storeLogoPreview;
    private Typeface poppins;
    private Runnable pendingBluetoothPrint;
    private EditText activeBarcodeField;
    private String pendingBarcodeToRegister="";
    private String selectedCategory="Semua";
    private PopupWindow navigationDrawer;

    @Override protected void onCreate(Bundle b){super.onCreate(b);try{poppins=Typeface.createFromAsset(getAssets(),"fonts/Poppins-Regular.ttf");}catch(Exception ignored){poppins=Typeface.create("sans-serif",Typeface.NORMAL);}database=new DatabaseHelper(this);showSplash();new Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(!isFinishing()&&!isDestroyed()){if(LicenseManager.hasActivation(this))showAuth(database.countUsers()==0);else showLicenseActivation();}},5000);}
    private View logoMark(int size){
        return new View(this){final Paint p=new Paint(3);final Path n=new Path();
            @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float w=getWidth(),h=getHeight();float r=Math.min(w,h)*0.22f;p.setShader(new android.graphics.LinearGradient(0,0,w,h,Color.rgb(83,153,143),Color.rgb(32,91,86),android.graphics.Shader.TileMode.CLAMP));canvas.drawRoundRect(0,0,w,h,r,r,p);p.setShader(null);p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(3,size*0.105f));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);n.reset();n.moveTo(w*.27f,h*.72f);n.lineTo(w*.27f,h*.28f);n.lineTo(w*.73f,h*.72f);n.lineTo(w*.73f,h*.28f);canvas.drawPath(n,p);p.setStyle(Paint.Style.FILL);}
        };
    }
    private ImageView brandLogo(int width,int height){
        ImageView image=new ImageView(this);image.setImageResource(R.drawable.nexora_logo);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setAdjustViewBounds(true);image.setContentDescription("NEXORA DIGITAL SERVICE & KASIR HP");return image;
    }
    private void playStartupSound(){
        // Original six-note NEXORA DIGITAL sonic logo, generated locally (no network/audio file).
        try{
            final int rate=22050;
            final double[] notes={523.25,659.25,783.99,698.46,783.99,1046.50};
            final int noteMs=680,gapMs=60;
            int totalMs=notes.length*noteMs+(notes.length-1)*gapMs;
            short[] pcm=new short[rate*totalMs/1000];
            int pos=0;
            for(int n=0;n<notes.length;n++){
                int count=rate*noteMs/1000;
                for(int i=0;i<count&&pos<pcm.length;i++,pos++){
                    double t=(double)i/rate;
                    double attack=Math.min(1.0,t/0.035);
                    double release=Math.min(1.0,(noteMs/1000.0-t)/0.16);
                    double env=Math.max(0,Math.min(attack,release));
                    double phase=2.0*Math.PI*notes[n]*t;
                    double wave=Math.sin(phase)+0.24*Math.sin(phase*2.0)+0.08*Math.sin(phase*3.0);
                    pcm[pos]=(short)(Math.max(-1,Math.min(1,wave*env*0.19))*32767);
                }
                if(n<notes.length-1)pos+=rate*gapMs/1000;
            }
            final android.media.AudioTrack track=new android.media.AudioTrack(
                AudioManager.STREAM_MUSIC,rate,
                android.media.AudioFormat.CHANNEL_OUT_MONO,
                android.media.AudioFormat.ENCODING_PCM_16BIT,
                pcm.length*2,android.media.AudioTrack.MODE_STATIC);
            track.write(pcm,0,pcm.length);
            track.setVolume(0.9f);
            track.play();
            new Handler(android.os.Looper.getMainLooper()).postDelayed(()->{
                try{track.stop();}catch(Exception ignored){}
                try{track.release();}catch(Exception ignored){}
            },totalMs+350);
        }catch(Exception ignored){}
    }
    private void showSplash(){
        playStartupSound();
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        LinearLayout splash=col();splash.setGravity(Gravity.CENTER);splash.setPadding(28,28,28,28);splash.setBackgroundColor(BG);
        splash.addView(brandLogo(360,250),new LinearLayout.LayoutParams(-1,250));
        TextView tagline=text("Teknologi Mudah, Bisnis Lebih Maju.",15,DARK,true);tagline.setGravity(Gravity.CENTER);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=22;splash.addView(tagline,tp);
        TextView footer=text("SMART BUSINESS & SOFTWARE SOLUTIONS",10,MUTED,true);footer.setGravity(Gravity.CENTER);LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=12;splash.addView(footer,fp);setContentView(splash);
    }
        private GradientDrawable shape(int c,int r,int s){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);if(s!=0)d.setStroke(1,s);return d;}
    private TextView text(String v,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(v);t.setTextSize(z);t.setTextColor(c);t.setTypeface(poppins==null?Typeface.DEFAULT:poppins,bold?Typeface.BOLD:Typeface.NORMAL);if(!bold)t.getPaint().setFakeBoldText(true);return t;}
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout.LayoutParams wt(){return new LinearLayout.LayoutParams(0,-2,1);}
    private String money(long n){return NumberFormat.getCurrencyInstance(new Locale("id","ID")).format(n);}

    private void showLicenseActivation(){
        getWindow().setStatusBarColor(Color.WHITE);getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        LinearLayout screen=col();screen.setGravity(Gravity.CENTER);screen.setPadding(26,24,26,24);screen.setBackgroundColor(BG);
        screen.addView(brandLogo(250,168),new LinearLayout.LayoutParams(-1,168));
        TextView heading=text("AKTIVASI LISENSI",20,DARK,true);heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=18;screen.addView(heading,hp);
        TextView intro=text("Masukkan kode lisensi NEXORA DIGITAL untuk mengaktifkan aplikasi pada perangkat ini.",13,MUTED,false);intro.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2);ip.topMargin=8;screen.addView(intro,ip);
        LinearLayout panel=col();panel.setPadding(18,18,18,18);panel.setBackground(shape(Color.WHITE,22,Color.rgb(211,222,244)));
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.topMargin=22;screen.addView(panel,pp);
        EditText code=field("Contoh: NEXO-SERVICE-AB12-CD34");code.setSingleLine(true);code.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);panel.addView(code);
        TextView info=text("Aktivasi membutuhkan koneksi internet untuk memverifikasi lisensi. Setelah berhasil, aplikasi dapat digunakan secara offline pada perangkat ini.",11,MUTED,false);
        LinearLayout.LayoutParams infop=new LinearLayout.LayoutParams(-1,-2);infop.topMargin=8;panel.addView(info,infop);
        Button action=new Button(this);action.setText("AKTIFKAN LISENSI");action.setAllCaps(false);action.setTextColor(Color.WHITE);action.setTypeface(poppins==null?Typeface.DEFAULT:poppins,Typeface.BOLD);action.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.topMargin=14;panel.addView(action,ap);
        action.setOnClickListener(v->{String entered=code.getText().toString().trim().toUpperCase(java.util.Locale.ROOT);if(!entered.matches("NEXO-SERVICE-[A-F0-9]{4}-[A-F0-9]{4}")){msg("Format kode harus NEXO-SERVICE-XXXX-YYYY.");return;}
            action.setEnabled(false);action.setText("MEMERIKSA LISENSI...");
            LicenseManager.activate(this,entered,(success,message)->{if(isFinishing()||isDestroyed())return;action.setEnabled(true);action.setText("AKTIFKAN LISENSI");if(success){msg(message);showAuth(database.countUsers()==0);}else msg(message);});
        });
        TextView footer=text("NEXORA DIGITAL  •  Lisensi permanen satu kali aktivasi",10,MUTED,false);footer.setGravity(Gravity.CENTER);LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=22;screen.addView(footer,fp);setContentView(screen);
    }
    private void showAuth(boolean setup){
        getWindow().setStatusBarColor(Color.WHITE);getWindow().setNavigationBarColor(Color.rgb(247,246,237));getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        LinearLayout screen=col();screen.setGravity(Gravity.CENTER);screen.setPadding(26,24,26,24);screen.setBackgroundColor(BG);
        screen.addView(brandLogo(250,168),new LinearLayout.LayoutParams(-1,168));
        TextView sub=text("SERVICE & KASIR HP",15,DARK,true);sub.setGravity(Gravity.CENTER);LinearLayout.LayoutParams subp=new LinearLayout.LayoutParams(-1,-2);subp.topMargin=8;screen.addView(sub,subp);
        LinearLayout panel=col();panel.setPadding(18,20,18,20);panel.setBackground(shape(Color.WHITE,22,Color.rgb(211,222,244)));
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.topMargin=24;screen.addView(panel,pp);
        panel.addView(text(setup?"BUAT AKUN ADMIN":"SELAMAT DATANG KEMBALI",18,DARK,true));
        panel.addView(text(setup?"Buat akun pertama untuk mengelola aplikasi.":"Masuk menggunakan akun kasir Anda.",12,MUTED,false));
        EditText username=field("Username");EditText display=field("Nama lengkap kasir");EditText password=field("Password");
        password.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText confirm=field("Ulangi password");confirm.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        panel.addView(username);if(setup)panel.addView(display);panel.addView(password);if(setup)panel.addView(confirm);
        Button action=new Button(this);action.setTypeface(poppins==null?Typeface.DEFAULT:poppins,Typeface.BOLD);action.setText(setup?"BUAT AKUN & MULAI":"MASUK");action.setAllCaps(false);action.setTextColor(Color.WHITE);action.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(0,84,190)));
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.topMargin=14;panel.addView(action,ap);
        action.setOnClickListener(v->{
            String u=username.getText().toString().trim(),pw=password.getText().toString();
            if(setup){
                String dn=display.getText().toString().trim();
                if(u.length()<3||dn.isEmpty()||pw.length()<6){msg("Username minimal 3 karakter, nama wajib diisi, password minimal 6 karakter.");return;}
                if(!pw.equals(confirm.getText().toString())){msg("Konfirmasi password tidak sama.");return;}
                String initialRole="cashier".equals(LicenseManager.getDeviceRole(this))?"cashier":"admin";
                if(!database.createUser(u,dn,pw,initialRole)){msg("Akun gagal dibuat. Pastikan username belum digunakan.");return;}
                currentUsername=u;currentUserName=dn;currentUserRole=initialRole;showHome();
            }else{
                String[] account=database.authenticateUser(u,pw);
                if(account==null){msg("Username atau password salah, atau akun tidak aktif.");return;}
                currentUsername=account[1];currentUserName=account[2];currentUserRole=account[3];showHome();
            }
        });
        TextView foot=text("NEXORA DIGITAL  •  Teknologi Mudah, Bisnis Lebih Maju.",10,MUTED,false);foot.setGravity(Gravity.CENTER);LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=24;screen.addView(foot,fp);setContentView(screen);
    }
        private void showHome(){pageHistory.clear();currentPage="Beranda";render();AppUpdateManager.check(this);}
    private boolean isAdmin(){return "admin".equals(currentUserRole);}
    private boolean requireLicense(){
        if(LicenseManager.hasActivation(this))return true;
        showLicenseActivation();
        return false;
    }
    private boolean requireAdmin(String feature){
        if(!requireLicense())return false;
        if(isAdmin())return true;
        msg("Akses ditolak. "+feature+" hanya dapat digunakan oleh Admin.");
        return false;
    }
    private void open(String p){
        if(!requireLicense())return;
        if(!isAdmin()&&!Arrays.asList("Beranda","Kasir","Kasir Barang","Riwayat","Profil","Pemeriksaan Barang").contains(p)){msg("Menu ini hanya dapat diakses oleh Admin.");return;}
        if(p.equals("Beranda")){showHome();return;}
        if(p.equals(currentPage))return;
        pageHistory.add(currentPage);currentPage=p;render();
    }
    private void back(){if(!pageHistory.isEmpty()){String previous=pageHistory.remove(pageHistory.size()-1);if(!isAdmin()&&!Arrays.asList("Beranda","Kasir","Kasir Barang","Riwayat","Profil","Pemeriksaan Barang").contains(previous)){pageHistory.clear();showHome();return;}currentPage=previous;render();}else showHome();}
    @Override public void onBackPressed(){if(!currentPage.equals("Beranda")||!pageHistory.isEmpty())back();else super.onBackPressed();}
    private void render(){
        if(!requireLicense())return;
        getWindow().setStatusBarColor(Color.rgb(0,84,190));
        getWindow().setNavigationBarColor(Color.rgb(247,246,237));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        root=col();root.setBackgroundColor(BG);
        root.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());return insets;});
        LinearLayout h=row();h.setPadding(12,10,14,10);h.setBackgroundColor(Color.rgb(0,84,190));TextView menuButton=text("☰",27,Color.WHITE,true);menuButton.setGravity(Gravity.CENTER);menuButton.setPadding(8,4,12,4);menuButton.setOnClickListener(v->showNavigationDrawer());h.addView(menuButton);LinearLayout brand=row();brand.addView(brandLogo(76,54),new LinearLayout.LayoutParams(76,54));LinearLayout brandText=col();brandText.addView(text("NEXORA DIGITAL",13,Color.WHITE,true));brandText.addView(text("SERVICE & KASIR HP • SERVICE",9,Color.rgb(222,239,230),true));LinearLayout.LayoutParams brandTextLp=new LinearLayout.LayoutParams(-2,-2);brandTextLp.leftMargin=8;brand.addView(brandText,brandTextLp);h.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        if(!currentPage.equals("Beranda")){TextView b=text("← Kembali",14,Color.WHITE,true);b.setGravity(Gravity.CENTER);b.setPadding(14,9,14,9);b.setBackground(shape(Color.rgb(5,54,139),20,0));LinearLayout.LayoutParams backLp=new LinearLayout.LayoutParams(-2,-2);backLp.leftMargin=10;b.setOnClickListener(v->back());h.addView(b,backLp);}else h.addView(text("SERVICE & KASIR HP",12,Color.WHITE,true));
        root.addView(h);ScrollView sc=new ScrollView(this);content=col();content.setPadding(15,16,15,22);sc.addView(content);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        switch(currentPage){
            case "Beranda":dashboard();break;
            case "Kasir":cashier();break;
            case "Kasir Barang":inventoryHub();break;
            case "Servis":serviceOrders();break;
            case "Pelanggan":customerDirectory();break;
            case "Pengeluaran":expenses();break;
            case "Produk":products();break;
            case "Kategori":categories();break;
            case "Stok":stock();break;
            case "Saldo Laci":cashDrawer();break;
            case "Pemeriksaan Barang":unfitGoods();break;
            case "Laporan":reports();break;
            case "Riwayat":history();break;
            case "Pengaturan":settings();break;
            case "Profil":profile();break;
            case "Akun Kasir":userManagement();break;
            default:settingsSubpage();
        }
        setContentView(root);
    }
    private void drawerItem(LinearLayout panel,String label,String page){
        TextView item=text("▸   "+label,14,DARK,true);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setMinHeight((int)(50*getResources().getDisplayMetrics().density));
        item.setPadding(16,12,12,12);
        item.setBackground(shape(Color.WHITE,14,Color.rgb(190,211,246)));
        item.setElevation(1.5f);
        item.setOnClickListener(v->{if(navigationDrawer!=null)navigationDrawer.dismiss();if("__LOGOUT__".equals(page)){new AlertDialog.Builder(this).setMessage("Keluar dari akun?").setNegativeButton("Batal",null).setPositiveButton("Keluar",(d,w)->showAuth(false)).show();}else open(page);});
        LinearLayout.LayoutParams itemLp=new LinearLayout.LayoutParams(-1,-2);
        itemLp.setMargins(2,4,2,5);
        panel.addView(item,itemLp);
    }
    private void drawerHeading(LinearLayout panel,String label){
        TextView h=text(label,10,MUTED,true);h.setPadding(18,13,12,5);panel.addView(h);
    }
    private void showNavigationDrawer(){
        if(navigationDrawer!=null&&navigationDrawer.isShowing()){navigationDrawer.dismiss();return;}
        LinearLayout panel=col();panel.setBackground(shape(Color.WHITE,0,Color.rgb(232,240,252)));
        LinearLayout brand=col();brand.setPadding(18,24,18,18);
        GradientDrawable head=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(0,104,220),Color.rgb(5,54,139)});brand.setBackground(head);
        brand.addView(brandLogo(154,94),new LinearLayout.LayoutParams(-1,94));
        brand.addView(text("NEXORA DIGITAL",17,Color.WHITE,true));
        brand.addView(text("SERVICE & KASIR HP • SERVICE",10,Color.rgb(225,239,255),true));
        brand.addView(text(currentUserName+" • "+(isAdmin()?"ADMIN":"KASIR"),10,Color.WHITE,false));
        panel.addView(brand);
        ScrollView menuScroll=new ScrollView(this);LinearLayout items=col();items.setPadding(10,8,10,18);menuScroll.addView(items);
        drawerHeading(items,"BERANDA");drawerItem(items,"Dashboard","Beranda");
        drawerHeading(items,"OPERASIONAL");drawerItem(items,"Manajemen Servis HP","Servis");drawerItem(items,"Data Pelanggan","Pelanggan");drawerItem(items,"Kasir & Manajemen Barang","Kasir Barang");
        drawerHeading(items,"KEUANGAN");if(isAdmin()){drawerItem(items,"Catatan Saldo Laci","Saldo Laci");drawerItem(items,"Pengeluaran","Pengeluaran");}
        drawerItem(items,"Riwayat Transaksi","Riwayat");
        if(isAdmin()){drawerHeading(items,"LAPORAN");drawerItem(items,"Laporan & Ekspor","Laporan");}
        drawerHeading(items,"PENGELOLAAN");if(isAdmin())drawerItem(items,"User & Hak Akses","Akun Kasir");
        drawerItem(items,"Pengaturan Toko, Printer, Backup","Pengaturan");
        drawerHeading(items,"INFORMASI");drawerItem(items,"Tentang NEXORA","Tentang Aplikasi");
        drawerHeading(items,"AKUN");drawerItem(items,"Profil & Lisensi","Profil");drawerItem(items,"Keluar","__LOGOUT__");
        panel.addView(menuScroll,new LinearLayout.LayoutParams(-1,0,1));
        float density=getResources().getDisplayMetrics().density;
        navigationDrawer=new PopupWindow(panel,(int)(Math.min(320,getResources().getDisplayMetrics().widthPixels/density-42)*density),-1,true);
        navigationDrawer.setBackgroundDrawable(shape(Color.WHITE,0,0));navigationDrawer.setOutsideTouchable(true);navigationDrawer.setElevation(20f);
        navigationDrawer.showAtLocation(root,Gravity.LEFT|Gravity.TOP,0,0);
    }
    private void title(String a,String b){content.addView(text(a,22,DARK,true));if(b!=null)content.addView(text(b,13,MUTED,false));}
    private void gap(){View v=new View(this);content.addView(v,new LinearLayout.LayoutParams(1,10));}
    private void button(String label,Runnable action){Button b=new Button(this);b.setTypeface(poppins==null?Typeface.DEFAULT:poppins,Typeface.BOLD);b.setText(label);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(0,84,190)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=8;content.addView(b,p);b.setOnClickListener(v->action.run());}
    private void card(String label,String detail,Runnable action){LinearLayout c=col();c.setPadding(14,13,14,13);c.setBackground(shape(Color.WHITE,18,Color.rgb(211,222,244)));c.addView(text(label,15,DARK,true));if(detail!=null)c.addView(text(detail,12,MUTED,false));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=8;content.addView(c,p);if(action!=null)c.setOnClickListener(v->action.run());}
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setTypeface(poppins==null?Typeface.DEFAULT:poppins);e.setTextColor(DARK);e.setHintTextColor(MUTED);return e;}
    private long val(EditText e){String s=e.getText().toString().replace(".","").replace(",","").trim();return s.isEmpty()?0:Long.parseLong(s);}
    private void msg(String s){new AlertDialog.Builder(this).setMessage(s).setPositiveButton("OK",null).show();}
    private void dashboard(){
        final int BLUE=Color.rgb(0,84,190), NAVY=Color.rgb(5,54,139), PALE=Color.rgb(239,245,255), GREEN_OK=Color.rgb(0,84,190);
        String[] store=database.getStore();
        LinearLayout header=row();header.setPadding(14,15,14,15);GradientDrawable headBg=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{BLUE,NAVY});headBg.setCornerRadius(24);header.setBackground(headBg);
        LinearLayout identity=col();identity.setGravity(Gravity.CENTER_VERTICAL);
        if(store[3]!=null&&!store[3].trim().isEmpty()){ImageView logo=new ImageView(this);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);try{logo.setImageURI(Uri.parse(store[3]));}catch(Exception ignored){}LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(58,58);lp.rightMargin=10;identity.addView(logo,lp);}
        TextView shop=text(store[0]==null||store[0].trim().isEmpty()?"Nama Usaha Anda":store[0],18,Color.WHITE,true);shop.setMaxLines(2);identity.addView(shop);identity.addView(text("Solusi Service HP Anda",11,Color.rgb(225,239,255),false));header.addView(identity,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout maker=col();maker.setGravity(Gravity.CENTER);maker.addView(text("LAYANAN",10,Color.rgb(205,226,255),true));maker.addView(text("SERVICE HP",15,Color.WHITE,true));maker.addView(text("PROFESIONAL",10,Color.rgb(205,226,255),true));header.addView(maker);content.addView(header);gap();
        List<String[]> ready=database.getReadyServiceOrders();content.addView(text("Servis Selesai • Siap Diambil",18,Color.rgb(9,35,91),true));content.addView(text("Hanya unit yang sudah selesai diperbaiki dan hasil servisnya sudah diisi admin.",11,Color.rgb(95,112,145),false));
        if(ready.isEmpty()){LinearLayout empty=col();empty.setGravity(Gravity.CENTER);empty.setPadding(18,28,18,28);empty.setBackground(shape(Color.WHITE,20,Color.rgb(205,220,248)));empty.addView(text("✓",34,GREEN_OK,true));TextView msg=text("Belum ada HP yang siap diambil",14,Color.rgb(9,35,91),true);msg.setGravity(Gravity.CENTER);empty.addView(msg);content.addView(empty);}
        else{
            LinearLayout carousel=col();carousel.setPadding(12,12,12,12);carousel.setBackground(shape(Color.WHITE,22,Color.rgb(183,210,250)));final int[] current={0};LinearLayout cardHolder=col();carousel.addView(cardHolder);
            LinearLayout controls=row();TextView prev=text("‹",30,BLUE,true),dots=text("",12,BLUE,true),next=text("›",30,BLUE,true);prev.setGravity(Gravity.CENTER);next.setGravity(Gravity.CENTER);dots.setGravity(Gravity.CENTER);controls.addView(prev,new LinearLayout.LayoutParams(48,44));controls.addView(dots,new LinearLayout.LayoutParams(0,44,1));controls.addView(next,new LinearLayout.LayoutParams(48,44));carousel.addView(controls);content.addView(carousel);
            Runnable show=()->{cardHolder.removeAllViews();String[] r=ready.get(current[0]);LinearLayout item=col();item.setPadding(8,8,8,8);LinearLayout top=row();TextView badge=text("✓ SIAP DIAMBIL",13,Color.WHITE,true);badge.setGravity(Gravity.CENTER);badge.setPadding(12,8,12,8);badge.setBackground(shape(GREEN_OK,18,0));top.addView(badge);TextView ticket=text(r[1],10,Color.rgb(90,108,143),true);ticket.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);top.addView(ticket,new LinearLayout.LayoutParams(0,-2,1));item.addView(top);
                LinearLayout body=row();ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);photo.setBackground(shape(PALE,16,0));LinearLayout.LayoutParams photoLp=new LinearLayout.LayoutParams(108,138);photoLp.rightMargin=10;if(r[11]!=null&&!r[11].trim().isEmpty()){try{photo.setImageURI(Uri.parse(r[11]));}catch(Exception ignored){photo.setImageResource(android.R.drawable.ic_menu_camera);}}else{photo.setImageResource(android.R.drawable.ic_menu_camera);photo.setScaleType(ImageView.ScaleType.CENTER);}body.addView(photo,photoLp);
                LinearLayout info=col();info.addView(text("Nama Pelanggan",10,Color.rgb(67,91,139),false));info.addView(text(r[2],14,Color.rgb(10,28,75),true));info.addView(text("Tipe HP",10,Color.rgb(67,91,139),false));info.addView(text((r[4]+" "+r[5]+" "+r[6]).trim(),12,Color.rgb(10,28,75),true));info.addView(text("Keluhan Awal",10,Color.rgb(67,91,139),false));info.addView(text(r[7],11,Color.rgb(10,28,75),true));info.addView(text("Hasil Perbaikan",10,GREEN_OK,true));info.addView(text(r[8],11,Color.rgb(10,28,75),true));body.addView(info,new LinearLayout.LayoutParams(0,-2,1));item.addView(body);TextView manageHint=text("KETUK UNTUK BUKA DETAIL DI MANAJEMEN SERVIS  ›",10,BLUE,true);manageHint.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);manageHint.setPadding(4,12,4,4);item.addView(manageHint);item.setOnClickListener(v->{long ticketId=Long.parseLong(r[0]);open("Servis");serviceOrderDetail(ticketId);});cardHolder.addView(item);dots.setText("●   ".repeat(current[0]+1)+"○   ".repeat(ready.size()-current[0]-1));};
            prev.setOnClickListener(v->{current[0]=(current[0]-1+ready.size())%ready.size();show.run();});next.setOnClickListener(v->{current[0]=(current[0]+1)%ready.size();show.run();});show.run();
            if(ready.size()>1){final Handler h=new Handler(Looper.getMainLooper());final Runnable[] auto={null};auto[0]=()->{if(isFinishing()||isDestroyed())return;current[0]=(current[0]+1)%ready.size();show.run();h.postDelayed(auto[0],5000);};h.postDelayed(auto[0],5000);}
        }
        gap();String[][] menus={{"🛒","Kasir & Manajemen Barang","Kasir Barang"},{"▣","Data Servis","Servis"},{"♙","Data Pelanggan","Pelanggan"},{"🔧","Manajemen Servis HP","Servis"},{"▥","Laporan","Laporan"},{"⚙","Pengaturan","Pengaturan"}};
        LinearLayout grid=row();grid.setGravity(Gravity.TOP);for(int i=0;i<menus.length;i++){if(i>0&&i%3==0){content.addView(grid);grid=row();grid.setGravity(Gravity.TOP);}final String target=menus[i][2];LinearLayout tile=col();tile.setGravity(Gravity.CENTER);tile.setPadding(5,9,5,9);tile.setBackground(shape(Color.WHITE,17,Color.rgb(211,222,244)));TextView icon=text(menus[i][0],27,BLUE,true);icon.setGravity(Gravity.CENTER);tile.addView(icon);TextView label=text(menus[i][1],12,Color.rgb(10,24,75),true);label.setGravity(Gravity.CENTER);tile.addView(label);LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(0,98,1);mp.setMargins(3,4,3,4);grid.addView(tile,mp);tile.setOnClickListener(v->open(target));}if(grid.getChildCount()>0)content.addView(grid);
        int completedToday=database.getTodayCompletedServiceCount();LinearLayout summary=row();summary.setPadding(12,14,12,14);summary.setBackground(shape(Color.rgb(229,238,255),18,Color.rgb(208,222,251)));summary.addView(text("✓ Servis Selesai Hari Ini: "+completedToday+" Unit",11,BLUE,true),new LinearLayout.LayoutParams(0,-2,1));summary.addView(text("✓ Siap Diambil: "+ready.size()+" Unit",11,Color.rgb(0,84,190),true),new LinearLayout.LayoutParams(0,-2,1));content.addView(summary);
    }
    private View dashboardProduct(String[] p){
        LinearLayout c=col();c.setPadding(8,8,8,10);c.setBackground(shape(Color.WHITE,18,Color.rgb(211,222,244)));
        ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);photo.setBackground(shape(Color.rgb(239,245,255),14,0));
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,112);c.addView(photo,ip);
        if(p.length>7&&p[7]!=null&&!p[7].isEmpty()){try{photo.setImageURI(Uri.parse(p[7]));}catch(Exception ignored){}}
        else{photo.setImageResource(android.R.drawable.ic_menu_gallery);photo.setScaleType(ImageView.ScaleType.CENTER);}
        TextView name=text(p[1],13,DARK,true);name.setMaxLines(1);name.setEllipsize(android.text.TextUtils.TruncateAt.END);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);np.topMargin=7;c.addView(name,np);
        c.addView(text(money(Long.parseLong(p[5])),13,Color.rgb(0,84,190),true));c.setOnClickListener(v->open("admin".equals(currentUserRole)?"Produk":"Kasir"));return c;
    }
    private View quickAction(String icon,String label,Runnable run){LinearLayout c=col();c.setGravity(Gravity.CENTER);c.setPadding(5,11,5,11);c.setBackground(shape(Color.WHITE,16,Color.rgb(211,222,244)));c.addView(text(icon,27,Color.rgb(0,84,190),true));c.addView(text(label,12,DARK,true));c.setOnClickListener(v->run.run());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(3,0,3,0);c.setLayoutParams(p);return c;}
    private View statCard(String label,String value,String symbol){
        LinearLayout c=col();c.setPadding(13,13,13,13);c.setBackground(shape(Color.WHITE,19,Color.rgb(211,222,244)));
        c.addView(text(symbol,25,Color.rgb(0,84,190),true));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=6;c.addView(text(label,10,MUTED,true),lp);TextView amount=text(value,15,DARK,true);amount.setMaxLines(1);amount.setEllipsize(android.text.TextUtils.TruncateAt.END);c.addView(amount);return c;
    }
    private void productTile(LinearLayout parent,String[] p,boolean editable){
        LinearLayout c=row();c.setPadding(10,10,10,10);c.setBackground(shape(Color.WHITE,17,Color.rgb(211,222,244)));
        ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);photo.setBackground(shape(Color.rgb(239,245,255),14,0));
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(104,104);ip.rightMargin=12;
        if(p.length>7&&p[7]!=null&&!p[7].isEmpty()){try{photo.setImageURI(Uri.parse(p[7]));}catch(Exception ignored){}}
        c.addView(photo,ip);
        LinearLayout details=col();details.addView(text(p[1],15,DARK,true));details.addView(text(p[2],11,MUTED,false));details.addView(text(money(Long.parseLong(p[5])),15,Color.rgb(0,84,190),true));details.addView(text("Stok: "+p[6],11,MUTED,false));
        c.addView(details,new LinearLayout.LayoutParams(0,-2,1));
        if(editable){TextView edit=text("⋮",25,Color.rgb(0,84,190),true);c.addView(edit);c.setOnClickListener(v->productForm(p));}
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=8;parent.addView(c,cp);
    }
    private void products(){
        if(!requireAdmin("Pengelolaan produk"))return;
        title("Produk & Menu","Tambahkan produk lengkap dengan foto, harga, dan stok.");
        button("＋ Tambah Produk",()->productForm(null));button("Kelola Kategori Produk",()->open("Kategori"));
        button("📊 Ekspor Data Produk ke Excel",()->exportExcel(true));
        EditText search=field("Cari nama / barcode produk");content.addView(search);
        LinearLayout list=col();content.addView(list);
        Runnable refresh=()->{list.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);for(String[] p:database.getProducts()){
            if(!p[1].toLowerCase(Locale.ROOT).contains(q)&&!(p[3]!=null&&p[3].toLowerCase(Locale.ROOT).contains(q)))continue;
            productTile(list,p,true);
            LinearLayout actions=row();Button edit=new Button(this);edit.setTypeface(poppins==null?Typeface.DEFAULT:poppins,Typeface.BOLD);edit.setText("Edit");edit.setAllCaps(false);edit.setOnClickListener(v->productForm(p));Button del=new Button(this);del.setTypeface(poppins==null?Typeface.DEFAULT:poppins,Typeface.BOLD);del.setText("Hapus");del.setAllCaps(false);del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Hapus "+p[1]+"?").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{database.deleteProduct(Long.parseLong(p[0]));render();}).show());actions.addView(edit,wt());actions.addView(del,wt());list.addView(actions);
        }if(list.getChildCount()==0)list.addView(text("Belum ada produk. Tambahkan produk beserta fotonya.",13,MUTED,false));};
        refresh.run();search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}public void afterTextChanged(android.text.Editable e){}});
    }
    private LinearLayout productFormCard(String heading, View body){
        LinearLayout panel=col();panel.setPadding(14,13,14,14);
        panel.setBackground(shape(Color.WHITE,18,Color.rgb(205,220,244)));panel.setElevation(2f);
        TextView label=text(heading,13,DARK,true);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=9;
        panel.addView(label,lp);panel.addView(body,new LinearLayout.LayoutParams(-1,-2));
        return panel;
    }
    private void addProductFormCard(LinearLayout target,String heading,View body){
        LinearLayout panel=productFormCard(heading,body);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=11;
        target.addView(panel,lp);
    }
    private void productForm(String[] p){
        if(!requireAdmin("Tambah dan edit produk"))return;
        selectedProductImage=(p!=null&&p.length>7&&p[7]!=null)?p[7]:"";
        LinearLayout form=col();form.setPadding(12,10,12,12);form.setBackgroundColor(BG);
        EditText n=field("Contoh: Charger Type-C 20W");
        AutoCompleteTextView cat=new AutoCompleteTextView(this);
        cat.setHint("Pilih atau ketik kategori");cat.setTextSize(14);cat.setSingleLine(true);
        cat.setPadding(14,13,14,13);cat.setTextColor(DARK);cat.setHintTextColor(MUTED);
        cat.setBackground(shape(Color.WHITE,12,Color.rgb(211,222,244)));
        ArrayList<String> categoryNames=new ArrayList<>();
        for(String[] category:database.getCategories())categoryNames.add(category[1]);
        cat.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_dropdown_item_1line,categoryNames));cat.setThreshold(1);
        EditText bar=field("Masukkan barcode (opsional)"),cost=field("Harga modal (Rp)"),sell=field("Harga jual (Rp)"),stock=field("Jumlah stok awal");
        EditText[] inputs={n,bar,cost,sell,stock};
        for(EditText e:inputs){e.setTextColor(DARK);e.setHintTextColor(MUTED);}
        if(p!=null){n.setText(p[1]);cat.setText(p[2]);bar.setText(p[3]);cost.setText(p[4]);sell.setText(p[5]);stock.setText(p[6]);}
        if(p==null&&!pendingBarcodeToRegister.isEmpty()){bar.setText(pendingBarcodeToRegister);pendingBarcodeToRegister="";}
        addProductFormCard(form,"① INFORMASI PRODUK",n);
        addProductFormCard(form,"② KATEGORI PRODUK",cat);
        LinearLayout barcodeBox=col();barcodeBox.addView(bar);
        Button scanProductCode=new Button(this);scanProductCode.setText("▦  Scan Barcode dengan Kamera");scanProductCode.setAllCaps(false);
        scanProductCode.setTextColor(GREEN);scanProductCode.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(231,240,255)));
        scanProductCode.setOnClickListener(v->{activeBarcodeField=bar;scanBarcode();});
        LinearLayout.LayoutParams scanLp=new LinearLayout.LayoutParams(-1,-2);scanLp.topMargin=8;barcodeBox.addView(scanProductCode,scanLp);
        addProductFormCard(form,"③ KODE BARCODE",barcodeBox);
        LinearLayout priceBox=col();priceBox.addView(cost);
        LinearLayout.LayoutParams priceLp=new LinearLayout.LayoutParams(-1,-2);priceLp.topMargin=8;priceBox.addView(sell,priceLp);
        addProductFormCard(form,"④ HARGA PRODUK",priceBox);
        addProductFormCard(form,"⑤ STOK AWAL",stock);
        LinearLayout photoBox=col();
        TextView photoStatus=text(selectedProductImage.isEmpty()?"Belum ada foto produk dipilih":"✓ Foto produk sudah dipilih",12,MUTED,false);
        photoBox.addView(photoStatus);
        Button choose=new Button(this);choose.setTypeface(poppins==null?Typeface.DEFAULT:poppins,Typeface.BOLD);
        choose.setText("＋  Pilih Foto dari Galeri");choose.setAllCaps(false);choose.setTextColor(Color.WHITE);
        choose.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));
        LinearLayout.LayoutParams chooseLp=new LinearLayout.LayoutParams(-1,-2);chooseLp.topMargin=8;photoBox.addView(choose,chooseLp);
        choose.setOnClickListener(v->{Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.addCategory(Intent.CATEGORY_OPENABLE);pick.setType("image/*");startActivityForResult(pick,106);});
        addProductFormCard(form,"⑥ FOTO PRODUK",photoBox);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.addView(form);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(p==null?"TAMBAH PRODUK":"EDIT PRODUK")
            .setView(scroll).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
        dialog.setOnShowListener(x->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            try{
                if(n.getText().toString().trim().isEmpty())throw new Exception("Nama produk wajib diisi");
                if(val(cost)<0||val(sell)<0||val(stock)<0)throw new Exception("Harga dan stok tidak boleh minus");
                String categoryName=cat.getText().toString().trim().isEmpty()?"Umum":cat.getText().toString().trim();
                database.addCategory(categoryName);
                if(p==null){
                    long id=database.addProduct(n.getText().toString().trim(),categoryName,bar.getText().toString().trim(),val(cost),val(sell),(int)val(stock));
                    if(id<0)throw new Exception("Barcode sudah digunakan atau data tidak valid");
                    if(!selectedProductImage.isEmpty())database.setProductImage(id,selectedProductImage);
                }else{
                    int updated=database.updateProduct(Long.parseLong(p[0]),n.getText().toString().trim(),categoryName,bar.getText().toString().trim(),val(cost),val(sell),(int)val(stock));
                    if(updated<=0)throw new Exception("Produk tidak ditemukan, stok tidak boleh minus, atau barcode sudah digunakan");
                    database.setProductImage(Long.parseLong(p[0]),selectedProductImage);
                }
                dialog.dismiss();render();
            }catch(Exception e){msg("Gagal menyimpan: "+e.getMessage());}
        }));
        dialog.show();
    }
    private void categories(){
        if(!requireAdmin("Pengelolaan kategori"))return;
        title("Kategori Produk","Kelola kelompok produk dengan tampilan kartu yang rapi.");
        TextView addHint=text("Buat kategori baru untuk mengelompokkan sparepart, aksesoris, dan barang toko.",12,MUTED,false);
        View addCategoryCard=productFormCard("＋ TAMBAH KATEGORI PRODUK",addHint);
        addCategoryCard.setOnClickListener(v->categoryForm(null));
        LinearLayout.LayoutParams addCategoryLp=new LinearLayout.LayoutParams(-1,-2);addCategoryLp.bottomMargin=11;content.addView(addCategoryCard,addCategoryLp);
        gap();
        content.addView(text("DAFTAR KATEGORI",14,DARK,true));
        List<String[]> categories=database.getCategories();
        List<String[]> products=database.getProducts();
        for(String[] c:categories){
            int count=0;
            for(String[] p:products)if(p.length>2&&c[1].equalsIgnoreCase(p[2]))count++;
            LinearLayout body=col();
            TextView summary=text(count+" produk terhubung",11,MUTED,false);
            body.addView(summary);
            LinearLayout actions=row();
            Button edit=new Button(this);edit.setText("✎  Edit");edit.setAllCaps(false);edit.setTextColor(GREEN);
            edit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(231,240,255)));
            edit.setOnClickListener(v->categoryForm(c));
            Button del=new Button(this);del.setText("Hapus");del.setAllCaps(false);del.setTextColor(Color.WHITE);
            del.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(190,55,65)));
            del.setOnClickListener(v->{
                if("Umum".equalsIgnoreCase(c[1])){msg("Kategori Umum tidak dapat dihapus.");return;}
                new AlertDialog.Builder(this).setTitle("Hapus Kategori")
                    .setMessage("Hapus kategori "+c[1]+"? Produk yang memakai kategori ini akan dipindahkan ke kategori Umum.")
                    .setNegativeButton("Batal",null)
                    .setPositiveButton("Hapus",(x,y)->{database.deleteCategory(Long.parseLong(c[0]));render();}).show();
            });
            actions.addView(edit,wt());actions.addView(del,wt());
            LinearLayout.LayoutParams actionLp=new LinearLayout.LayoutParams(-1,-2);actionLp.topMargin=8;body.addView(actions,actionLp);
            addProductFormCard(content,"▦  "+c[1].toUpperCase(Locale.ROOT),body);
        }
        if(categories.isEmpty())card("Belum ada kategori","Tambahkan kategori pertama untuk mulai mengelompokkan produk.",null);
    }
    private void categoryForm(String[] old){
        if(!requireAdmin("Pengelolaan kategori"))return;
        EditText e=field("Contoh: Sparepart, Aksesoris, Hardware");
        e.setSingleLine(true);
        if(old!=null)e.setText(old[1]);
        LinearLayout form=col();form.setPadding(6,8,6,4);
        addProductFormCard(form,"① NAMA KATEGORI",e);
        TextView hint=text("Gunakan nama yang singkat dan mudah dikenali. Kategori yang sudah dipakai produk akan ikut diperbarui saat namanya diubah.",11,MUTED,false);
        addProductFormCard(form,"② PETUNJUK",hint);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.addView(form);
        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle(old==null?"TAMBAH KATEGORI PRODUK":"EDIT KATEGORI PRODUK")
            .setView(scroll).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
        dialog.setOnShowListener(x->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String n=e.getText().toString().trim();
            if(n.isEmpty()){e.setError("Nama kategori wajib diisi");return;}
            long result=old==null?database.addCategory(n):database.updateCategory(Long.parseLong(old[0]),n);
            if(result<0){msg("Kategori sudah ada atau gagal disimpan.");return;}
            dialog.dismiss();render();
        }));
        dialog.show();
    }
    private void stock(){
        if(!requireAdmin("Manajemen stok"))return;
        title("Manajemen Stok","Kelola stok masuk, stok keluar, dan penyesuaian hasil hitung fisik.");
        LinearLayout actions=col();actions.setPadding(0,4,0,4);
        View incomingCard=productFormCard("＋ STOK MASUK",text("Tambah persediaan produk ke stok toko.",12,MUTED,false));incomingCard.setOnClickListener(v->stockForm(true));addProductFormCard(actions,"",incomingCard);
        View outgoingCard=productFormCard("－ STOK KELUAR",text("Catat barang keluar selain transaksi penjualan.",12,MUTED,false));outgoingCard.setOnClickListener(v->stockForm(false));addProductFormCard(actions,"",outgoingCard);
        View opnameCard=productFormCard("▦ STOCK OPNAME",text("Cocokkan stok sistem dengan jumlah fisik.",12,MUTED,false));opnameCard.setOnClickListener(v->stockOpnameForm());addProductFormCard(actions,"",opnameCard);
        content.addView(actions);button("Ekspor Mutasi & Stok ke Excel",()->exportExcel(false));gap();content.addView(text("Riwayat Pergerakan Stok",16,DARK,true));
        for(String[] m:database.getStockMovements())card(m[0],m[1]+" "+m[2]+" • "+m[3]+"\n"+m[4],null);
    }
    private void stockForm(boolean incoming){
        if(!requireAdmin("Perubahan stok"))return;
        List<String[]> ps=database.getProducts();if(ps.isEmpty()){msg("Tambahkan produk terlebih dahulu.");return;}
        String[] names=new String[ps.size()];for(int i=0;i<ps.size();i++)names[i]=ps.get(i)[1]+" (stok "+ps.get(i)[6]+")";
        new AlertDialog.Builder(this).setTitle(incoming?"Pilih produk untuk stok masuk":"Pilih produk untuk stok keluar").setItems(names,(d,which)->{
            EditText q=field("Masukkan jumlah barang"),unit=field("Satuan (pcs, kg, liter)"),invoice=field("Kode invoice / surat"),date=field("Tanggal (YYYY-MM-DD)"),note=field("Keterangan / alasan perubahan stok");
            date.setText(new SimpleDateFormat("yyyy-MM-dd",Locale.getDefault()).format(new Date()));unit.setText("pcs");
            LinearLayout f=col();f.setPadding(4,6,4,4);
            addProductFormCard(f,"① PRODUK",text(ps.get(which)[1],14,DARK,true));
            addProductFormCard(f,"② JUMLAH "+(incoming?"STOK MASUK":"STOK KELUAR"),q);
            addProductFormCard(f,"③ SATUAN",unit);
            addProductFormCard(f,"④ INVOICE / SURAT (OPSIONAL)",invoice);
            addProductFormCard(f,"⑤ TANGGAL",date);
            addProductFormCard(f,"⑥ KETERANGAN",note);
            ScrollView formScroll=new ScrollView(this);formScroll.setFillViewport(false);formScroll.addView(f);
            new AlertDialog.Builder(this).setTitle(incoming?"Form Stok Masuk":"Form Stok Keluar").setView(formScroll).setNegativeButton("Batal",null).setPositiveButton("Simpan",(x,y)->{try{int qty=(int)val(q);if(qty<=0)throw new Exception("Jumlah harus lebih dari nol");if(!database.changeStock(Long.parseLong(ps.get(which)[0]),qty,incoming,note.getText().toString(),invoice.getText().toString(),unit.getText().toString(),date.getText().toString(),currentUserName))throw new Exception("Stok tidak cukup atau data tidak valid");render();}catch(Exception e){msg(e.getMessage());}}).show();
        }).show();
    }
    private void stockOpnameForm(){
        if(!requireAdmin("Stock opname"))return;List<String[]> ps=database.getProducts();if(ps.isEmpty()){msg("Tambahkan produk terlebih dahulu.");return;}
        String[] names=new String[ps.size()];for(int i=0;i<ps.size();i++)names[i]=ps.get(i)[1]+" (stok sistem "+ps.get(i)[6]+")";
        new AlertDialog.Builder(this).setTitle("Pilih produk untuk stock opname").setItems(names,(d,w)->{
            EditText physical=field("Masukkan jumlah fisik hasil hitung");
            EditText note=field("Catatan selisih atau kondisi barang (opsional)");
            LinearLayout f=col();f.setPadding(4,6,4,4);
            addProductFormCard(f,"① PRODUK YANG DIPERIKSA",text(ps.get(w)[1],14,DARK,true));
            addProductFormCard(f,"② STOK MENURUT SISTEM",text(ps.get(w)[6]+" unit",18,GREEN,true));
            addProductFormCard(f,"③ HASIL HITUNG FISIK",physical);
            addProductFormCard(f,"④ CATATAN SELISIH",note);
            ScrollView formScroll=new ScrollView(this);formScroll.setFillViewport(false);formScroll.addView(f);
            new AlertDialog.Builder(this).setTitle("Form Stock Opname").setView(formScroll).setNegativeButton("Batal",null).setPositiveButton("Simpan Hasil",(x,y)->{try{int q=(int)val(physical);if(q<0||!database.setStockOpname(Long.parseLong(ps.get(w)[0]),q,note.getText().toString(),currentUserName))throw new Exception("Stock opname gagal disimpan.");msg("Hasil stock opname berhasil disimpan.");render();}catch(Exception e){msg(e.getMessage());}}).show();
        }).show();
    }
    private void cashDrawer(){
        if(!requireAdmin("Catatan saldo laci"))return;title("Catatan Saldo Laci","Catat modal awal, kas masuk, dan kas keluar.");
        card("Saldo Laci Hari Ini",money(database.getTodayDrawerBalance()),null);
        card("Petunjuk Pencatatan","Kas Keluar digunakan untuk penarikan/transfer uang dari laci. Pengeluaran digunakan untuk biaya operasional. Catat satu kejadian hanya di salah satu menu agar tidak terhitung dua kali.",null);
        button("＋ Catat Kas Masuk / Modal Awal",()->cashDrawerForm("MASUK"));button("－ Catat Kas Keluar",()->cashDrawerForm("KELUAR"));
        content.addView(text("Riwayat Catatan Saldo Laci",15,DARK,true));
        List<String[]> drawerEntries=database.getCashDrawerEntries();
        for(String[] e:drawerEntries)card(e[0]+" • "+money(Long.parseLong(e[1])),e[2]+"\n"+e[4]+" • "+e[3],null);
        if(drawerEntries.isEmpty())card("Belum ada catatan","Catatan kas masuk dan kas keluar akan tampil di sini.",null);
        card("Pengeluaran Operasional Hari Ini",money(database.getTodayExpenses()),()->open("Pengeluaran"));
        content.addView(text("Saldo: penjualan + pembayaran servis + kas masuk − kas keluar − pengeluaran. Kas keluar untuk penarikan/transfer laci; pengeluaran untuk biaya operasional. Jangan catat kejadian yang sama di kedua menu.",11,MUTED,false));
    }
    private void cashDrawerForm(String kind){
        if(!requireAdmin("Pencatatan saldo laci"))return;LinearLayout f=col();EditText amount=field("Nominal (angka)"),note=field("Keterangan / sumber dana");f.addView(amount);f.addView(note);
        new AlertDialog.Builder(this).setTitle(kind.equals("MASUK")?"Catat Kas Masuk":"Catat Kas Keluar").setView(f).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{try{long value=val(amount);if(database.addCashDrawerEntry(kind,value,note.getText().toString(),currentUserName)<0)throw new Exception("Nominal dan keterangan wajib diisi.");render();}catch(Exception e){msg(e.getMessage());}}).show();
    }
    private void unfitGoods(){
        title("Pemeriksaan Barang Tidak Layak Jual","Catat retur, barang rusak, atau pemakaian sendiri. Stok baru berkurang setelah Admin menyetujui.");
        button("＋ Input Barang Tidak Layak Jual",()->unfitGoodsForm());
        if(isAdmin()){button("Ekspor Pemeriksaan Excel",()->exportExcel(false));button("Ekspor Semua Laporan CSV",()->exportCsv());button("Ekspor Semua Laporan PDF",()->exportPdfReport());content.addView(text("PERSETUJUAN ADMIN",12,DARK,true));}
        for(String[] r:database.getUnfitGoods()){
            String detail="Qty: "+r[2]+" • "+r[3]+"\nTanggal input: "+r[10]+"\nKasir: "+r[6]+" • Pemeriksa: "+r[7]+"\nDisetujui oleh: "+(r[8].isEmpty()?"-":r[8])+"\nInvoice: "+(r[5].isEmpty()?"-":r[5])+"\nStatus: "+r[9]+"\n"+r[4];
            card(r[1],detail,()->{if(isAdmin()&&"MENUNGGU".equals(r[9]))new AlertDialog.Builder(this).setTitle("Tinjau pemeriksaan barang").setMessage(detail).setItems(new String[]{"Setujui","Tolak"},(d,w)->{boolean ok=database.reviewUnfitGoods(Long.parseLong(r[0]),w==0,currentUserName);if(!ok)msg("Tidak dapat diproses. Periksa kembali jumlah stok.");render();}).show();else msg(detail);});
        }
    }
    private void unfitGoodsForm(){
        List<String[]> ps=database.getProducts();if(ps.isEmpty()){msg("Tambahkan produk terlebih dahulu.");return;}
        String[] names=new String[ps.size()];for(int i=0;i<ps.size();i++)names[i]=ps.get(i)[1]+" (stok "+ps.get(i)[6]+")";
        new AlertDialog.Builder(this).setTitle("Pilih barang").setItems(names,(d,w)->{
            EditText qty=field("Masukkan jumlah barang");
            AutoCompleteTextView reason=new AutoCompleteTextView(this);reason.setHint("Pilih jenis pemeriksaan");reason.setTextSize(14);reason.setPadding(14,13,14,13);reason.setBackground(shape(Color.WHITE,14,Color.rgb(211,222,244)));reason.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_dropdown_item_1line,new String[]{"Retur","Rusak","Pemakaian sendiri"}));reason.setThreshold(1);
            EditText notes=field("Jelaskan kondisi atau alasan barang tidak layak jual");
            EditText invoice=field("Masukkan kode invoice (opsional)");
            EditText examiner=field("Masukkan nama pemeriksa");
            LinearLayout f=col();f.setPadding(4,6,4,4);
            addProductFormCard(f,"① BARANG DIPERIKSA",text(names[w],14,DARK,true));
            addProductFormCard(f,"② JUMLAH BARANG",qty);
            addProductFormCard(f,"③ JENIS PEMERIKSAAN",reason);
            addProductFormCard(f,"④ KETERANGAN PEMERIKSAAN",notes);
            addProductFormCard(f,"⑤ KODE INVOICE (OPSIONAL)",invoice);
            addProductFormCard(f,"⑥ NAMA PEMERIKSA",examiner);
            ScrollView formScroll=new ScrollView(this);formScroll.setFillViewport(false);formScroll.addView(f);
            new AlertDialog.Builder(this).setTitle("Form Pemeriksaan Barang").setView(formScroll).setNegativeButton("Batal",null).setPositiveButton("Kirim untuk Persetujuan",(x,y)->{try{int count=(int)val(qty);String why=reason.getText().toString().trim();if(count<=0||why.isEmpty()||examiner.getText().toString().trim().isEmpty())throw new Exception("Jumlah, jenis, dan nama pemeriksa wajib diisi.");long id=database.submitUnfitGoods(Long.parseLong(ps.get(w)[0]),ps.get(w)[1],count,why,notes.getText().toString(),invoice.getText().toString(),currentUserName,examiner.getText().toString());if(id<0)throw new Exception("Data gagal disimpan.");msg("Data tersimpan dengan status MENUNGGU. Stok belum berubah sampai disetujui Admin.");render();}catch(Exception e){msg(e.getMessage());}}).show();
        }).show();
    }

    private void customerDirectory(){
        if(!requireAdmin("Data pelanggan"))return;
        title("Data Pelanggan","Daftar pelanggan otomatis dari tiket servis yang tersimpan di perangkat.");
        List<String[]> orders=database.getServiceOrders();
        LinkedHashMap<String,String[]> customers=new LinkedHashMap<>();
        HashMap<String,Integer> counts=new HashMap<>();
        for(String[] r:orders){
            String key=r[3]==null?"":r[3].trim();
            if(key.isEmpty())key="TANPA-NOMOR-"+r[2];
            if(!customers.containsKey(key))customers.put(key,r);
            counts.put(key,counts.containsKey(key)?counts.get(key)+1:1);
        }
        EditText search=field("Cari nama pelanggan atau nomor WhatsApp");content.addView(search);
        LinearLayout list=col();content.addView(list);
        Runnable refresh=()->{
            list.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);
            for(Map.Entry<String,String[]> entry:customers.entrySet()){
                String key=entry.getKey();String[] r=entry.getValue();
                if(!(r[2]+" "+r[3]).toLowerCase(Locale.ROOT).contains(q))continue;
                final String phone=key;
                cardInto(list,r[2], "WhatsApp: "+(r[3].isEmpty()?"-":r[3])+"\nJumlah tiket servis: "+counts.get(key)+"\nPerangkat terakhir: "+(r[5]+" "+r[6]).trim()+"\nStatus terakhir: "+r[10],
                    ()->{StringBuilder detail=new StringBuilder("Nama: "+r[2]+"\nWhatsApp: "+r[3]+"\n\nRIWAYAT SERVIS\n");for(String[] order:orders)if(phone.equals(order[3])||("TANPA-NOMOR-"+order[2]).equals(phone))detail.append(order[1]).append(" • ").append(order[5]).append(" ").append(order[6]).append("\n").append(order[10]).append(" • ").append(order[18]).append("\n\n");new AlertDialog.Builder(this).setTitle("Riwayat Pelanggan").setMessage(detail.toString()).setPositiveButton("Tutup",null).show();});
            }
            if(list.getChildCount()==0)list.addView(text("Belum ada data pelanggan. Data akan muncul setelah tiket servis dibuat.",13,MUTED,false));
        };
        refresh.run();search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}public void afterTextChanged(android.text.Editable e){}});
        button("＋ Buat Tiket Servis Baru",()->open("Servis"));
    }

    private void serviceOrders(){
        if(!requireAdmin("Manajemen servis HP"))return;
        title("Manajemen Servis HP","Pusat kendali penerimaan unit, diagnosa, pengerjaan teknisi, status, dan pembayaran.");
        button("＋ TERIMA UNIT SERVIS BARU",()->serviceOrderForm());
        java.util.List<String[]> all=database.getServiceOrders();
        int total=all.size(),active=0,ready=0,unpaid=0,working=0;
        for(String[] r:all){
            String st=r[10];long bill=Long.parseLong(r[13]),paid=Long.parseLong(r[15]);
            if(!"SUDAH DIAMBIL".equals(st)&&!"BATAL".equals(st))active++;
            if("SIAP DIAMBIL".equals(st))ready++;
            if(bill>paid&&!"BATAL".equals(st))unpaid++;
            if("DALAM PENGERJAAN".equals(st))working++;
        }
        LinearLayout summary=col();summary.setPadding(10,4,10,8);content.addView(summary);
        cardInto(summary,"TOTAL TIKET SERVIS: "+total,"Semua tiket yang pernah diterima",()->{});
        cardInto(summary,"SEDANG DIPROSES: "+active,"Termasuk diterima, diperiksa, menunggu sparepart, dan dikerjakan",()->{});
        cardInto(summary,"DALAM PENGERJAAN: "+working,"Unit yang sedang ditangani teknisi",()->{});
        cardInto(summary,"SIAP DIAMBIL: "+ready+"  •  BELUM LUNAS: "+unpaid,"Periksa status dan sisa pembayaran sebelum unit diserahkan",()->{});
        EditText search=field("Cari tiket / pelanggan / nomor HP / perangkat");content.addView(search);
        HorizontalScrollView filtersScroll=new HorizontalScrollView(this);filtersScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout filters=new LinearLayout(this);filters.setOrientation(LinearLayout.HORIZONTAL);filtersScroll.addView(filters);content.addView(filtersScroll);
        LinearLayout list=col();content.addView(list);
        String[] labels={"Semua","Aktif","Diterima","Diperiksa","Menunggu Sparepart","Dikerjakan","Siap Diambil","Belum Lunas","Sudah Diambil","Batal"};
        String[] keys={"SEMUA","AKTIF","DITERIMA","DIPERIKSA","MENUNGGU SPAREPART","DALAM PENGERJAAN","SIAP DIAMBIL","BELUM LUNAS","SUDAH DIAMBIL","BATAL"};
        final String[] selected={"SEMUA"};
        Runnable refresh=()->{
            list.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);int shown=0;
            for(String[] r:database.getServiceOrders()){
                String st=r[10];long bill=Long.parseLong(r[13]),paid=Long.parseLong(r[15]);
                boolean match= "SEMUA".equals(selected[0])
                    ||("AKTIF".equals(selected[0])&&!"SUDAH DIAMBIL".equals(st)&&!"BATAL".equals(st))
                    ||("BELUM LUNAS".equals(selected[0])&&bill>paid&&!"BATAL".equals(st))
                    ||selected[0].equals(st);
                String hay=(r[1]+" "+r[2]+" "+r[3]+" "+r[5]+" "+r[6]+" "+r[7]).toLowerCase(Locale.ROOT);
                if(!match||!hay.contains(q))continue;
                shown++;
                String payment="Sisa "+money(Math.max(0,bill-paid));
                cardInto(list,r[1]+" • "+r[2],r[5]+" "+r[6]+" | "+st+" | Tagihan "+money(bill)+" | Dibayar "+money(paid)+" | "+payment,()->serviceOrderDetail(Long.parseLong(r[0])));
            }
            if(shown==0)list.addView(text("Tidak ada tiket pada filter atau pencarian ini.",13,MUTED,false));
        };
        for(int i=0;i<labels.length;i++){
            final String key=keys[i];
            TextView chip=text(labels[i],12,DARK,true);chip.setPadding(14,10,14,10);chip.setBackground(shape(Color.WHITE,20,Color.rgb(190,211,246)));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.setMargins(4,8,4,8);filters.addView(chip,cp);
            chip.setOnClickListener(v->{selected[0]=key;for(int j=0;j<filters.getChildCount();j++){TextView t=(TextView)filters.getChildAt(j);t.setBackground(shape(key.equals(keys[j])?Color.rgb(220,235,255):Color.WHITE,20,Color.rgb(0,84,190)));}refresh.run();});
        }
        filters.getChildAt(0).setBackground(shape(Color.rgb(220,235,255),20,Color.rgb(0,84,190)));
        refresh.run();search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}public void afterTextChanged(android.text.Editable e){}});
    }
    private void cardInto(LinearLayout parent,String heading,String detail,Runnable action){
        LinearLayout c=col();c.setPadding(14,13,14,13);c.setBackground(shape(Color.WHITE,18,Color.rgb(211,222,244)));c.addView(text(heading,15,DARK,true));c.addView(text(detail,12,MUTED,false));c.setOnClickListener(v->action.run());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=8;parent.addView(c,p);
    }
    private LinearLayout serviceFormSection(LinearLayout parent,String heading,String subtitle){
        LinearLayout section=col();section.setPadding(13,12,13,13);section.setBackground(shape(Color.WHITE,18,Color.rgb(190,211,246)));
        section.addView(text(heading,14,DARK,true));
        if(subtitle!=null&&!subtitle.isEmpty()){TextView sub=text(subtitle,11,MUTED,false);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=3;section.addView(sub,sp);}
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=10;parent.addView(section,lp);return section;
    }
    private void serviceFormField(LinearLayout section,EditText input){
        input.setSingleLine(true);input.setTextColor(DARK);input.setHintTextColor(MUTED);input.setPadding(12,8,12,8);
        input.setBackground(shape(Color.rgb(247,250,255),12,Color.rgb(211,226,250)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=8;section.addView(input,lp);
    }
    private void serviceFormMultiline(EditText input){
        input.setSingleLine(false);input.setMinLines(2);input.setMaxLines(4);input.setGravity(Gravity.TOP|Gravity.START);
    }
    private void serviceOrderForm(){
        LinearLayout f=col();f.setPadding(12,6,12,12);selectedServicePhoto="";
        EditText customer=field("Nama pelanggan *"),phone=field("Nomor WhatsApp / HP *");
        EditText device=field("Jenis perangkat (HP / Tablet)"),brand=field("Merek perangkat"),model=field("Model perangkat"),imei=field("IMEI / Serial (opsional)");
        EditText complaint=field("Keluhan pelanggan *"),diagnosis=field("Hasil pemeriksaan awal"),technician=field("Nama teknisi");
        EditText fee=field("Biaya jasa servis"),parts=field("Biaya sparepart manual (jika belum memilih barang dari stok)"),deposit=field("Uang muka / DP");
        EditText warranty=field("Garansi servis (hari)"),notes=field("Catatan tambahan");
        LinearLayout customerBox=serviceFormSection(f,"1. DATA PELANGGAN","Identitas pemilik unit yang melakukan servis.");
        serviceFormField(customerBox,customer);serviceFormField(customerBox,phone);
        LinearLayout deviceBox=serviceFormSection(f,"2. DATA UNIT / PERANGKAT","Informasi HP atau tablet yang diterima.");
        serviceFormField(deviceBox,device);serviceFormField(deviceBox,brand);serviceFormField(deviceBox,model);serviceFormField(deviceBox,imei);
        LinearLayout issueBox=serviceFormSection(f,"3. KELUHAN & PEMERIKSAAN","Catat kondisi awal unit sebelum dikerjakan.");
        serviceFormMultiline(complaint);serviceFormMultiline(diagnosis);serviceFormField(issueBox,complaint);serviceFormField(issueBox,diagnosis);serviceFormField(issueBox,technician);
        LinearLayout costBox=serviceFormSection(f,"4. BIAYA & UANG MUKA","Biaya sparepart manual hanya untuk barang di luar stok aplikasi. Sparepart dari stok akan menambah tagihan otomatis saat dipilih, jadi jangan masukkan nilainya dua kali.");
        fee.setInputType(2);parts.setInputType(2);deposit.setInputType(2);
        serviceFormField(costBox,fee);serviceFormField(costBox,parts);serviceFormField(costBox,deposit);
        LinearLayout warrantyBox=serviceFormSection(f,"5. GARANSI & CATATAN","Lengkapi ketentuan garansi dan informasi tambahan.");
        warranty.setInputType(2);serviceFormField(warrantyBox,warranty);serviceFormMultiline(notes);serviceFormField(warrantyBox,notes);
        LinearLayout photoBox=serviceFormSection(f,"6. FOTO KONDISI UNIT","Tambahkan foto unit saat diterima sebagai dokumentasi.");
        Button photoPick=new Button(this);photoPick.setText("＋ PILIH FOTO HP PELANGGAN");photoPick.setAllCaps(false);photoPick.setTextColor(Color.WHITE);photoPick.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));
        photoBox.addView(photoPick,new LinearLayout.LayoutParams(-1,-2));
        photoPick.setOnClickListener(v->{Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.addCategory(Intent.CATEGORY_OPENABLE);pick.setType("image/*");startActivityForResult(pick,109);});
        device.setText("HP");
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.addView(f);
        new AlertDialog.Builder(this).setTitle("Terima Unit Servis").setView(sc).setNegativeButton("Batal",null).setPositiveButton("Simpan Tiket",(d,w)->{
            try{
                if(customer.getText().toString().trim().isEmpty()||phone.getText().toString().trim().isEmpty()||complaint.getText().toString().trim().isEmpty())throw new Exception("Nama pelanggan, nomor HP, dan keluhan wajib diisi.");
                String ticket="SRV-"+new SimpleDateFormat("yyMMdd-HHmmss",Locale.US).format(new Date());
                long id=database.createServiceOrder(ticket,customer.getText().toString(),phone.getText().toString(),device.getText().toString(),brand.getText().toString(),model.getText().toString(),imei.getText().toString(),complaint.getText().toString(),diagnosis.getText().toString(),technician.getText().toString(),val(fee),val(parts),val(deposit),(int)val(warranty),notes.getText().toString(),selectedServicePhoto,currentUserName);
                if(id<0)throw new Exception("Tiket gagal disimpan. Periksa data dan pastikan DP tidak melebihi total tagihan.");
                msg("Tiket servis berhasil dibuat: "+ticket);render();
            }catch(Exception e){msg(e.getMessage()==null?"Data tidak valid.":e.getMessage());}
        }).show();
    }

    private void serviceOrderDetail(long id){
        String[] r=database.getServiceOrder(id);if(r==null){msg("Tiket tidak ditemukan.");return;}
        List<String[]> used=database.getServiceParts(id);
        LinearLayout detail=col();detail.setPadding(12,6,12,12);
        LinearLayout ticket=serviceFormSection(detail,"INFORMASI TIKET","Nomor tiket dan perkembangan pekerjaan.");
        serviceDetailItem(ticket,"Nomor Tiket",r[1]);
        TextView status=text(r[11],13,Color.rgb(0,84,190),true);status.setPadding(12,10,12,10);status.setBackground(shape(Color.rgb(230,240,255),12,Color.rgb(190,211,246)));ticket.addView(status);
        LinearLayout customer=serviceFormSection(detail,"DATA PELANGGAN","Informasi pemilik unit.");
        serviceDetailItem(customer,"Nama Pelanggan",r[2]);serviceDetailItem(customer,"Nomor WhatsApp",r[3]);
        LinearLayout device=serviceFormSection(detail,"DATA UNIT / PERANGKAT","Identitas perangkat yang diterima.");
        serviceDetailItem(device,"Jenis Perangkat",r[4]);serviceDetailItem(device,"Merek",r[5]);serviceDetailItem(device,"Model",r[6]);serviceDetailItem(device,"IMEI / Serial",r[7]);
        LinearLayout issue=serviceFormSection(detail,"KELUHAN & HASIL PEMERIKSAAN","Catatan kondisi unit dan pekerjaan teknisi.");
        serviceDetailItem(issue,"Keluhan Pelanggan",r[8]);serviceDetailItem(issue,"Diagnosis / Hasil Servis",r[9]);serviceDetailItem(issue,"Nama Teknisi",r[10]);
        LinearLayout cost=serviceFormSection(detail,"RINCIAN BIAYA","Ringkasan tagihan dan pembayaran servis.");
        long total=Long.parseLong(r[14]),paid=Long.parseLong(r[16]);
        serviceDetailItem(cost,"Biaya Jasa",money(Long.parseLong(r[12])));serviceDetailItem(cost,"Biaya Sparepart",money(Long.parseLong(r[13])+toLong(r.length>21?r[21]:"0")));
        serviceDetailItem(cost,"TOTAL TAGIHAN",money(total));serviceDetailItem(cost,"Uang Muka / DP",money(Long.parseLong(r[15])));
        serviceDetailItem(cost,"Total Dibayar",money(paid));serviceDetailItem(cost,"Sisa Tagihan",money(Math.max(0,total-paid)));
        LinearLayout warranty=serviceFormSection(detail,"GARANSI & CATATAN","Ketentuan setelah perbaikan.");
        serviceDetailItem(warranty,"Masa Garansi",r[17]+" hari");serviceDetailItem(warranty,"Catatan Tambahan",r[18]);
        LinearLayout parts=serviceFormSection(detail,"SPAREPART YANG DIGUNAKAN","Barang yang dipakai untuk menyelesaikan servis.");
        if(used.isEmpty())serviceDetailItem(parts,"Informasi","Belum ada sparepart yang dicatat.");
        else for(String[] p:used){
            LinearLayout item=col();item.setPadding(11,10,11,10);item.setBackground(shape(Color.rgb(247,250,255),12,Color.rgb(211,226,250)));
            item.addView(text(p[0],13,DARK,true));item.addView(text("Jumlah: "+p[1]+"  •  Total: "+money(Long.parseLong(p[2])),12,MUTED,false));
            LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2);ip.topMargin=7;parts.addView(item,ip);
        }
        LinearLayout actions=new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        actions.setPadding(0,14,0,8);
        actions.setWeightSum(4);
        serviceActionButton(actions,"💳","CATAT\\nPEMBAYARAN",Color.rgb(0,84,190),()->serviceOrderPaymentDialog(r));
        serviceActionButton(actions,"🔄","UBAH\\nSTATUS",Color.rgb(33,118,91),()->serviceOrderStatusDialog(r));
        serviceActionButton(actions,"🔧","+ SPAREPART",Color.rgb(220,126,24),()->addServicePart(id));
        serviceActionButton(actions,"🖨","CETAK",Color.rgb(55,75,112),()->printServiceTicket(r,used));
        LinearLayout.LayoutParams actionLp=new LinearLayout.LayoutParams(-1,-2);
        actionLp.topMargin=8;detail.addView(actions,actionLp);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(detail);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Detail Tiket Servis").setView(scroll).create();
        dialog.show();
    }
    private void serviceActionButton(LinearLayout parent,String icon,String label,int color,Runnable action){
        LinearLayout box=col();
        box.setGravity(Gravity.CENTER);
        box.setPadding(2,9,2,9);
        box.setBackground(shape(Color.WHITE,12,color));
        box.setElevation(2f);
        TextView glyph=text(icon,19,color,true);glyph.setGravity(Gravity.CENTER);
        box.addView(glyph,new LinearLayout.LayoutParams(-1,-2));
        TextView caption=text(label,9,DARK,true);caption.setGravity(Gravity.CENTER);
        caption.setMaxLines(2);caption.setIncludeFontPadding(false);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=4;box.addView(caption,cp);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,(int)(66*getResources().getDisplayMetrics().density),1);
        lp.setMargins(3,0,3,0);parent.addView(box,lp);
        box.setOnClickListener(v->action.run());
    }
    private String buildServiceTicketHtml(String[] r,List<String[]> used){
        String[] st=database.getStore();String logo=logoDataUri();
        long serviceFee=toLong(r[12]),partsFee=toLong(r[13])+toLong(r.length>21?r[21]:"0");
        long total=toLong(r[14]),paid=toLong(r[16]),remaining=Math.max(0,total-paid);
        StringBuilder h=new StringBuilder("<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width, initial-scale=1'><style>@page{size:58mm auto;margin:2mm}*{box-sizing:border-box}body{font-family:Arial,sans-serif;width:54mm;margin:0 auto;color:#000;font-size:10px;line-height:1.35}.center{text-align:center}.logo{max-width:28mm;max-height:22mm;object-fit:contain;margin:0 auto 5px}.brand{font-size:16px;font-weight:bold}.title{font-size:11px;font-weight:bold;margin-top:3px}.line{border-top:1px dashed #000;margin:7px 0}.section{font-weight:bold;font-size:10px;margin:8px 0 4px;border-bottom:1px solid #000;padding-bottom:3px}.row{display:flex;justify-content:space-between;gap:4px;margin:3px 0}.value{font-weight:bold}.total{font-size:13px;font-weight:bold;border-top:1px dashed #000;padding-top:5px;margin-top:5px}.muted{font-size:9px}.thanks{margin-top:12px;text-align:center}</style></head><body>");
        h.append("<div class='center'>");if(!logo.isEmpty())h.append("<img class='logo' src='").append(logo).append("'>");
        h.append("<div class='brand'>").append(esc(st[0])).append("</div><div>").append(esc(st[1])).append("</div><div>").append(esc(st[2])).append("</div><div class='title'>BUKTI TIKET SERVICE</div></div><div class='line'></div>");
        h.append("<div><b>No. Tiket: ").append(esc(r[1])).append("</b></div><div>Tanggal: ").append(esc(r.length>19?r[19]:"-")).append("</div><div>Status: ").append(esc(r[11])).append("</div>");
        h.append("<div class='section'>DATA PELANGGAN</div><div>").append(esc(r[2])).append("</div><div>").append(esc(r[3])).append("</div>");
        h.append("<div class='section'>DATA PERANGKAT</div><div>").append(esc((r[4]+" "+r[5]+" "+r[6]).trim())).append("</div><div>IMEI/Serial: ").append(esc(r[7])).append("</div>");
        h.append("<div class='section'>KELUHAN & HASIL SERVIS</div><div>Keluhan: ").append(esc(r[8])).append("</div><div>Diagnosis: ").append(esc(r[9])).append("</div><div>Teknisi: ").append(esc(r[10])).append("</div>");
        h.append("<div class='section'>RINCIAN BIAYA</div>");
        h.append("<div class='row'><span>Biaya jasa</span><span>").append(esc(money(serviceFee))).append("</span></div>");
        h.append("<div class='row'><span>Biaya sparepart</span><span>").append(esc(money(partsFee))).append("</span></div>");
        h.append("<div class='row total'><span>TOTAL TAGIHAN</span><span>").append(esc(money(total))).append("</span></div>");
        h.append("<div class='row'><span>Total dibayar</span><span>").append(esc(money(paid))).append("</span></div>");
        h.append("<div class='row value'><span>SISA TAGIHAN</span><span>").append(esc(money(remaining))).append("</span></div>");
        h.append("<div class='section'>SPAREPART DIGUNAKAN</div>");
        if(used.isEmpty())h.append("<div class='muted'>Belum ada sparepart dicatat.</div>");
        else for(String[] p:used)h.append("<div class='row'><span>").append(esc(p[0])).append(" × ").append(esc(p[1])).append("</span><span>").append(esc(money(toLong(p[2])))).append("</span></div>");
        h.append("<div class='section'>GARANSI & CATATAN</div><div>Garansi: ").append(esc(r[17])).append(" hari</div><div>").append(esc(r[18])).append("</div>");
        h.append("<div class='line'></div><div class='thanks'>Terima kasih telah mempercayakan servis kepada kami.<br><br>").append(esc(st[0])).append("<br><span class='muted'>NEXORA DIGITAL</span></div></body></html>");
        return h.toString();
    }
    private void printServiceTicket(String[] r,List<String[]> used){
        try{
            String html=buildServiceTicketHtml(r,used);
            WebView preview=new WebView(this);preview.setBackgroundColor(Color.WHITE);preview.setMinimumHeight(560);preview.setLayoutParams(new LinearLayout.LayoutParams(-1,560));preview.getSettings().setJavaScriptEnabled(false);
            preview.loadDataWithBaseURL("file:///android_asset/",html,"text/html","UTF-8",null);
            new AlertDialog.Builder(this).setTitle("Pratinjau Tiket Service")
                .setView(preview)
                .setPositiveButton("CETAK PRINTER BLUETOOTH",(d,w)->printServiceTicketBluetooth(html))
                .setNeutralButton("Cetak Sistem Android / Wi-Fi",(d,w)->printServiceTicketDocument(r[1],html))
                .setNegativeButton("TUTUP",null).show();
        }catch(Exception e){msg("Tiket gagal disiapkan: "+e.getMessage());}
    }
    private void printServiceTicketDocument(String job,String html){
        PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);WebView web=new WebView(this);
        web.setWebViewClient(new WebViewClient(){@Override public void onPageFinished(WebView view,String url){
            PrintAttributes.MediaSize size=new PrintAttributes.MediaSize("NEXORA_58MM","Thermal 58 mm",2283,10000);
            pm.print("Tiket Servis "+job,view.createPrintDocumentAdapter("Tiket Servis "+job),new PrintAttributes.Builder().setMediaSize(size).setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME).build());
        }});
        web.loadDataWithBaseURL("file:///android_asset/",html,"text/html","UTF-8",null);
    }
    private void serviceDetailItem(LinearLayout parent,String label,String value){
        LinearLayout item=col();item.setPadding(10,8,10,8);item.setBackground(shape(Color.rgb(247,250,255),11,Color.rgb(220,230,246)));
        item.addView(text(label,10,MUTED,true));
        TextView val=text(value==null||value.trim().isEmpty()?"—":value,13,DARK,false);
        val.setPadding(0,3,0,0);item.addView(val);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=6;parent.addView(item,lp);
    }
    private void addServicePart(long serviceId){
        List<String[]> products=database.getProducts();
        if(products.isEmpty()){msg("Belum ada produk. Tambahkan barang melalui Manajemen Produk & Stok.");return;}
        String[] labels=new String[products.size()];
        for(int i=0;i<products.size();i++){String[] p=products.get(i);labels[i]=p[1]+" • "+money(Long.parseLong(p[5]))+" • Stok "+p[6];}
        new AlertDialog.Builder(this).setTitle("Pilih Sparepart / Barang").setItems(labels,(dlg,which)->{
            String[] p=products.get(which);EditText qty=field("Jumlah pemakaian");qty.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);qty.setText("1");
            new AlertDialog.Builder(this).setTitle(p[1]).setMessage("Harga yang dibebankan ke pelanggan: "+money(Long.parseLong(p[5]))+" per unit\nStok tersedia: "+p[6]).setView(qty).setNegativeButton("Batal",null).setPositiveButton("Tambahkan",(d,w)->{
                try{int amount=Integer.parseInt(qty.getText().toString().trim());if(amount<=0)throw new Exception("Jumlah harus lebih dari 0.");if(!database.consumeServicePart(serviceId,Long.parseLong(p[0]),amount,currentUserName))throw new Exception("Stok tidak cukup atau pencatatan gagal.");msg("Sparepart berhasil dicatat. Stok otomatis berkurang dan biaya tiket servis diperbarui.");serviceOrderDetail(serviceId);}
                catch(Exception e){msg(e.getMessage()==null?"Gagal mencatat sparepart.":e.getMessage());}
            }).show();
        }).show();
    }
    private void serviceOrderStatusDialog(String[] r){
        String[] statuses={"DITERIMA","DIPERIKSA","MENUNGGU SPAREPART","DALAM PENGERJAAN","SIAP DIAMBIL","SUDAH DIAMBIL","BATAL"};
        new AlertDialog.Builder(this).setTitle("Perbarui Status Servis").setItems(statuses,(d,w)->{
            EditText diagnosis=field("Diagnosa / catatan teknisi");diagnosis.setText(r[9]);EditText tech=field("Nama teknisi");tech.setText(r[10]);LinearLayout box=col();box.addView(diagnosis);box.addView(tech);
            new AlertDialog.Builder(this).setTitle(statuses[w]).setView(box).setNegativeButton("Batal",null).setPositiveButton("Simpan",(x,y)->{if("SIAP DIAMBIL".equals(statuses[w])&&diagnosis.getText().toString().trim().isEmpty()){msg("Hasil perbaikan wajib diisi sebelum status SIAP DIAMBIL.");return;}if(!database.updateServiceOrderStatus(Long.parseLong(r[0]),statuses[w],diagnosis.getText().toString(),tech.getText().toString())){msg("Status gagal disimpan. Pastikan hasil perbaikan sudah diisi.");return;}render();}).show();
        }).show();
    }
    private void serviceOrderPaymentDialog(String[] r){
        EditText paid=field("Total pembayaran terkumpul");paid.setInputType(2);paid.setText(r[16]);
        new AlertDialog.Builder(this).setTitle("Catat Pembayaran Servis").setMessage("Total tagihan: "+money(Long.parseLong(r[14]))+"\nPembayaran hanya dapat ditambah, tidak dapat dikurangi. Setiap pembayaran baru otomatis masuk ke saldo laci dan riwayat.") .setView(paid).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
            try{long amount=val(paid);if(!database.updateServiceOrderPayment(Long.parseLong(r[0]),amount,currentUserName))throw new Exception("Pembayaran tidak valid atau melebihi total tagihan.");render();}
            catch(Exception e){msg(e.getMessage());}
        }).show();
    }


    private void inventoryHub(){
        title("Kasir & Manajemen Barang","Penjualan, stok, dan pemakaian barang untuk servis dalam satu tempat.");
        LinearLayout hero=col();hero.setPadding(16,18,16,18);hero.setBackground(shape(Color.WHITE,22,Color.rgb(190,211,246)));
        TextView icon=text("▣  🛒  🔧",28,GREEN,true);icon.setGravity(Gravity.CENTER);hero.addView(icon);
        TextView caption=text("SPAREPART  •  AKSESORIS  •  HARDWARE",12,DARK,true);caption.setGravity(Gravity.CENTER);hero.addView(caption);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.bottomMargin=10;content.addView(hero,hp);
        card("🛒  Kasir Penjualan","Jual sparepart, aksesoris, dan hardware dengan foto produk, barcode, keranjang, pembayaran, dan struk.",()->open("Kasir"));
        card("📦  Manajemen Produk & Stok","Tambah/edit produk, foto, kategori, harga modal, harga jual, stok masuk/keluar, dan stok menipis.",()->open("Produk"));
        card("🔧  Pemakaian Barang untuk Servis","Pilih sparepart dari stok dan catat pemakaiannya pada tiket servis. Stok berkurang otomatis.",()->open("Servis"));
        card("📊  Riwayat & Laporan","Lihat transaksi penjualan, pemakaian barang, pergerakan stok, dan ekspor laporan.",()->open("Riwayat"));
        if(isAdmin()){button("Kelola Kategori Produk",()->open("Kategori"));button("Manajemen Stok",()->open("Stok"));button("Laporan & Ekspor",()->open("Laporan"));}
        card("⚠️  Pemeriksaan Barang Tidak Layak Jual","Catat barang retur, rusak, atau pemakaian sendiri. Pengajuan diperiksa Admin sebelum stok disesuaikan.",()->open("Pemeriksaan Barang"));
    }

    private void cashier(){
        title("Kasir","Pilih menu dari katalog bergambar untuk menambahkannya ke keranjang.");
        button("📷 Scan Barcode dengan Kamera",()->scanBarcode());
        button("Masukkan Barcode Manual",()->{EditText e=field("Masukkan kode barcode");new AlertDialog.Builder(this).setTitle("Cari Barcode").setView(e).setNegativeButton("Batal",null).setPositiveButton("Cari",(d,w)->addByBarcode(e.getText().toString())).show();});
        LinearLayout categoryRow=row();TextView allChip=text("Semua",11,Color.WHITE,true);allChip.setPadding(12,8,12,8);allChip.setBackground(shape(Color.rgb(0,84,190),18,0));allChip.setOnClickListener(v->{selectedCategory="Semua";render();});categoryRow.addView(allChip);for(String[] category:database.getCategories()){TextView chip=text(category[1],11,DARK,true);chip.setPadding(12,8,12,8);chip.setBackground(shape(Color.WHITE,18,Color.rgb(211,222,244)));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.leftMargin=6;categoryRow.addView(chip,cp);chip.setOnClickListener(v->{selectedCategory=category[1];render();});}content.addView(categoryRow);
        List<String[]> products=database.getProducts();if(products.isEmpty()){card("Belum ada produk","Tambahkan produk dan foto terlebih dahulu.",()->open("Produk"));}
        else{
            LinearLayout grid=row();grid.setGravity(Gravity.TOP);
            for(String[] product:products){if(!"Semua".equalsIgnoreCase(selectedCategory)&&!selectedCategory.equalsIgnoreCase(product[2]))continue;int count=grid.getChildCount();if(count==2){content.addView(grid);grid=row();grid.setGravity(Gravity.TOP);}LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(0,-2,1);gp.setMargins(4,6,4,0);grid.addView(cashierProduct(product),gp);}if(grid.getChildCount()>0)content.addView(grid);if(!"Semua".equalsIgnoreCase(selectedCategory)){button("Tampilkan Semua Kategori",()->{selectedCategory="Semua";render();});}
        }
        gap();content.addView(text("Keranjang Belanja",18,DARK,true));
        LinearLayout list=col();content.addView(list);long total=0;
        for(int i=0;i<cart.size();i++){String[] item=cart.get(i);long sub=Long.parseLong(item[2])*Long.parseLong(item[3]);total+=sub;final int index=i;card(item[1],item[2]+" × "+money(Long.parseLong(item[3]))+" = "+money(sub),()->new AlertDialog.Builder(this).setItems(new String[]{"Tambah 1","Kurangi 1","Hapus"},(d,w)->{if(w==0)cart.get(index)[2]=String.valueOf(Integer.parseInt(cart.get(index)[2])+1);if(w==1){int q=Integer.parseInt(cart.get(index)[2])-1;if(q<=0)cart.remove(index);else cart.get(index)[2]=String.valueOf(q);}if(w==2)cart.remove(index);render();}).show());}
        gap();card("TOTAL PEMBAYARAN",money(total),null);final long payableTotal=total;
        button("Bayar / Selesaikan Transaksi",()->payment(payableTotal));button("Kosongkan Keranjang",()->{cart.clear();render();});
    }
    private View cashierProduct(String[] p){
        LinearLayout c=col();c.setPadding(8,8,8,10);c.setBackground(shape(Color.WHITE,17,Color.rgb(211,222,244)));
        ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);photo.setBackground(shape(Color.rgb(239,245,255),13,0));c.addView(photo,new LinearLayout.LayoutParams(-1,118));
        if(p.length>7&&p[7]!=null&&!p[7].isEmpty()){try{photo.setImageURI(Uri.parse(p[7]));}catch(Exception ignored){}}else{photo.setImageResource(android.R.drawable.ic_menu_gallery);photo.setScaleType(ImageView.ScaleType.CENTER);}
        TextView name=text(p[1],13,DARK,true);name.setMaxLines(2);c.addView(name);c.addView(text(money(Long.parseLong(p[5])),13,Color.rgb(0,84,190),true));c.addView(text("Stok: "+p[6],10,MUTED,false));c.setOnClickListener(v->addCart(p));return c;
    }
    private void scanBarcode(){
        if(android.os.Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.CAMERA},501);return;}
        launchBarcodeScanner();
    }
    private void launchBarcodeScanner(){new IntentIntegrator(this).setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES).setPrompt("Arahkan kamera ke barcode produk").setBeepEnabled(false).setOrientationLocked(false).initiateScan();}
    private void playScanFeedback(boolean valid){try{final ToneGenerator tone=new ToneGenerator(AudioManager.STREAM_MUSIC,100);if(valid){tone.startTone(ToneGenerator.TONE_PROP_BEEP,150);new Handler().postDelayed(tone::release,350);}else{tone.startTone(ToneGenerator.TONE_PROP_BEEP,120);new Handler().postDelayed(()->tone.startTone(ToneGenerator.TONE_PROP_BEEP,120),230);new Handler().postDelayed(tone::release,550);}}catch(Exception ignored){}}
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==501&&grantResults.length>0&&grantResults[0]==PackageManager.PERMISSION_GRANTED)launchBarcodeScanner();
        if(requestCode==502&&grantResults.length>0&&grantResults[0]==PackageManager.PERMISSION_GRANTED&&pendingBluetoothPrint!=null){Runnable task=pendingBluetoothPrint;pendingBluetoothPrint=null;task.run();}
        else if(requestCode==502)msg("Izin Bluetooth diperlukan untuk mengirim struk ke printer.");
        if(requestCode==503&&grantResults.length>0&&grantResults[0]==PackageManager.PERMISSION_GRANTED)openPrinterPickerForTest();
        else if(requestCode==503)msg("Izin Bluetooth diperlukan untuk membaca printer yang sudah dipasangkan.");
    }
        private void chooseProduct(){List<String[]> ps=database.getProducts();if(ps.isEmpty()){msg("Belum ada produk.");return;}String[] names=new String[ps.size()];for(int i=0;i<ps.size();i++)names[i]=ps.get(i)[1]+" • "+money(Long.parseLong(ps.get(i)[5]))+" • Stok "+ps.get(i)[6];new AlertDialog.Builder(this).setTitle("Pilih Produk").setItems(names,(d,w)->addCart(ps.get(w))).show();}
    private void addByBarcode(String code){
        String value=code==null?"":code.trim();
        if(value.isEmpty()){msg("Barcode kosong. Silakan scan ulang.");return;}
        String[] product=database.getProductByBarcode(value);
        if(product!=null){playScanFeedback(true);addCart(product);return;}
        playScanFeedback(false);
        if(!isAdmin()){msg("Barcode "+value+" belum terdaftar. Minta Admin menambahkan produk ini terlebih dahulu.");return;}
        pendingBarcodeToRegister=value;new AlertDialog.Builder(this).setTitle("PRODUK BELUM TERDAFTAR").setMessage("Barcode "+value+" belum ada di database perangkat ini. Daftarkan produk sekarang?").setNegativeButton("Nanti",(dialog,which)->pendingBarcodeToRegister="").setPositiveButton("Daftarkan",(dialog,which)->productForm(null)).show();
    }
    private void addCart(String[] p){if(Integer.parseInt(p[6])<=0){msg("Stok kosong.");return;}for(String[] c:cart)if(c[0].equals(p[0])){if(Integer.parseInt(c[2])>=Integer.parseInt(p[6])){msg("Jumlah melebihi stok.");return;}c[2]=String.valueOf(Integer.parseInt(c[2])+1);render();return;}cart.add(new String[]{p[0],p[1],"1",p[5]});render();}
    private void payment(long total){
        if(total<=0){msg("Keranjang masih kosong.");return;}
        LinearLayout panel=col();panel.setPadding(18,8,18,12);panel.setBackgroundColor(BG);
        LinearLayout totalCard=col();totalCard.setPadding(18,16,18,16);totalCard.setBackground(shape(Color.WHITE,20,Color.rgb(190,211,246)));
        totalCard.addView(text("TOTAL YANG HARUS DIBAYAR",11,MUTED,true));
        TextView totalValue=text(money(total),25,GREEN,true);LinearLayout.LayoutParams tvp=new LinearLayout.LayoutParams(-1,-2);tvp.topMargin=5;totalCard.addView(totalValue,tvp);panel.addView(totalCard);
        LinearLayout inputCard=col();inputCard.setPadding(16,12,16,14);inputCard.setBackground(shape(Color.WHITE,18,Color.rgb(210,222,244)));
        LinearLayout.LayoutParams icp=new LinearLayout.LayoutParams(-1,-2);icp.topMargin=12;panel.addView(inputCard,icp);
        inputCard.addView(text("UANG DITERIMA",11,DARK,true));
        EditText paid=field("Masukkan nominal pembayaran");paid.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);paid.setTextSize(20);paid.setPadding(12,10,12,10);paid.setBackground(shape(BG,12,Color.rgb(190,211,246)));
        LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2);ep.topMargin=8;inputCard.addView(paid,ep);
        LinearLayout quick=row();LinearLayout.LayoutParams qrp=new LinearLayout.LayoutParams(-1,-2);qrp.topMargin=12;inputCard.addView(text("NOMINAL CEPAT",10,MUTED,true));inputCard.addView(quick,qrp);
        long[] presets={total,((total+9999)/10000)*10000,((total+49999)/50000)*50000,((total+99999)/100000)*100000};
        for(int i=0;i<presets.length;i++){final long amount=presets[i];TextView chip=text(i==0?"UANG PAS":money(amount),10,GREEN,true);chip.setGravity(Gravity.CENTER);chip.setPadding(5,11,5,11);chip.setBackground(shape(BG,11,Color.rgb(190,211,246)));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(3,0,3,0);quick.addView(chip,cp);chip.setOnClickListener(v->paid.setText(String.valueOf(amount)));}
        LinearLayout changeCard=col();changeCard.setPadding(16,13,16,13);changeCard.setBackground(shape(Color.WHITE,18,Color.rgb(190,211,246)));LinearLayout.LayoutParams ccp=new LinearLayout.LayoutParams(-1,-2);ccp.topMargin=12;panel.addView(changeCard,ccp);
        changeCard.addView(text("KEMBALIAN",11,MUTED,true));TextView changeValue=text(money(0),20,DARK,true);LinearLayout.LayoutParams cvp=new LinearLayout.LayoutParams(-1,-2);cvp.topMargin=4;changeCard.addView(changeValue,cvp);
        paid.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){try{long received=s.length()==0?0:Long.parseLong(s.toString());changeValue.setText(received>=total?money(received-total):"Uang masih kurang "+money(total-received));changeValue.setTextColor(received>=total?GREEN:Color.rgb(190,55,55));}catch(Exception e){changeValue.setText(money(0));}}public void afterTextChanged(android.text.Editable e){}});
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(panel);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("PEMBAYARAN TRANSAKSI").setView(scroll).setNegativeButton("Batal",null).setPositiveButton("Simpan Transaksi",null).create();
        dialog.setOnShowListener(x->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{long amount=val(paid);if(amount<total)throw new Exception("Uang diterima kurang dari total.");String invoice="NX"+new SimpleDateFormat("yyyyMMddHHmmss",Locale.US).format(new Date());ArrayList<String[]> items=new ArrayList<>();for(String[] item:cart)items.add(item.clone());if(!database.checkout(cart,amount,invoice,currentUserName))throw new Exception("Stok tidak cukup atau transaksi gagal.");long change=amount-total;cart.clear();dialog.dismiss();showReceiptPreview("Struk "+invoice,invoice,items,total,amount,change,currentUserName);}catch(Exception e){msg(e.getMessage());}}));
        dialog.show();
    }

    private String receipt(String inv,List<String[]> items,long total,long paid,long change,String cashierName){
        String[] st=database.getStore();StringBuilder b=new StringBuilder();
        b.append(st[0]).append("\n").append(st[1]).append("\n").append(st[2]).append("\n");
        b.append("--------------------------------\nNo: ").append(inv).append("\nTanggal: ").append(new SimpleDateFormat("dd-MM-yyyy HH:mm",new Locale("id","ID")).format(new Date())).append("\nKasir: ").append(cashierName).append("\n--------------------------------\n");
        for(String[] it:items){long sub=Long.parseLong(it[2])*Long.parseLong(it[3]);b.append(it[1]).append("\n").append(it[2]).append(" x ").append(money(Long.parseLong(it[3]))).append(" = ").append(money(sub)).append("\n");}
        b.append("--------------------------------\nSubtotal: ").append(money(total)).append("\nGRAND TOTAL: ").append(money(total)).append("\nTunai: ").append(money(paid)).append("\nKembali: ").append(money(change)).append("\n\nTerima kasih telah berbelanja!\nSemoga hari Anda menyenangkan.\n").append(st[0]);return b.toString();
    }
    private String esc(String v){return v==null?"":v.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");}
    private String logoDataUri(){
        String uri=database.getStore()[3];if(uri==null||uri.isEmpty())return "";
        try(InputStream in=getContentResolver().openInputStream(Uri.parse(uri));ByteArrayOutputStream out=new ByteArrayOutputStream()){
            Bitmap bm=BitmapFactory.decodeStream(in);if(bm==null)return "";bm.compress(Bitmap.CompressFormat.PNG,100,out);return "data:image/png;base64,"+Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);
        }catch(Exception e){return "";}
    }
    private String buildReceiptHtml(String invoice,List<String[]> items,long total,long paid,long change,String cashierName){
        String[] st=database.getStore();String logo=logoDataUri();
        StringBuilder h=new StringBuilder("<!doctype html><html><head><meta charset='utf-8'><style>@font-face{font-family:'Poppins';src:url('fonts/Poppins-Regular.ttf') format('truetype')}@page{size:58mm auto;margin:2mm}*{box-sizing:border-box}body{font-family:'Poppins',sans-serif;width:54mm;margin:0 auto;color:#000;font-size:10px;line-height:1.35}.center{text-align:center}.logo{max-width:28mm;max-height:22mm;object-fit:contain;margin:0 auto 5px}.brand{font-size:16px;font-weight:bold}.line{border-top:1px dashed #000;margin:7px 0}.item{margin:5px 0}.row{display:flex;justify-content:space-between;gap:4px}.total{font-size:13px;font-weight:bold}.thanks{margin-top:12px;text-align:center}</style></head><body>");
        h.append("<div class='center'>");if(!logo.isEmpty())h.append("<img class='logo' src='").append(logo).append("'>");
        h.append("<div class='brand'>").append(esc(st[0])).append("</div><div>").append(esc(st[1])).append("</div><div>").append(esc(st[2])).append("</div></div><div class='line'></div>");
        h.append("<div>No. Transaksi: ").append(esc(invoice)).append("</div><div>Tanggal: ").append(esc(new SimpleDateFormat("dd-MM-yyyy HH:mm",new Locale("id","ID")).format(new Date()))).append("</div><div>Kasir: ").append(esc(cashierName)).append("</div><div class='line'></div>");
        for(String[] it:items){long qty=Long.parseLong(it[2]),price=Long.parseLong(it[3]);h.append("<div class='item'><div>").append(esc(it[1])).append("</div><div class='row'><span>").append(qty).append(" x ").append(esc(money(price))).append("</span><span>").append(esc(money(qty*price))).append("</span></div></div>");}
        h.append("<div class='line'></div><div class='row'><span>Subtotal</span><span>").append(esc(money(total))).append("</span></div><div class='row total'><span>GRAND TOTAL</span><span>").append(esc(money(total))).append("</span></div><div class='row'><span>TUNAI</span><span>").append(esc(money(paid))).append("</span></div><div class='row'><span>KEMBALI</span><span>").append(esc(money(change))).append("</span></div><div class='line'></div><div class='thanks'>Terima kasih telah berbelanja!<br>Semoga hari Anda menyenangkan.<br><br>").append(esc(st[0])).append("</div></body></html>");
        return h.toString();
    }
    private void showReceiptPreview(String job,String invoice,List<String[]> items,long total,long paid,long change,String cashierName){
        WebView preview=new WebView(this);preview.setBackgroundColor(Color.WHITE);preview.setMinimumHeight(560);preview.setLayoutParams(new LinearLayout.LayoutParams(-1,560));preview.getSettings().setJavaScriptEnabled(false);
        preview.loadDataWithBaseURL("file:///android_asset/",buildReceiptHtml(invoice,items,total,paid,change,cashierName),"text/html","UTF-8",null);
        new AlertDialog.Builder(this).setTitle("Pratinjau Struk").setView(preview)
            .setPositiveButton("CETAK BLUETOOTH • RPP-02N",(d,w)->printBluetoothReceipt(invoice,items,total,paid,change,cashierName))
            .setNeutralButton("Cetak Sistem Android / Wi-Fi",(d,w)->printReceiptDocument(job,invoice,items,total,paid,change,cashierName))
            .setNegativeButton("Bagikan",(d,w)->shareText(receipt(invoice,items,total,paid,change,cashierName))).show();
    }
    private void printReceiptDocument(String job,String invoice,List<String[]> items,long total,long paid,long change,String cashierName){
        PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);WebView web=new WebView(this);
        web.setWebViewClient(new WebViewClient(){@Override public void onPageFinished(WebView view,String url){PrintAttributes.MediaSize size=new PrintAttributes.MediaSize("NEXORA_58MM","Thermal 58 mm",2283,10000);pm.print(job,view.createPrintDocumentAdapter(job),new PrintAttributes.Builder().setMediaSize(size).setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME).build());}});
        web.loadDataWithBaseURL("file:///android_asset/",buildReceiptHtml(invoice,items,total,paid,change,cashierName),"text/html","UTF-8",null);
    }
    private void printBluetoothReceipt(String invoice,List<String[]> items,long total,long paid,long change,String cashierName){
        if(android.os.Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){
            pendingBluetoothPrint=()->printBluetoothReceipt(invoice,items,total,paid,change,cashierName);requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},502);return;
        }
        BluetoothAdapter adapter=BluetoothAdapter.getDefaultAdapter();if(adapter==null){msg("Perangkat ini tidak memiliki Bluetooth.");return;}
        if(!adapter.isEnabled()){msg("Aktifkan Bluetooth terlebih dahulu.");return;}
        try{
            Set<BluetoothDevice> paired=adapter.getBondedDevices();if(paired==null||paired.isEmpty()){msg("Belum ada printer yang dipasangkan. Pasangkan printer dari pengaturan Bluetooth HP terlebih dahulu.");return;}
            ArrayList<BluetoothDevice> devices=new ArrayList<>(paired);
            Collections.sort(devices,(a,b)->String.valueOf(a.getName()).compareToIgnoreCase(String.valueOf(b.getName())));
            String saved=getPrinterPreferences().getString("mac","");
            BluetoothDevice remembered=null;
            for(BluetoothDevice d:devices)if(d.getAddress().equals(saved)){remembered=d;break;}
            if(remembered!=null){sendEscPos(remembered,invoice,items,total,paid,change,cashierName);return;}
            showBluetoothDevicePicker(devices,invoice,items,total,paid,change,cashierName);
        }catch(SecurityException e){msg("Izin Bluetooth belum diberikan.");}
    }
    private android.content.SharedPreferences getPrinterPreferences(){return getSharedPreferences("nexora_printer",MODE_PRIVATE);}
    private void showBluetoothDevicePicker(ArrayList<BluetoothDevice> devices,String invoice,List<String[]> items,long total,long paid,long change,String cashierName){
        String[] labels=new String[devices.size()];
        for(int i=0;i<devices.size();i++)labels[i]=(devices.get(i).getName()==null?"Printer Bluetooth":devices.get(i).getName())+"\n"+devices.get(i).getAddress();
        new AlertDialog.Builder(this).setTitle("Pilih Printer Bluetooth").setItems(labels,(dialog,which)->{
            BluetoothDevice selected=devices.get(which);
            getPrinterPreferences().edit().putString("mac",selected.getAddress()).putString("name",selected.getName()==null?"Printer Bluetooth":selected.getName()).apply();
            sendEscPos(selected,invoice,items,total,paid,change,cashierName);
        }).setNegativeButton("Batal",null).show();
    }
    private void sendEscPos(BluetoothDevice device,String invoice,List<String[]> items,long total,long paid,long change,String cashierName){
        renderHtmlAndPrintBluetooth(device,buildReceiptHtml(invoice,items,total,paid,change,cashierName));
    }
    // Satu jalur cetak Bluetooth dipakai bersama oleh struk transaksi UMKM dan tiket service.
    private void renderHtmlAndPrintBluetooth(BluetoothDevice device,String html){
        final float density=getResources().getDisplayMetrics().density;
        final int renderWidth=Math.round(204f*density);
        final WebView renderer=new WebView(this);renderer.getSettings().setJavaScriptEnabled(false);renderer.getSettings().setLoadsImagesAutomatically(true);renderer.setBackgroundColor(Color.WHITE);renderer.setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        renderer.setWebViewClient(new WebViewClient(){@Override public void onPageFinished(WebView view,String url){view.postDelayed(()->{try{
            int cssHeight=Math.max(1,view.getContentHeight());int renderHeight=Math.max(120,Math.round(cssHeight*view.getScale()));renderHeight=Math.min(renderHeight,16000);
            view.measure(View.MeasureSpec.makeMeasureSpec(renderWidth,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(renderHeight,View.MeasureSpec.EXACTLY));view.layout(0,0,renderWidth,renderHeight);view.invalidate();
            Bitmap receiptBitmap=Bitmap.createBitmap(renderWidth,renderHeight,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(receiptBitmap);canvas.drawColor(Color.WHITE);view.draw(canvas);
            int ink=0;for(int y=0;y<renderHeight;y+=Math.max(1,renderHeight/80))for(int x=0;x<renderWidth;x+=Math.max(1,renderWidth/40)){int c=receiptBitmap.getPixel(x,y);if(Color.red(c)<210||Color.green(c)<210||Color.blue(c)<210)ink++;}
            ViewGroup parent=(ViewGroup)view.getParent();if(parent!=null)parent.removeView(view);view.destroy();
            if(ink<3){receiptBitmap.recycle();runOnUiThread(()->msg("Pratinjau struk belum selesai dirender. Silakan coba cetak sekali lagi."));return;}sendEscPosBitmapToDevice(device,receiptBitmap);
        }catch(Exception e){ViewGroup parent=(ViewGroup)view.getParent();if(parent!=null)parent.removeView(view);view.destroy();runOnUiThread(()->msg("Gagal menyiapkan gambar struk: "+e.getMessage()));}},1000);}});
        addContentView(renderer,new ViewGroup.LayoutParams(renderWidth,ViewGroup.LayoutParams.WRAP_CONTENT));renderer.loadDataWithBaseURL("file:///android_asset/",html,"text/html","UTF-8",null);
    }
    private void printServiceTicketBluetooth(String html){
        if(android.os.Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){pendingBluetoothPrint=()->printServiceTicketBluetooth(html);requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},502);return;}
        BluetoothAdapter adapter=BluetoothAdapter.getDefaultAdapter();if(adapter==null){msg("Perangkat ini tidak memiliki Bluetooth.");return;}if(!adapter.isEnabled()){msg("Aktifkan Bluetooth terlebih dahulu.");return;}
        try{Set<BluetoothDevice> paired=adapter.getBondedDevices();if(paired==null||paired.isEmpty()){msg("Belum ada printer yang dipasangkan. Pasangkan printer dari pengaturan Bluetooth HP terlebih dahulu.");return;}
            ArrayList<BluetoothDevice> devices=new ArrayList<>(paired);Collections.sort(devices,(a,b)->String.valueOf(a.getName()).compareToIgnoreCase(String.valueOf(b.getName())));
            String saved=getPrinterPreferences().getString("mac","");BluetoothDevice selected=null;for(BluetoothDevice d:devices)if(d.getAddress().equals(saved)){selected=d;break;}
            if(selected!=null){renderHtmlAndPrintBluetooth(selected,html);return;}String[] labels=new String[devices.size()];
            for(int i=0;i<devices.size();i++)labels[i]=(devices.get(i).getName()==null?"Printer Bluetooth":devices.get(i).getName())+"\\n"+devices.get(i).getAddress();
            new AlertDialog.Builder(this).setTitle("Pilih Printer Bluetooth").setItems(labels,(dialog,which)->{BluetoothDevice chosen=devices.get(which);getPrinterPreferences().edit().putString("mac",chosen.getAddress()).putString("name",chosen.getName()==null?"Printer Bluetooth":chosen.getName()).apply();renderHtmlAndPrintBluetooth(chosen,html);}).setNegativeButton("Batal",null).show();
        }catch(SecurityException e){msg("Izin Bluetooth belum diberikan.");}
    }
    private void sendEscPosBitmapToDevice(BluetoothDevice device,Bitmap receiptBitmap){
        new Thread(()->{
            BluetoothSocket socket=null;
            try{
                UUID spp=UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
                try{socket=device.createRfcommSocketToServiceRecord(spp);socket.connect();}
                catch(Exception secureError){try{if(socket!=null)socket.close();}catch(Exception ignored){}socket=null;}
                if(socket==null||!socket.isConnected()){
                    try{socket=device.createInsecureRfcommSocketToServiceRecord(spp);socket.connect();}
                    catch(Exception insecureError){try{if(socket!=null)socket.close();}catch(Exception ignored){}socket=null;}
                }
                if(socket==null||!socket.isConnected()){
                    java.lang.reflect.Method method=device.getClass().getMethod("createRfcommSocket",int.class);
                    socket=(BluetoothSocket)method.invoke(device,1);socket.connect();
                }
                OutputStream out=socket.getOutputStream();
                out.write(new byte[]{0x1B,0x40});
                out.write(new byte[]{0x1B,0x61,0x00});
                writeEscPosBitmap(out,receiptBitmap);
                out.write(new byte[]{0x0A,0x0A,0x0A});
                out.write(new byte[]{0x1D,0x56,0x00});
                out.flush();socket.close();receiptBitmap.recycle();
                runOnUiThread(()->msg("Struk berhasil dicetak dengan format gambar sesuai pratinjau."));
            }catch(Exception e){
                try{if(socket!=null)socket.close();}catch(Exception ignored){}
                if(!receiptBitmap.isRecycled())receiptBitmap.recycle();
                runOnUiThread(()->msg("Gagal mencetak Bluetooth: "+e.getMessage()));
            }
        }).start();
    }
    private void writePrinterText(OutputStream out,String value)throws IOException{
        if(value==null)return;
        // Keep printer text in a predictable single-byte code page; replace unsupported glyphs.
        String safe=value.replace("₩","W").replace("Rp","Rp");
        safe=safe.replaceAll("[^\\x20-\\x7E\\r\\n\\t]","?");
        out.write(safe.getBytes("US-ASCII"));
    }
    private void writeEscPosBitmap(OutputStream out,Bitmap source)throws IOException{
        int width=384;int height=Math.max(1,source.getHeight()*width/source.getWidth());Bitmap bitmap=Bitmap.createScaledBitmap(source,width,height,true);
        int bytesPerRow=(width+7)/8;byte[] data=new byte[bytesPerRow*height];
        for(int y=0;y<height;y++)for(int x=0;x<width;x++){int color=bitmap.getPixel(x,y);int gray=(Color.red(color)+Color.green(color)+Color.blue(color))/3;if(gray<170)data[y*bytesPerRow+x/8]|=(byte)(0x80>>(x%8));}
        out.write(new byte[]{0x1D,0x76,0x30,0x00,(byte)(bytesPerRow&0xFF),(byte)((bytesPerRow>>8)&0xFF),(byte)(height&0xFF),(byte)((height>>8)&0xFF)});out.write(data);bitmap.recycle();
    }
        private void shareText(String s){Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,s);startActivity(Intent.createChooser(i,"Bagikan struk"));}
    private void history(){
        title("Riwayat Transaksi","Cari dan buka detail transaksi yang tersimpan di perangkat.");
        EditText search=field("admin".equals(currentUserRole)?"Cari nomor transaksi atau nama kasir":"Cari nomor transaksi");content.addView(search);
        LinearLayout list=col();content.addView(list);
        Runnable refresh=()->{
            list.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);List<String[]> rows="admin".equals(currentUserRole)?database.getTransactions():database.getTransactionsForCashier(currentUserName);
            for(String[] t:rows){String invoice=t[1]==null?"":t[1],cashier=t.length>6?t[6]:"";if(!invoice.toLowerCase(Locale.ROOT).contains(q)&&!cashier.toLowerCase(Locale.ROOT).contains(q))continue;
                LinearLayout item=col();item.setPadding(14,13,14,13);item.setBackground(shape(Color.WHITE,18,Color.rgb(211,222,244)));
                LinearLayout top=row();top.addView(text(invoice,14,DARK,true),new LinearLayout.LayoutParams(0,-2,1));TextView badge=text("SELESAI",9,Color.rgb(41,150,94),true);badge.setPadding(9,5,9,5);badge.setBackground(shape(Color.rgb(226,248,237),14,0));top.addView(badge);item.addView(top);
                item.addView(text(t[2],11,MUTED,false));LinearLayout bottom=row();bottom.addView(text("Kasir: "+(cashier.isEmpty()?"-":cashier),11,MUTED,false),new LinearLayout.LayoutParams(0,-2,1));bottom.addView(text(money(Long.parseLong(t[3])),16,Color.rgb(0,84,190),true));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.topMargin=8;item.addView(bottom,bp);
                LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2);ip.topMargin=8;list.addView(item,ip);item.setOnClickListener(v->transactionDetail(t));
            }
            if(list.getChildCount()==0)card("Tidak ada transaksi","Transaksi yang sesuai pencarian akan tampil di sini.",null);
        };refresh.run();search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}public void afterTextChanged(android.text.Editable e){}});
    }
    private void expenses(){
        if(!requireAdmin("Pencatatan pengeluaran"))return;
        title("Pengeluaran Hari Ini","Catat pengeluaran agar perhitungan sisa uang di laci lebih jelas.");
        button("＋ Catat Pengeluaran",()->{
            LinearLayout form=col();EditText amount=field("Nominal pengeluaran (angka)"),note=field("Keterangan pengeluaran");form.addView(amount);form.addView(note);
            new AlertDialog.Builder(this).setTitle("Catat Pengeluaran").setView(form).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{try{long value=val(amount);if(value<=0||note.getText().toString().trim().isEmpty())throw new Exception("Nominal dan keterangan wajib diisi.");if(database.addExpense(value,note.getText().toString())<0)throw new Exception("Pengeluaran gagal disimpan.");render();}catch(Exception e){msg(e.getMessage());}}).show();
        });
        for(String[] e:database.getTodayExpenseRows())card(e[2],e[3]+" • "+money(Long.parseLong(e[1])),null);
        card("Total Pengeluaran",money(database.getTodayExpenses()),null);
        card("Sisa Uang Laci",money(database.getTodayDrawerBalance()),null);content.addView(text("Dihitung dari total penjualan hari ini + kas masuk (termasuk modal awal) - kas keluar - pengeluaran yang dicatat.",11,MUTED,false));
    }
        private void transactionDetail(String[] t){StringBuilder b=new StringBuilder("Invoice: "+t[1]+"\nTanggal: "+t[2]+"\nKasir: "+(t.length>6?t[6]:"-")+"\n\n");for(String[] i:database.getTransactionItems(Long.parseLong(t[0])))b.append(i[0]).append(" × ").append(i[1]).append(" = ").append(money(Long.parseLong(i[3]))).append("\n");b.append("\nTotal: ").append(money(Long.parseLong(t[3]))).append("\nBayar: ").append(money(Long.parseLong(t[4]))).append("\nKembali: ").append(money(Long.parseLong(t[5])));new AlertDialog.Builder(this).setTitle("Detail Transaksi").setMessage(b.toString()).setPositiveButton("Bagikan Struk",(d,w)->shareText(b.toString())).setNegativeButton("Tutup",null).show();}
    private void reports(){
        if(!requireAdmin("Laporan penjualan"))return;
        title("Laporan Penjualan","Ringkasan berdasarkan periode berjalan.");
        for(String period:new String[]{"Hari","Bulan","Tahun"}){long[] s=database.getPeriodSummary(period);card("Penjualan "+(period.equals("Hari")?"Hari Ini":period+" Ini"),money(s[0])+" • "+s[1]+" transaksi",null);}
        button("📊 Ekspor Laporan Excel (.xlsx)",()->exportExcel(false));
        button("Ekspor Laporan CSV",()->exportCsv());
        button("Ekspor Laporan PDF",()->exportPdfReport());
    }
    private void settings(){
        if(!requireAdmin("Pengaturan toko dan data"))return;title("Pengaturan","Identitas toko dan pengelolaan data.");card("🏪 Identitas Toko","Nama, alamat, nomor telepon",()->open("Identitas Toko"));card("🖨 Cetak Struk / Printer","Cetak melalui layanan print Android; printer Bluetooth perlu dipasangkan dan layanan cetaknya tersedia.",()->open("Printer Bluetooth"));card("⬇ Backup Database Teknis","Simpan cadangan data servis, produk, transaksi, dan foto dalam file terenkripsi dengan kata sandi.",()->backup());card("⬆ Restore Database Teknis","Pulihkan data teknis dari file cadangan NEXORA.",()->restore());card("ⓘ Tentang Aplikasi","SERVICE & KASIR HP • "+LicenseManager.getPackage(this)+" • NEXORA DIGITAL",()->open("Tentang Aplikasi"));}
    
    private void profile(){
        title("Profil & Akun","Akun pengguna dan informasi aktivasi lisensi aplikasi.");
        card("Sedang Login: "+currentUserName,currentUsername+" • "+(currentUserRole.equals("admin")?"ADMIN":"KASIR"),null);
        card("NEXORA DIGITAL","Teknologi Mudah, Bisnis Lebih Maju.",null);
        card("Penyimpanan","Database produk, transaksi, servis, dan akun disimpan di perangkat menggunakan SQLite.",null);
        card("Mode penggunaan","Login dan fitur operasional dapat digunakan offline setelah lisensi aktif.",null);
        card("Lisensi Aktif",LicenseManager.getPackage(this)+" • Permanen satu kali aktivasi\nID Aktivasi: "+LicenseManager.getStoreId(this),null);
        button("Kelola Identitas Toko",()->open("Identitas Toko"));
        if(currentUserRole.equals("admin"))button("Kelola Akun Kasir",()->open("Akun Kasir"));
        button("KELUAR / GANTI AKUN",()->new AlertDialog.Builder(this).setTitle("Keluar dari akun?").setMessage("Anda akan kembali ke halaman login.").setNegativeButton("Batal",null).setPositiveButton("Keluar",(d,w)->{currentUserName="";currentUsername="";currentUserRole="cashier";pageHistory.clear();showAuth(false);}).show());
    }
    private void userManagement(){
        if(!"admin".equals(currentUserRole)){msg("Akses ditolak. Hanya Admin yang dapat mengelola akun kasir.");back();return;}
        title("Kelola Akun Kasir","Kelola akses karyawan. Setiap akun ditampilkan dalam kotak terpisah.");
        LinearLayout addBody=col();addBody.addView(text("Buat username dan password khusus untuk setiap karyawan.",12,MUTED,false));
        Button add=new Button(this);add.setText("＋ TAMBAH AKUN KASIR");add.setAllCaps(false);add.setTextColor(Color.WHITE);add.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(0,84,190)));add.setOnClickListener(v->createCashierDialog());
        LinearLayout.LayoutParams addLp=new LinearLayout.LayoutParams(-1,-2);addLp.topMargin=9;addBody.addView(add,addLp);
        addProductFormCard(content,"＋ TAMBAH AKUN KASIR",addBody);
        int count=0;
        for(String[] u:database.getUsers()){
            count++;boolean active="1".equals(u[4]);
            LinearLayout body=col();
            LinearLayout top=row();TextView badge=text(active?"● AKTIF":"● NONAKTIF",11,active?Color.rgb(0,130,75):Color.rgb(180,75,65),true);top.addView(badge);
            TextView role=text("KARYAWAN / KASIR",10,MUTED,true);role.setGravity(Gravity.RIGHT);top.addView(role,new LinearLayout.LayoutParams(0,-2,1));body.addView(top);
            body.addView(text(u[2],16,DARK,true));
            body.addView(text("Username: "+u[1],12,MUTED,false));
            body.addView(text("Hak akses: "+u[3].toUpperCase(Locale.ROOT),11,MUTED,false));
            if(u[1].equals(currentUsername))body.addView(text("Akun yang sedang digunakan — status tidak dapat diubah dari sesi ini.",11,Color.rgb(0,84,190),true));
            else{
                Button toggle=new Button(this);toggle.setText(active?"NONAKTIFKAN AKUN":"AKTIFKAN AKUN");toggle.setAllCaps(false);toggle.setTextColor(Color.WHITE);toggle.setBackgroundTintList(android.content.res.ColorStateList.valueOf(active?Color.rgb(190,65,65):Color.rgb(0,125,85)));
                toggle.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Ubah Status Akun").setMessage("Apakah Anda yakin ingin "+(active?"menonaktifkan":"mengaktifkan")+" akun "+u[1]+"?").setNegativeButton("Batal",null).setPositiveButton("Ya",(d,w)->{database.setUserActive(Long.parseLong(u[0]),!active);render();}).show());
                LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=8;body.addView(toggle,tp);
            }
            addProductFormCard(content,"AKUN "+count,body);
        }
        if(count==0)card("Belum Ada Akun Kasir","Tekan Tambah Akun Kasir untuk membuat akun karyawan pertama.",null);
    }
    private void createCashierDialog(){
        if(!"admin".equals(currentUserRole)){msg("Akses ditolak. Hanya Admin yang dapat menambah akun kasir.");return;}
        LinearLayout form=col();form.setPadding(4,4,4,4);
        EditText username=field("Username (minimal 3 karakter)"),name=field("Nama lengkap kasir"),password=field("Password (minimal 6 karakter)"),confirm=field("Ulangi password");
        password.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);confirm.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        addProductFormCard(form,"IDENTITAS LOGIN",username);addProductFormCard(form,"NAMA KARYAWAN",name);
        addProductFormCard(form,"BUAT PASSWORD",password);addProductFormCard(form,"KONFIRMASI PASSWORD",confirm);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(form);
        new AlertDialog.Builder(this).setTitle("Tambah Akun Kasir").setView(scroll).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
            String pw=password.getText().toString();
            if(!pw.equals(confirm.getText().toString())){msg("Konfirmasi password tidak sama.");return;}
            if(!database.createUser(username.getText().toString(),name.getText().toString(),pw,"cashier")){msg("Gagal membuat akun. Periksa data atau username sudah digunakan.");return;}
            msg("Akun kasir berhasil dibuat.");render();
        }).show();
    }

    private void openPrinterPickerForTest(){
        try{
            BluetoothAdapter adapter=BluetoothAdapter.getDefaultAdapter();
            if(adapter==null){msg("HP tidak memiliki Bluetooth.");return;}
            if(!adapter.isEnabled()){msg("Aktifkan Bluetooth HP terlebih dahulu.");return;}
            Set<BluetoothDevice> paired=adapter.getBondedDevices();
            if(paired==null||paired.isEmpty()){msg("Pasangkan printer melalui Pengaturan Bluetooth HP terlebih dahulu.");return;}
            showBluetoothDevicePicker(new ArrayList<>(paired),"TES-PRINTER",new ArrayList<>(),0,0,0,"NEXORA TEST");
        }catch(SecurityException e){msg("Izin Bluetooth belum diberikan.");}
    }

    private void settingsSubpage(){
        if(!requireAdmin("Pengaturan toko dan printer"))return;
        if(currentPage.equals("Identitas Toko")){
            title("Identitas Toko","Atur informasi usaha yang akan ditampilkan pada struk pelanggan.");
            String[] st=database.getStore();
            selectedStoreLogo=st[3]==null?"":st[3];
            EditText n=field("Masukkan nama toko / usaha");
            EditText a=field("Masukkan alamat lengkap toko");
            EditText p=field("Masukkan nomor WhatsApp / telepon");
            n.setText(st[0]);a.setText(st[1]);p.setText(st[2]);
            a.setSingleLine(false);a.setMinLines(3);a.setGravity(Gravity.TOP|Gravity.START);a.setPadding(14,13,14,13);
            p.setInputType(android.text.InputType.TYPE_CLASS_PHONE);

            LinearLayout logoSection=col();logoSection.setGravity(Gravity.CENTER);logoSection.setPadding(14,14,14,14);
            logoSection.setBackground(shape(BG,16,Color.rgb(211,222,244)));
            storeLogoPreview=new ImageView(this);storeLogoPreview.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            storeLogoPreview.setBackground(shape(Color.WHITE,16,Color.rgb(220,230,246)));
            logoSection.addView(storeLogoPreview,new LinearLayout.LayoutParams(124,124));
            if(!selectedStoreLogo.isEmpty()){
                try{storeLogoPreview.setImageURI(Uri.parse(selectedStoreLogo));}
                catch(Exception ignored){storeLogoPreview.setImageResource(android.R.drawable.ic_menu_gallery);}
            }else storeLogoPreview.setImageResource(android.R.drawable.ic_menu_gallery);
            TextView logoHint=text("Gunakan logo yang jelas dan mudah dikenali.",11,MUTED,false);logoHint.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams logoHintLp=new LinearLayout.LayoutParams(-1,-2);logoHintLp.topMargin=9;logoSection.addView(logoHint,logoHintLp);
            Button chooseLogo=new Button(this);chooseLogo.setText("PILIH LOGO DARI GALERI");chooseLogo.setAllCaps(false);
            chooseLogo.setOnClickListener(v->{Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.addCategory(Intent.CATEGORY_OPENABLE);pick.setType("image/*");startActivityForResult(pick,107);});
            LinearLayout.LayoutParams chooseLp=new LinearLayout.LayoutParams(-1,-2);chooseLp.topMargin=10;logoSection.addView(chooseLogo,chooseLp);
            addProductFormCard(content,"① LOGO / IDENTITAS VISUAL",logoSection);

            LinearLayout dataSection=col();
            dataSection.addView(text("Nama ini menjadi identitas utama usaha pada struk.",11,MUTED,false));
            LinearLayout.LayoutParams nameLp=new LinearLayout.LayoutParams(-1,-2);nameLp.topMargin=7;dataSection.addView(n,nameLp);
            LinearLayout.LayoutParams addressLp=new LinearLayout.LayoutParams(-1,-2);addressLp.topMargin=10;dataSection.addView(a,addressLp);
            LinearLayout.LayoutParams phoneLp=new LinearLayout.LayoutParams(-1,-2);phoneLp.topMargin=10;dataSection.addView(p,phoneLp);
            addProductFormCard(content,"② INFORMASI TOKO",dataSection);

            LinearLayout info=col();info.setPadding(12,11,12,11);info.setBackground(shape(Color.rgb(232,241,255),14,0));
            info.addView(text("PERHATIAN",11,Color.rgb(0,84,190),true));
            TextView infoText=text("Periksa kembali nama, alamat, dan nomor kontak. Logo serta informasi toko akan digunakan pada tampilan dan cetakan struk.",12,DARK,false);
            LinearLayout.LayoutParams infoTextLp=new LinearLayout.LayoutParams(-1,-2);infoTextLp.topMargin=5;info.addView(infoText,infoTextLp);
            addProductFormCard(content,"③ PETUNJUK",info);

            LinearLayout saveBox=col();saveBox.setPadding(4,2,4,2);
            Button saveStore=new Button(this);saveStore.setText("SIMPAN IDENTITAS TOKO");saveStore.setAllCaps(false);
            saveStore.setTextColor(Color.WHITE);saveStore.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(0,84,190)));
            saveStore.setOnClickListener(v->{
                if(n.getText().toString().trim().isEmpty()){msg("Nama toko wajib diisi.");n.requestFocus();return;}
                database.saveStore(n.getText().toString().trim(),a.getText().toString().trim(),p.getText().toString().trim(),selectedStoreLogo);
                msg("Identitas toko dan logo berhasil disimpan.");
            });
            saveBox.addView(saveStore);addProductFormCard(content,"④ SIMPAN PERUBAHAN",saveBox);
        }else if(currentPage.equals("Printer Bluetooth")){
            title("Printer Thermal","Hubungkan printer Bluetooth Classic yang mendukung ESC/POS. Target utama: thermal 58 mm.");
            String savedMac=getPrinterPreferences().getString("mac","");
            String savedName=getPrinterPreferences().getString("name","Belum dipilih");
            card("Printer tersimpan",savedMac.isEmpty()?"Belum ada printer pilihan":savedName+"\n"+savedMac,null);
            button("Pilih / Ganti Printer Bluetooth",()->{
                if(android.os.Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},503);return;}
                openPrinterPickerForTest();
            });
            button("Lupakan Printer Tersimpan",()->{getPrinterPreferences().edit().clear().apply();msg("Pilihan printer dihapus.");render();});
            button("Cetak Tes 58 mm",()->{ArrayList<String[]> sample=new ArrayList<>();sample.add(new String[]{"0","Tes Printer NEXORA","2","12000"});sample.add(new String[]{"0","Kertas Thermal 58 mm","1","8000"});printBluetoothReceipt("TES-PRINTER",sample,32000,50000,18000,"NEXORA TEST");});
            card("Kompatibilitas","Mendukung printer Bluetooth Classic SPP dengan perintah ESC/POS. Printer BLE-only, protokol tertutup, atau printer yang memerlukan aplikasi/driver khusus mungkin tidak kompatibel tanpa dukungan tambahan.",null);
            card("Pengaturan kertas","Lebar target 58 mm: 384 dot pada 203 DPI. Logo dan teks dikirim sebagai perintah ESC/POS.",null);
        }else if(currentPage.equals("Tentang Aplikasi")){aboutNexora();}else settings();
    }
    private void aboutNexora(){
        title("Tentang NEXORA","Informasi produk, ruang lingkup fitur, penyimpanan, dan proses pengujian aplikasi.");
        LinearLayout hero=col();hero.setGravity(Gravity.CENTER);hero.setPadding(16,18,16,18);hero.setBackground(shape(Color.WHITE,20,Color.rgb(190,211,246)));
        TextView brand=text("NEXORA DIGITAL",21,Color.rgb(0,84,190),true);brand.setGravity(Gravity.CENTER);hero.addView(brand);
        TextView product=text("SERVICE & KASIR HP",15,DARK,true);product.setGravity(Gravity.CENTER);hero.addView(product);
        TextView slogan=text("Teknologi Mudah, Bisnis Lebih Maju.",12,MUTED,false);slogan.setGravity(Gravity.CENTER);hero.addView(slogan);
        content.addView(hero);
        LinearLayout intro=serviceFormSection(content,"TENTANG PRODUK","Aplikasi operasional untuk usaha jasa perbaikan HP dan penjualan barang pendukung.");
        serviceDetailItem(intro,"Fungsi Utama","Mencatat penerimaan unit, keluhan, pemeriksaan, proses perbaikan, hasil servis, pembayaran, hingga pengambilan perangkat.");
        serviceDetailItem(intro,"Pengguna","Pemilik usaha, admin, dan kasir sesuai akun serta hak akses yang diberikan.");
        serviceDetailItem(intro,"Model Aplikasi","Aplikasi Android dengan penyimpanan database lokal pada perangkat.");
        LinearLayout service=serviceFormSection(content,"MANAJEMEN SERVICE HP","Alur pencatatan pekerjaan dari unit masuk sampai selesai.");
        serviceDetailItem(service,"Tiket Servis","Nomor tiket, identitas pelanggan, nomor WhatsApp, jenis perangkat, merek, model, IMEI/serial, dan foto kondisi unit.");
        serviceDetailItem(service,"Pemeriksaan & Pengerjaan","Keluhan awal, diagnosis, teknisi, status pekerjaan, serta hasil perbaikan.");
        serviceDetailItem(service,"Status Servis","Diterima, diperiksa, menunggu sparepart, dalam pengerjaan, siap diambil, sudah diambil, dan batal.");
        serviceDetailItem(service,"Biaya & Pembayaran","Biaya jasa, pemakaian sparepart, total tagihan, DP, pembayaran terkumpul, dan sisa tagihan.");
        serviceDetailItem(service,"Garansi","Pencatatan masa garansi dan catatan tambahan pada tiket.");
        LinearLayout inventory=serviceFormSection(content,"KASIR & MANAJEMEN BARANG","Pengelolaan penjualan dan persediaan sparepart, aksesoris, serta hardware.");
        serviceDetailItem(inventory,"Produk","Kategori, barcode, foto produk, harga modal, harga jual, dan stok.");
        serviceDetailItem(inventory,"Persediaan","Stok masuk, stok keluar, stock opname, dan pemeriksaan barang tidak layak jual.");
        serviceDetailItem(inventory,"Pemakaian untuk Servis","Barang yang digunakan pada tiket dicatat dan stok berkurang otomatis sesuai jumlah pemakaian.");
        serviceDetailItem(inventory,"Penjualan","Transaksi kasir, pembayaran, riwayat transaksi, dan cetak struk.");
        LinearLayout reports=serviceFormSection(content,"LAPORAN & DOKUMENTASI","Membantu pemilik usaha memantau aktivitas operasional.");
        serviceDetailItem(reports,"Laporan","Ringkasan dan laporan transaksi yang dapat diekspor ke Excel atau PDF.");
        serviceDetailItem(reports,"Backup & Restore","Database teknis dapat dicadangkan dan dipulihkan melalui file backup. Simpan file backup di lokasi aman.");
        serviceDetailItem(reports,"Identitas Toko","Nama, alamat, nomor telepon, dan logo usaha dapat diatur untuk kebutuhan struk.");
        LinearLayout tech=serviceFormSection(content,"TEKNOLOGI & KETENTUAN PENGGUNAAN","Penjelasan teknis penting sebelum aplikasi digunakan.");
        serviceDetailItem(tech,"Penyimpanan Offline","Data operasional disimpan di database lokal perangkat. Penggunaan fitur utama tidak bergantung pada koneksi internet setelah aplikasi dan lisensi siap digunakan.");
        serviceDetailItem(tech,"Keamanan Data","Data lokal berada pada perangkat tempat aplikasi digunakan. Pengguna bertanggung jawab menjaga akses perangkat dan membuat backup berkala.");
        serviceDetailItem(tech,"Lisensi","Fitur aplikasi mengikuti paket dan status aktivasi lisensi yang diberikan.");
        serviceDetailItem(tech,"Printer","Cetak struk Bluetooth ditujukan untuk printer Bluetooth Classic SPP yang kompatibel dengan ESC/POS; kompatibilitas dapat berbeda menurut merek dan model printer.");
        LinearLayout quality=serviceFormSection(content,"AUDIT SISTEM & PENGUJIAN","Tahapan pemeriksaan kualitas sebelum pembaruan aplikasi diberikan.");
        serviceDetailItem(quality,"1. Pemeriksaan Sistem","Pemeriksaan struktur aplikasi, alur navigasi, validasi input, pengelolaan database, hak akses, dan konsistensi proses penyimpanan.");
        serviceDetailItem(quality,"2. Pemeriksaan Build","Setiap perubahan kode dikirim melalui proses build Android. APK dinyatakan siap setelah GitHub Actions berhasil dan artefak build tersedia.");
        serviceDetailItem(quality,"3. Uji Fungsional","Fitur diuji melalui skenario penggunaan: tambah dan kelola produk, transaksi kasir, struk, riwayat, laporan Excel/PDF, stok, backup/restore, login, identitas toko, printer, lisensi, dan pembaruan.");
        serviceDetailItem(quality,"4. Uji oleh Manusia","Pengujian langsung pada perangkat Android dilakukan oleh pengguna untuk memastikan tampilan, tombol, alur kerja, dan hasil fitur sesuai penggunaan nyata. Status lulus mengikuti hasil uji yang benar-benar dikonfirmasi.");
        serviceDetailItem(quality,"Catatan Audit","Pemeriksaan dan pengujian internal bukan sertifikasi keamanan independen atau jaminan kompatibilitas untuk seluruh perangkat. Lakukan backup sebelum pemulihan data atau perubahan perangkat.");
        LinearLayout footer=serviceFormSection(content,"PENGEMBANG","Informasi pengembang aplikasi.");
        serviceDetailItem(footer,"Nama Pengembang","NEXORA DIGITAL");
        serviceDetailItem(footer,"Nama Aplikasi","NEXORA SERVICE & KASIR HP");
        serviceDetailItem(footer,"Slogan","Teknologi Mudah, Bisnis Lebih Maju.");
        serviceDetailItem(footer,"Paket Aktif",LicenseManager.getPackage(this));
        TextView closing=text("Terima kasih telah menggunakan NEXORA DIGITAL.",12,MUTED,true);closing.setGravity(Gravity.CENTER);closing.setPadding(8,18,8,12);content.addView(closing);
    }

    private void backup(){if(!requireAdmin("Backup database"))return;try{migrateImagesToAppStorage();}catch(Exception e){msg("Foto belum dapat diamankan. Buka ulang foto produk/logo yang bermasalah, lalu coba backup lagi. Detail: "+e.getMessage());return;}Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/octet-stream");i.putExtra(Intent.EXTRA_TITLE,"backup-nexora-service-teknis.nxb");startActivityForResult(i,101);}
    private void promptBackupPassword(Uri destination){
        LinearLayout form=col();EditText pass=field("Kata sandi backup (minimal 8 karakter)"),confirm=field("Ulangi kata sandi backup");
        pass.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);confirm.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        form.addView(pass);form.addView(confirm);
        new AlertDialog.Builder(this).setTitle("Lindungi Backup").setMessage("Backup akan dienkripsi AES-256. Simpan kata sandi dengan aman; tanpa kata sandi file tidak dapat dipulihkan.").setView(form).setNegativeButton("Batal",null).setPositiveButton("Enkripsi & Simpan",(d,w)->{
            String a=pass.getText().toString(),b=confirm.getText().toString();
            if(a.length()<8||!a.equals(b)){msg("Kata sandi minimal 8 karakter dan kedua kolom harus sama.");return;}
            try{writeEncryptedBackup(destination,a);msg("Backup terenkripsi berhasil disimpan. Simpan kata sandi untuk proses restore.");}
            catch(Exception e){msg("Backup gagal: "+e.getMessage());}
        }).show();
    }
    private void promptRestorePassword(Uri source){
        EditText pass=field("Kata sandi backup");
        pass.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle("Buka Backup Terenkripsi").setMessage("Masukkan kata sandi yang digunakan saat membuat backup.").setView(pass).setNegativeButton("Batal",null).setPositiveButton("Dekripsi & Pulihkan",(d,w)->{
            File plain=null;
            try{plain=decryptBackupToTemp(source,pass.getText().toString());restoreDatabaseSafely(Uri.fromFile(plain));msg("Backup terenkripsi berhasil dipulihkan dan lolos pemeriksaan integritas.");render();}
            catch(Exception e){msg("Restore gagal. Periksa kata sandi dan pastikan file backup tidak rusak. "+e.getMessage());}
            finally{if(plain!=null)plain.delete();}
        }).show();
    }
    private javax.crypto.SecretKey deriveBackupKey(String password,byte[] salt)throws Exception{
        javax.crypto.SecretKeyFactory factory;
        try{factory=javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");}
        catch(Exception e){factory=javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");}
        javax.crypto.spec.PBEKeySpec spec=new javax.crypto.spec.PBEKeySpec(password.toCharArray(),salt,210000,256);
        try{return new javax.crypto.spec.SecretKeySpec(factory.generateSecret(spec).getEncoded(),"AES");}
        finally{spec.clearPassword();}
    }
    private void writeEncryptedBackup(Uri destination,String password)throws Exception{
        try(android.database.Cursor checkpoint=database.getWritableDatabase().rawQuery("PRAGMA wal_checkpoint(FULL)",null)){while(checkpoint.moveToNext()){} }catch(Exception ignored){}
        File temp=File.createTempFile("nexora-backup-",".zip",getCacheDir());
        try{
            try(OutputStream file=new FileOutputStream(temp);ZipOutputStream zip=new ZipOutputStream(new BufferedOutputStream(file))){
                zipFile(zip,getDatabasePath("kasir_umkm.db"),"database/kasir_umkm.db");
                File[] images=getImagesDirectory().listFiles();
                if(images!=null)for(File image:images)if(image.isFile())zipFile(zip,image,"images/"+image.getName());
                zip.finish();
            }
            byte[] salt=new byte[16],iv=new byte[12];java.security.SecureRandom random=new java.security.SecureRandom();random.nextBytes(salt);random.nextBytes(iv);
            javax.crypto.Cipher cipher=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(javax.crypto.Cipher.ENCRYPT_MODE,deriveBackupKey(password,salt),new javax.crypto.spec.GCMParameterSpec(128,iv));
            try(OutputStream raw=getContentResolver().openOutputStream(destination)){
                if(raw==null)throw new IOException("Lokasi penyimpanan tidak tersedia.");
                raw.write(new byte[]{'N','X','B','1'});raw.write(salt);raw.write(iv);raw.flush();
                try(javax.crypto.CipherOutputStream encrypted=new javax.crypto.CipherOutputStream(raw,cipher);InputStream in=new FileInputStream(temp)){copy(in,encrypted);}
            }
        }finally{temp.delete();}
    }
    private boolean isEncryptedBackup(Uri source)throws IOException{
        try(InputStream in=getContentResolver().openInputStream(source)){if(in==null)return false;byte[] h=new byte[4];int n=in.read(h);return n==4&&h[0]=='N'&&h[1]=='X'&&h[2]=='B'&&h[3]=='1';}
    }
    private File decryptBackupToTemp(Uri source,String password)throws Exception{
        File temp=File.createTempFile("nexora-decrypted-",".zip",getCacheDir());
        try(InputStream raw=getContentResolver().openInputStream(source)){
            if(raw==null)throw new IOException("File backup tidak dapat dibaca.");
            byte[] magic=new byte[4],salt=new byte[16],iv=new byte[12];
            if(raw.read(magic)!=4||magic[0]!='N'||magic[1]!='X'||magic[2]!='B'||magic[3]!='1')throw new IOException("Format backup tidak dikenali.");
            if(raw.read(salt)!=16||raw.read(iv)!=12)throw new IOException("Header backup tidak lengkap.");
            javax.crypto.Cipher cipher=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(javax.crypto.Cipher.DECRYPT_MODE,deriveBackupKey(password,salt),new javax.crypto.spec.GCMParameterSpec(128,iv));
            try(javax.crypto.CipherInputStream decrypted=new javax.crypto.CipherInputStream(raw,cipher);OutputStream out=new FileOutputStream(temp)){copy(decrypted,out);}
            return temp;
        }catch(Exception e){temp.delete();throw e;}
    }

    private void restore(){if(!requireAdmin("Restore database"))return;new AlertDialog.Builder(this).setTitle("Pulihkan Database").setMessage("Restore akan mengganti database lokal saat ini. Buat backup terlebih dahulu. Lanjutkan memilih file cadangan?").setNegativeButton("Batal",null).setPositiveButton("Pilih File",(d,w)->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,102);}).show();}
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==IntentIntegrator.REQUEST_CODE){
            IntentResult scan=IntentIntegrator.parseActivityResult(request,result,data);
            if(scan!=null&&scan.getContents()!=null){
                String code=scan.getContents().trim();
                if(activeBarcodeField!=null){playScanFeedback(true);activeBarcodeField.setText(code);activeBarcodeField.setSelection(activeBarcodeField.getText().length());activeBarcodeField=null;msg("Barcode berhasil dibaca. Lengkapi data produk lalu tekan Simpan.");}
                else addByBarcode(code);
            }else{activeBarcodeField=null;}
            return;
        }
        if(request==109&&result==RESULT_OK&&data!=null&&data.getData()!=null){Uri photo=data.getData();try{selectedServicePhoto=copyImageToAppStorage(photo).toString();msg("Foto HP pelanggan berhasil dipilih.");}catch(Exception e){msg("Gagal menyimpan foto HP: "+e.getMessage());}return;}
        if(request==107&&result==RESULT_OK&&data!=null&&data.getData()!=null){
            Uri logo=data.getData();try{getContentResolver().takePersistableUriPermission(logo,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
            try{selectedStoreLogo=copyImageToAppStorage(logo).toString();if(storeLogoPreview!=null)storeLogoPreview.setImageURI(Uri.parse(selectedStoreLogo));msg("Logo dipilih. Tekan Simpan Identitas Toko untuk menyimpan.");}catch(Exception e){msg("Gagal menyimpan foto logo: "+e.getMessage());}return;
        }
        if(request==106&&result==RESULT_OK&&data!=null&&data.getData()!=null){
            Uri photo=data.getData();
            try{getContentResolver().takePersistableUriPermission(photo,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
            try{selectedProductImage=copyImageToAppStorage(photo).toString();msg("Foto produk dipilih. Tekan Simpan pada formulir produk untuk menyimpan.");}catch(Exception e){msg("Gagal menyimpan foto produk: "+e.getMessage());}
            return;
        }
        if(result!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        if((request==101||request==102||request==103||request==104||request==105||request==108)&&!requireAdmin("Backup, restore, dan ekspor data"))return;
        try{
            if(request==101){
                promptBackupPassword(uri);return;
            }else if(request==102){
                if(isEncryptedBackup(uri))promptRestorePassword(uri);
                else{restoreDatabaseSafely(uri);msg("Backup lama berhasil dipulihkan. File lama tidak terenkripsi.");render();}
                return;
            }else if(request==104){
                try(OutputStream out=getContentResolver().openOutputStream(uri)){
                    if(out==null)throw new IOException("Lokasi penyimpanan tidak tersedia.");
                    writeProductWorkbook(out);
                }
                msg("Excel data produk berhasil dibuat. File berisi daftar produk, kategori, barcode, harga modal, harga jual, keuntungan, stok, dan nilai persediaan.");
            }else if(request==105){
                try(OutputStream out=getContentResolver().openOutputStream(uri)){
                    if(out==null)throw new IOException("Lokasi penyimpanan tidak tersedia.");
                    writeReportWorkbook(out);
                }
                msg("Excel laporan berhasil dibuat. File berisi rincian transaksi per produk, rekap stok produk, dan riwayat pergerakan stok. Silakan bagikan file kepada owner/admin.");
            }else if(request==108){
                try(OutputStream out=getContentResolver().openOutputStream(uri)){
                    if(out==null)throw new IOException("Lokasi penyimpanan tidak tersedia.");
                    writeReportPdf(out);
                }
                msg("PDF laporan berhasil dibuat dan siap dibagikan.");
            }else if(request==103){
                try(OutputStream out=getContentResolver().openOutputStream(uri)){
                    if(out==null)throw new IOException("Lokasi penyimpanan tidak tersedia.");
                    StringBuilder csvText=new StringBuilder("DETAIL PENJUALAN\nInvoice,Tanggal,Kasir,Produk,Barcode,Jumlah,Harga,Subtotal\n");
                    for(String[] t:database.getAllTransactionItemsForExport())csvText.append(csv(t[0])).append(",").append(csv(t[1])).append(",").append(csv(t[2])).append(",").append(csv(t[3])).append(",").append(csv(t[4])).append(",").append(t[5]).append(",").append(t[6]).append(",").append(t[7]).append("\n");
                    csvText.append("\nDATA PRODUK & STOK\nID,Nama,Kategori,Barcode,Harga Modal,Harga Jual,Stok\n");
                    for(String[] p:database.getProducts())csvText.append(p[0]).append(",").append(csv(p[1])).append(",").append(csv(p[2])).append(",").append(csv(p[3])).append(",").append(p[4]).append(",").append(p[5]).append(",").append(p[6]).append("\n");
                    csvText.append("\nRIWAYAT MUTASI STOK\nProduk,Jenis,Jumlah,Keterangan,Tanggal\n");
                    for(String[] m:database.getAllStockMovementsForExport())csvText.append(csv(m[0])).append(",").append(csv(m[1])).append(",").append(m[2]).append(",").append(csv(m[3])).append(",").append(csv(m[4])).append("\n");
                    csvText.append("\nCATATAN SALDO LACI\nJenis,Nominal,Keterangan,Petugas,Tanggal\n");
                    for(String[] e:database.getAllCashDrawerEntriesForExport())csvText.append(csv(e[0])).append(",").append(e[1]).append(",").append(csv(e[2])).append(",").append(csv(e[3])).append(",").append(csv(e[4])).append("\n");
                    csvText.append("\nPEMBAYARAN SERVIS\nNomor Tiket,Pelanggan,Nominal,Keterangan,Petugas,Tanggal\n");
                    for(String[] p:database.getAllServicePaymentsForExport())csvText.append(csv(p[0])).append(",").append(csv(p[1])).append(",").append(p[2]).append(",").append(csv(p[3])).append(",").append(csv(p[4])).append(",").append(csv(p[5])).append("\n");
                    csvText.append("\nBARANG TIDAK LAYAK JUAL\nID,Produk,Jumlah,Jenis,Keterangan,Invoice,Input Oleh,Pemeriksa,Persetujuan,Status,Tanggal\n");
                    for(String[] r:database.getAllUnfitGoodsForExport())csvText.append(r[0]).append(",").append(csv(r[1])).append(",").append(r[2]).append(",").append(csv(r[3])).append(",").append(csv(r[4])).append(",").append(csv(r[5])).append(",").append(csv(r[6])).append(",").append(csv(r[7])).append(",").append(csv(r[8])).append(",").append(csv(r[9])).append(",").append(csv(r[10])).append("\n");
                    csvText.append("\nPENGELUARAN\nID,Nominal,Keterangan,Tanggal\n");
                    for(String[] e:database.getAllExpensesForExport())csvText.append(e[0]).append(",").append(e[1]).append(",").append(csv(e[2])).append(",").append(csv(e[3])).append("\n");
                    out.write(csvText.toString().getBytes("UTF-8"));
                }msg("CSV berhasil dibuat berisi penjualan, produk, stok, saldo laci, pemeriksaan barang, dan pengeluaran.");
            }
        }catch(Exception e){database=new DatabaseHelper(this);msg("Gagal memproses file: "+e.getMessage());}
    }
    private void writeProductWorkbook(OutputStream output)throws IOException{
        String[] store=database.getStore();
        List<String[]> rows=new ArrayList<>();
        rows.add(new String[]{"DATA PRODUK - SERVICE & KASIR HP NEXORA DIGITAL","","","","","","","","","",""});
        rows.add(new String[]{"Nama Toko",store[0],"Alamat",store[1],"Telepon",store[2],"Tanggal Ekspor",new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm",java.util.Locale.getDefault()).format(new java.util.Date()),"","",""});
        rows.add(new String[]{"ID Produk","Nama Produk","Kategori","Barcode","Harga Modal","Harga Jual","Keuntungan / Produk","Stok Saat Ini","Nilai Persediaan (Modal)","Nilai Jual Seluruh Stok","Potensi Keuntungan"});
        for(String[] p:database.getProducts()){
            long cost=toLong(p[4]),selling=toLong(p[5]),stock=toLong(p[6]);
            long profit=selling-cost;
            rows.add(new String[]{p[0],p[1],p[2],p[3],String.valueOf(cost),String.valueOf(selling),String.valueOf(profit),String.valueOf(stock),String.valueOf(stock*cost),String.valueOf(stock*selling),String.valueOf(stock*profit)});
        }
        if(rows.size()==3)rows.add(new String[]{"","","","","","","","","","","Belum ada data produk"});
        rows.add(new String[]{"","","","","","","","","","",""});
        rows.add(new String[]{"CATATAN","Harga dan nilai persediaan ditampilkan dalam Rupiah (angka tanpa pemisah).","","","","","","","","",""});
        writeXlsx(output,new ArrayList<>(java.util.Collections.singletonList("Data Produk")),new ArrayList<>(java.util.Collections.singletonList(rows)));
    }

    private void writeReportWorkbook(OutputStream output)throws IOException{
        List<String> names=new ArrayList<>();
        List<List<String[]>> sheets=new ArrayList<>();
        String[] store=database.getStore();

        List<String[]> summary=new ArrayList<>();
        summary.add(new String[]{"LAPORAN USAHA - SERVICE & KASIR HP NEXORA DIGITAL","","",""});
        summary.add(new String[]{"Nama Toko",store[0],"Alamat",store[1]});
        summary.add(new String[]{"Telepon",store[2],"Dibuat",new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm",java.util.Locale.getDefault()).format(new java.util.Date())});
        summary.add(new String[]{"PERIODE","TOTAL PENJUALAN","JUMLAH TRANSAKSI","RATA-RATA TRANSAKSI"});
        for(String period:new String[]{"Hari","Bulan","Tahun"}){
            long[] v=database.getPeriodSummary(period);
            summary.add(new String[]{period,money(v[0]),String.valueOf(v[1]),money(v[1]==0?0:v[0]/v[1])});
        }
        summary.add(new String[]{"PETUNJUK","Data diambil dari database lokal perangkat saat ekspor.","Pembayaran servis baru tercatat sejak pembaruan sistem ini.",""});
        names.add("Ringkasan");sheets.add(summary);

        List<String[]> transactions=new ArrayList<>();
        transactions.add(new String[]{"No","Nomor Invoice","Tanggal & Waktu","Nama Kasir","Total Belanja","Uang Dibayar","Kembalian"});
        int no=1;
        for(String[] t:database.getAllTransactionsForExport())transactions.add(new String[]{String.valueOf(no++),t[1],t[2],t[6],t[3],t[4],t[5]});
        names.add("Rekap Transaksi");sheets.add(transactions);

        List<String[]> servicePayments=new ArrayList<>();
        servicePayments.add(new String[]{"Nomor Tiket","Pelanggan","Nominal Pembayaran","Keterangan","Petugas","Tanggal & Waktu"});
        for(String[] p:database.getAllServicePaymentsForExport())servicePayments.add(p);
        names.add("Pembayaran Servis");sheets.add(servicePayments);

        List<String[]> sales=new ArrayList<>();
        sales.add(new String[]{"No Invoice","Tanggal & Waktu","Kasir","Nama Produk","Barcode","Jumlah","Harga Satuan","Subtotal"});
        for(String[] x:database.getAllTransactionItemsForExport())sales.add(new String[]{x[0],x[1],x[2],x[3],x[4],x[5],x[6],x[7]});
        names.add("Detail Penjualan");sheets.add(sales);

        List<String[]> stock=new ArrayList<>();
        stock.add(new String[]{"ID Produk","Nama Produk","Kategori","Barcode","Harga Modal / Harga Awal","Harga Jual","Keuntungan per Produk","Stok Awal Tercatat","Total Stok Masuk","Total Stok Keluar","Stok Sistem Saat Ini","Nilai Persediaan (Modal)","Nilai Jual Seluruh Stok","Potensi Keuntungan Seluruh Stok"});
        List<String[]> stockRows=database.getStockSummaryForExport();
        for(String[] p:stockRows){
            long current=toLong(p[6]),cost=toLong(p[4]),selling=toLong(p[5]);
            long profitPerProduct=selling-cost;
            stock.add(new String[]{p[0],p[1],p[2],p[3],p[4],p[5],String.valueOf(profitPerProduct),p[7],p[8],p[9],p[6],String.valueOf(current*cost),String.valueOf(current*selling),String.valueOf(current*profitPerProduct)});
        }
        names.add("Data Produk & Stok");sheets.add(stock);

        List<String[]> movements=new ArrayList<>();
        movements.add(new String[]{"Tanggal & Waktu","Nama Produk","Jenis Mutasi","Jumlah","Keterangan"});
        for(String[] m:database.getAllStockMovementsForExport())movements.add(new String[]{m[4],m[0],m[1],m[2],m[3]});
        names.add("Mutasi Stok");sheets.add(movements);

        List<String[]> opname=new ArrayList<>();
        opname.add(new String[]{"ID Produk","Nama Produk","Kategori","Barcode","Stok Sistem","Stok Fisik (ISI)","Selisih (Fisik-Sistem)","Keterangan"});
        for(String[] p:stockRows){
            String row=String.valueOf(opname.size()+1);
            opname.add(new String[]{p[0],p[1],p[2],p[3],"@N@"+p[6],"","=IF(F"+row+"=\"\",\"\",F"+row+"-E"+row+")","ISI JUMLAH FISIK DI KOLOM F"});
        }
        names.add("Stock Opname");sheets.add(opname);

        List<String[]> drawerRows=new ArrayList<>();drawerRows.add(new String[]{"Jenis","Nominal","Keterangan","Petugas","Tanggal"});
        for(String[] e:database.getAllCashDrawerEntriesForExport())drawerRows.add(e);
        names.add("Saldo Laci");sheets.add(drawerRows);

        List<String[]> unfitRows=new ArrayList<>();unfitRows.add(new String[]{"ID","Produk","Jumlah","Jenis","Keterangan","Kode Invoice","Input Oleh","Pemeriksa","Disetujui Oleh","Status","Tanggal Input"});
        for(String[] r:database.getAllUnfitGoodsForExport())unfitRows.add(r);
        names.add("Barang Tidak Layak");sheets.add(unfitRows);
        writeXlsx(output,names,sheets);
    }
    private long toLong(String value){try{return Long.parseLong(value==null?"0":value);}catch(Exception e){return 0;}}

    private void writeXlsx(OutputStream output,List<String> names,List<List<String[]>> sheets)throws IOException{
        java.util.zip.ZipOutputStream z=new java.util.zip.ZipOutputStream(output);
        StringBuilder types=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>");
        for(int i=0;i<sheets.size();i++)types.append("<Override PartName=\"/xl/worksheets/sheet").append(i+1).append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        types.append("</Types>");
        putZip(z,"[Content_Types].xml",types.toString());
        putZip(z,"_rels/.rels","<?xml version=\"1.0\" encoding=\"UTF-8\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>");
        StringBuilder wb=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?><workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets>");
        StringBuilder rel=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for(int i=0;i<sheets.size();i++){
            wb.append("<sheet name=\"").append(xml(names.get(i))).append("\" sheetId=\"").append(i+1).append("\" r:id=\"rId").append(i+1).append("\"/>");
            rel.append("<Relationship Id=\"rId").append(i+1).append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet").append(i+1).append(".xml\"/>");
        }
        wb.append("</sheets><calcPr calcId=\"191029\" calcMode=\"auto\" fullCalcOnLoad=\"1\" forceFullCalc=\"1\"/></workbook>");rel.append("</Relationships>");
        putZip(z,"xl/workbook.xml",wb.toString());putZip(z,"xl/_rels/workbook.xml.rels",rel.toString());
        for(int i=0;i<sheets.size();i++){
            StringBuilder sheet=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?><worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
            List<String[]> rows=sheets.get(i);
            for(int r=0;r<rows.size();r++){
                sheet.append("<row r=\"").append(r+1).append("\">");
                String[] values=rows.get(r);
                for(int c=0;c<values.length;c++){
                    String val=values[c]==null?"":values[c];
                    if(val.startsWith("="))sheet.append(xlsxFormulaCell(c+1,r+1,val.substring(1)));
                    else if(val.startsWith("@N@"))sheet.append(xlsxNumericCell(c+1,r+1,val.substring(3)));
                    else sheet.append(xlsxCell(c+1,r+1,val));
                }
                sheet.append("</row>");
            }
            sheet.append("</sheetData></worksheet>");
            putZip(z,"xl/worksheets/sheet"+(i+1)+".xml",sheet.toString());
        }
        z.finish();z.flush();
    }
    private String xlsxNumericCell(int col,int row,String value){
        long number=toLong(value);
        return "<c r=\""+columnName(col)+row+"\"><v>"+number+"</v></c>";
    }
    private String xlsxFormulaCell(int col,int row,String formula){
        String ref=columnName(col)+row;
        return "<c r=\""+ref+"\"><f>"+xml(formula)+"</f></c>";
    }
    private String columnName(int col){
        StringBuilder ref=new StringBuilder();
        while(col>0){int rem=(col-1)%26;ref.insert(0,(char)(65+rem));col=(col-1)/26;}
        return ref.toString();
    }
    private void putZip(java.util.zip.ZipOutputStream z,String name,String value)throws IOException{
        z.putNextEntry(new java.util.zip.ZipEntry(name));z.write(value.getBytes("UTF-8"));z.closeEntry();
    }
    private String xlsxCell(int col,int row,String value){
        return "<c r=\""+columnName(col)+row+"\" t=\"inlineStr\"><is><t xml:space=\"preserve\">"+xml(value)+"</t></is></c>";
    }
    private String xml(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&apos;");}
    private void exportExcel(boolean products){if(!requireAdmin("Ekspor Excel"))return;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");i.putExtra(Intent.EXTRA_TITLE,products?"data-produk-kasir.xlsx":"laporan-penjualan.xlsx");startActivityForResult(i,products?104:105);}
    private String csv(String s){return "\"" + (s==null?"":s.replace("\"", "\"\"")) + "\"";}

    private void restoreDatabaseSafely(Uri sourceUri)throws Exception{
        File stage=new File(getCacheDir(),"kasir-restore-stage");
        File incoming=new File(stage,"database/kasir_umkm.db");
        File live=getDatabasePath("kasir_umkm.db");
        File safety=new File(getCacheDir(),"kasir-restore-safety.db");
        File safetyImages=new File(getCacheDir(),"kasir-restore-images-safety");
        File liveImages=getImagesDirectory();
        boolean replaceImages=false,dbReplaced=false,imagesReplaced=false;
        deleteTree(stage);if(!stage.mkdirs())throw new IOException("Folder pemulihan tidak dapat dibuat.");
        try{
            try(InputStream raw=getContentResolver().openInputStream(sourceUri);BufferedInputStream in=new BufferedInputStream(raw)){
                if(in==null)throw new IOException("File cadangan tidak dapat dibaca.");
                in.mark(4);int b1=in.read(),b2=in.read();in.reset();
                if(b1==0x50&&b2==0x4b){
                    try(ZipInputStream zip=new ZipInputStream(in)){
                        ZipEntry entry;
                        while((entry=zip.getNextEntry())!=null){
                            File out=new File(stage,entry.getName());
                            String root=stage.getCanonicalPath()+File.separator;
                            if(!out.getCanonicalPath().startsWith(root))throw new IOException("Isi ZIP tidak aman.");
                            if(entry.isDirectory()){out.mkdirs();}
                            else{File parent=out.getParentFile();if(parent!=null)parent.mkdirs();try(OutputStream os=new FileOutputStream(out)){copy(zip,os);}}
                            zip.closeEntry();
                        }
                    }
                    replaceImages=new File(stage,"images").isDirectory();
                }else{
                    try(OutputStream out=new FileOutputStream(incoming)){copy(in,out);}
                }
            }
            if(!incoming.isFile()||incoming.length()<1024)throw new IOException("File bukan backup NEXORA yang valid.");
            android.database.sqlite.SQLiteDatabase check=android.database.sqlite.SQLiteDatabase.openDatabase(incoming.getAbsolutePath(),null,android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
            try{
                try(android.database.Cursor c=check.rawQuery("PRAGMA integrity_check",null)){if(!c.moveToFirst()||!"ok".equalsIgnoreCase(c.getString(0)))throw new IOException("Pemeriksaan integritas database gagal.");}
                String[] required={"products","store_settings","transactions"};
                for(String table:required)try(android.database.Cursor c=check.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?",new String[]{table})){if(!c.moveToFirst())throw new IOException("File bukan database SERVICE & KASIR HP: tabel "+table+" tidak ditemukan.");}
            }finally{check.close();}
            try{database.getWritableDatabase().execSQL("PRAGMA wal_checkpoint(FULL)");}catch(Exception ignored){}
            database.close();
            if(live.exists())try(InputStream in=new FileInputStream(live);OutputStream out=new FileOutputStream(safety)){copy(in,out);}
            if(replaceImages){deleteTree(safetyImages);if(liveImages.exists())copyDirectory(liveImages,safetyImages);}
            new File(live+"-wal").delete();new File(live+"-shm").delete();
            try(InputStream in=new FileInputStream(incoming);OutputStream out=new FileOutputStream(live)){copy(in,out);dbReplaced=true;}
            if(replaceImages){deleteTree(liveImages);copyDirectory(new File(stage,"images"),liveImages);imagesReplaced=true;}
            database=new DatabaseHelper(this);database.getReadableDatabase();database.getStore();database.countUsers();database.getProductCount();
        }catch(Exception failure){
            try{
                if(database!=null)database.close();
                if(dbReplaced&&safety.exists()){new File(live+"-wal").delete();new File(live+"-shm").delete();try(InputStream in=new FileInputStream(safety);OutputStream out=new FileOutputStream(live)){copy(in,out);}}
                if(imagesReplaced){deleteTree(liveImages);if(safetyImages.exists())copyDirectory(safetyImages,liveImages);}
            }catch(Exception rollbackError){failure.addSuppressed(rollbackError);}
            database=new DatabaseHelper(this);try{database.getReadableDatabase();}catch(Exception reopenError){failure.addSuppressed(reopenError);}
            throw failure;
        }finally{deleteTree(stage);safety.delete();deleteTree(safetyImages);}
    }
    private void copyDirectory(File source,File target)throws IOException{
        if(!source.exists())return;if(!target.exists()&&!target.mkdirs())throw new IOException("Folder foto gagal dibuat.");
        File[] children=source.listFiles();if(children==null)return;
        for(File child:children){File dest=new File(target,child.getName());if(child.isDirectory())copyDirectory(child,dest);else try(InputStream in=new FileInputStream(child);OutputStream out=new FileOutputStream(dest)){copy(in,out);}}
    }
    private void deleteTree(File file){if(file==null||!file.exists())return;if(file.isDirectory()){File[] children=file.listFiles();if(children!=null)for(File child:children)deleteTree(child);}file.delete();}
    private File getImagesDirectory(){File dir=new File(getFilesDir(),"images");if(!dir.exists()&&!dir.mkdirs())throw new IllegalStateException("Folder foto tidak dapat dibuat.");return dir;}
    private Uri copyImageToAppStorage(Uri source)throws IOException{
        File target=new File(getImagesDirectory(),"img_"+UUID.randomUUID().toString()+".jpg");
        try(InputStream in=getContentResolver().openInputStream(source);OutputStream out=new FileOutputStream(target)){
            if(in==null)throw new IOException("Foto tidak dapat dibaca.");copy(in,out);out.flush();
        }catch(Exception e){target.delete();if(e instanceof IOException)throw (IOException)e;throw new IOException(e);}
        return Uri.fromFile(target);
    }
    private void migrateImagesToAppStorage()throws Exception{
        for(String[] p:database.getProducts()){
            String old=p[7];if(old!=null&&!old.trim().isEmpty()&&!old.startsWith("file:")){
                Uri saved=copyImageToAppStorage(Uri.parse(old));database.setProductImage(Long.parseLong(p[0]),saved.toString());
            }
        }
        String[] st=database.getStore();if(st!=null&&st.length>3&&st[3]!=null&&!st[3].trim().isEmpty()&&!st[3].startsWith("file:")){
            Uri saved=copyImageToAppStorage(Uri.parse(st[3]));database.saveStore(st[0],st[1],st[2],saved.toString());
            selectedStoreLogo=saved.toString();
        }
    }
    private void zipFile(ZipOutputStream zip,File file,String entry)throws IOException{
        zip.putNextEntry(new ZipEntry(entry));try(InputStream in=new FileInputStream(file)){copy(in,zip);}zip.closeEntry();
    }

    private void copy(InputStream in,OutputStream out)throws IOException{byte[] b=new byte[8192];int n;while((n=in.read(b))>0)out.write(b,0,n);}

    private void exportPdfReport(){if(!requireAdmin("Ekspor PDF"))return;
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/pdf");i.putExtra(Intent.EXTRA_TITLE,"laporan-kasir-umkm.pdf");startActivityForResult(i,108);
    }
    private void writeReportPdf(OutputStream output)throws IOException{
        ArrayList<String> lines=new ArrayList<>();
        String[] store=database.getStore();
        List<String[]> transactions=database.getAllTransactionsForExport();
        List<String[]> items=database.getAllTransactionItemsForExport();
        List<String[]> products=database.getStockSummaryForExport();
        List<String[]> expenses=database.getAllExpensesForExport();
        List<String[]> movements=database.getAllStockMovementsForExport();
        long totalSales=0;for(String[] t:transactions)totalSales+=Long.parseLong(t[3]);
        long totalExpenses=0;for(String[] e:expenses)totalExpenses+=Long.parseLong(e[1]);
        lines.add("LAPORAN PENJUALAN");lines.add("NEXORA DIGITAL - SERVICE & KASIR HP");
        lines.add("Toko: "+store[0]);if(store[1]!=null&&!store[1].isEmpty())lines.add("Alamat: "+store[1]);
        if(store[2]!=null&&!store[2].isEmpty())lines.add("Telepon: "+store[2]);
        lines.add("Dicetak: "+new SimpleDateFormat("dd-MM-yyyy HH:mm",Locale.getDefault()).format(new Date()));
        lines.add("");lines.add("RINGKASAN");lines.add("Total transaksi: "+transactions.size());
        lines.add("Total penjualan: "+money(totalSales));
        lines.add("Total pengeluaran: "+money(totalExpenses));
        lines.add("Selisih penjualan - pengeluaran: "+money(totalSales-totalExpenses));
        lines.add("Jumlah produk terdaftar: "+products.size());
        lines.add("");lines.add("PEMBAYARAN SERVIS");
        List<String[]> servicePayments=database.getAllServicePaymentsForExport();
        if(servicePayments.isEmpty())lines.add("Belum ada pembayaran servis tercatat pada buku pembayaran baru.");
        for(String[] p:servicePayments)lines.add(p[5]+" | "+p[0]+" | "+p[1]+" | "+money(Long.parseLong(p[2]))+" | Petugas: "+p[4]);
        lines.add("");lines.add("REKAP TRANSAKSI");
        if(transactions.isEmpty())lines.add("Belum ada transaksi.");
        for(String[] t:transactions)lines.add(t[1]+" | "+t[2]+" | Kasir: "+(t[6]==null?"-":t[6])+" | "+money(Long.parseLong(t[3])));
        lines.add("");lines.add("DETAIL PENJUALAN");
        if(items.isEmpty())lines.add("Belum ada detail penjualan.");
        for(String[] item:items)lines.add(item[0]+" | "+item[3]+" | Qty "+item[5]+" x "+money(Long.parseLong(item[6]))+" = "+money(Long.parseLong(item[7])));
        lines.add("");lines.add("REKAP PENGELUARAN");
        if(expenses.isEmpty())lines.add("Belum ada pengeluaran.");
        for(String[] e:expenses)lines.add(e[3]+" | "+e[2]+" | "+money(Long.parseLong(e[1])));
        lines.add("");lines.add("RIWAYAT PERGERAKAN STOK");
        if(movements.isEmpty())lines.add("Belum ada pergerakan stok.");
        for(String[] m:movements)lines.add(m[4]+" | "+m[0]+" | "+m[1]+" "+m[2]+" | "+(m[3]==null?"":m[3]));
        lines.add("");lines.add("DATA PRODUK & STOK");
        if(products.isEmpty())lines.add("Belum ada produk.");
        for(String[] p:products)lines.add(p[1]+" | "+p[2]+" | Stok "+p[6]+" | Harga jual "+money(Long.parseLong(p[5])));
        lines.add("");lines.add("CATATAN SALDO LACI");
        List<String[]> drawerRows=database.getAllCashDrawerEntriesForExport();
        if(drawerRows.isEmpty())lines.add("Belum ada catatan saldo laci.");
        for(String[] e:drawerRows)lines.add(e[4]+" | "+e[0]+" | "+money(Long.parseLong(e[1]))+" | "+e[2]+" | Petugas: "+e[3]);
        lines.add("");lines.add("PEMERIKSAAN BARANG TIDAK LAYAK JUAL");
        List<String[]> unfitRows=database.getAllUnfitGoodsForExport();
        if(unfitRows.isEmpty())lines.add("Belum ada pemeriksaan barang.");
        for(String[] r:unfitRows)lines.add(r[10]+" | "+r[1]+" | Qty "+r[2]+" | "+r[3]+" | Status: "+r[9]+" | Input: "+r[6]+" | Pemeriksa: "+r[7]+" | Disetujui: "+r[8]+" | "+r[4]);
        android.graphics.pdf.PdfDocument pdf=new android.graphics.pdf.PdfDocument();
        android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.rgb(35,55,52));paint.setTextSize(9f);
        int pageNumber=1,y=48;android.graphics.pdf.PdfDocument.Page page=null;Canvas canvas=null;
        try{
            for(String raw:lines){
                ArrayList<String> wrapped=new ArrayList<>();
                String remaining=raw;
                if(remaining.isEmpty())wrapped.add("");
                while(!remaining.isEmpty()){
                    int cut=Math.min(92,remaining.length());
                    if(cut<remaining.length()){int space=remaining.lastIndexOf(' ',cut);if(space>35)cut=space;}
                    wrapped.add(remaining.substring(0,cut));remaining=remaining.substring(cut).trim();
                }
                for(String line:wrapped){
                    if(page==null||y>800){
                        if(page!=null)pdf.finishPage(page);
                        android.graphics.pdf.PdfDocument.PageInfo info=new android.graphics.pdf.PdfDocument.PageInfo.Builder(595,842,pageNumber++).create();
                        page=pdf.startPage(info);canvas=page.getCanvas();y=42;
                        paint.setTextSize(8f);paint.setFakeBoldText(true);canvas.drawText("SERVICE & KASIR HP  •  NEXORA DIGITAL",40,25,paint);
                        paint.setFakeBoldText(false);paint.setTextSize(9f);
                    }
                    if(line.startsWith("LAPORAN")||line.startsWith("RINGKASAN")||line.startsWith("REKAP")||line.startsWith("DETAIL")||line.startsWith("DATA PRODUK")||line.startsWith("CATATAN SALDO")||line.startsWith("PEMERIKSAAN")){
                        paint.setFakeBoldText(true);paint.setTextSize(10f);
                    }else{paint.setFakeBoldText(false);paint.setTextSize(9f);}
                    canvas.drawText(line,40,y,paint);y+=14;
                }
            }
            if(page!=null)pdf.finishPage(page);
            pdf.writeTo(output);
        }finally{pdf.close();}
    }

    private void exportCsv(){if(!requireAdmin("Ekspor CSV"))return;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/csv");i.putExtra(Intent.EXTRA_TITLE,"laporan-penjualan.csv");startActivityForResult(i,103);}
    @Override protected void onDestroy(){if(database!=null)database.close();super.onDestroy();}
}
