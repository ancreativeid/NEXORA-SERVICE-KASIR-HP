package id.nexoradigital.kasirumkm;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "kasir_umkm.db";
    private static final int DB_VERSION = 10;

    public DatabaseHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,category TEXT NOT NULL DEFAULT 'Umum',barcode TEXT UNIQUE,cost_price INTEGER NOT NULL DEFAULT 0,sell_price INTEGER NOT NULL DEFAULT 0,stock INTEGER NOT NULL DEFAULT 0,created_at TEXT DEFAULT CURRENT_TIMESTAMP,image_uri TEXT DEFAULT '')");
        db.execSQL("CREATE TABLE store_settings (id INTEGER PRIMARY KEY CHECK(id=1),store_name TEXT,address TEXT,phone TEXT,logo_uri TEXT)");
        db.execSQL("INSERT INTO store_settings(id,store_name,address,phone,logo_uri) VALUES(1,'Toko Saya','','','')");
        db.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL UNIQUE)");
        db.execSQL("INSERT INTO categories(name) VALUES('Umum'),('Makanan'),('Minuman'),('Sparepart'),('Aksesoris'),('Hardware')");
        db.execSQL("CREATE TABLE transactions (id INTEGER PRIMARY KEY AUTOINCREMENT,invoice TEXT UNIQUE,created_at TEXT DEFAULT CURRENT_TIMESTAMP,total INTEGER NOT NULL,paid INTEGER NOT NULL,change_amount INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE transaction_items (id INTEGER PRIMARY KEY AUTOINCREMENT,transaction_id INTEGER NOT NULL,product_id INTEGER,product_name TEXT NOT NULL,qty INTEGER NOT NULL,price INTEGER NOT NULL,subtotal INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE expenses (id INTEGER PRIMARY KEY AUTOINCREMENT,amount INTEGER NOT NULL,note TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        db.execSQL("CREATE TABLE stock_movements (id INTEGER PRIMARY KEY AUTOINCREMENT,product_id INTEGER NOT NULL,product_name TEXT NOT NULL,kind TEXT NOT NULL,qty INTEGER NOT NULL,note TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP,invoice_code TEXT DEFAULT '',unit TEXT DEFAULT 'pcs',before_stock INTEGER DEFAULT 0,after_stock INTEGER DEFAULT 0,movement_date TEXT DEFAULT '',created_by TEXT DEFAULT '')");
        db.execSQL("CREATE TABLE cash_drawer_entries (id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT NOT NULL,amount INTEGER NOT NULL,note TEXT NOT NULL,created_by TEXT DEFAULT '',created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        db.execSQL("CREATE TABLE unfit_goods (id INTEGER PRIMARY KEY AUTOINCREMENT,product_id INTEGER,product_name TEXT NOT NULL,qty INTEGER NOT NULL,reason TEXT NOT NULL,notes TEXT,invoice_code TEXT DEFAULT '',entered_by TEXT,examiner_name TEXT,approver_name TEXT,status TEXT NOT NULL DEFAULT 'MENUNGGU',created_at TEXT DEFAULT CURRENT_TIMESTAMP,reviewed_at TEXT)");
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT,username TEXT NOT NULL UNIQUE,display_name TEXT NOT NULL,password_hash TEXT NOT NULL,password_salt TEXT NOT NULL,role TEXT NOT NULL DEFAULT 'cashier',active INTEGER NOT NULL DEFAULT 1,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        db.execSQL("ALTER TABLE transactions ADD COLUMN cashier_name TEXT NOT NULL DEFAULT ''");
        db.execSQL("CREATE TABLE service_orders (id INTEGER PRIMARY KEY AUTOINCREMENT,ticket_no TEXT NOT NULL UNIQUE,customer_name TEXT NOT NULL,phone TEXT NOT NULL,device_type TEXT NOT NULL,brand TEXT NOT NULL,model TEXT NOT NULL,imei TEXT DEFAULT '',complaint TEXT NOT NULL,diagnosis TEXT DEFAULT '',technician TEXT DEFAULT '',status TEXT NOT NULL DEFAULT 'DITERIMA',service_fee INTEGER NOT NULL DEFAULT 0,parts_cost INTEGER NOT NULL DEFAULT 0,total INTEGER NOT NULL DEFAULT 0,deposit INTEGER NOT NULL DEFAULT 0,paid INTEGER NOT NULL DEFAULT 0,warranty_days INTEGER NOT NULL DEFAULT 0,notes TEXT DEFAULT '',created_at TEXT DEFAULT CURRENT_TIMESTAMP,updated_at TEXT DEFAULT CURRENT_TIMESTAMP,photo_uri TEXT DEFAULT '')");
        db.execSQL("CREATE TABLE service_parts (id INTEGER PRIMARY KEY AUTOINCREMENT,service_order_id INTEGER NOT NULL,product_id INTEGER NOT NULL,product_name TEXT NOT NULL,qty INTEGER NOT NULL,unit_price INTEGER NOT NULL,cost_price INTEGER NOT NULL,created_by TEXT DEFAULT '',created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        db.execSQL("CREATE TABLE service_payments (id INTEGER PRIMARY KEY AUTOINCREMENT,service_order_id INTEGER NOT NULL,amount INTEGER NOT NULL,note TEXT DEFAULT '',created_by TEXT DEFAULT '',created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        db.execSQL("ALTER TABLE service_orders ADD COLUMN manual_parts_cost INTEGER NOT NULL DEFAULT 0");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL UNIQUE)");
            db.execSQL("INSERT OR IGNORE INTO categories(name) SELECT DISTINCT category FROM products WHERE category IS NOT NULL AND category<>''");
            db.execSQL("INSERT OR IGNORE INTO categories(name) VALUES('Umum'),('Makanan'),('Minuman')");
            db.execSQL("ALTER TABLE store_settings ADD COLUMN phone TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE store_settings ADD COLUMN logo_uri TEXT DEFAULT ''");
            db.execSQL("CREATE TABLE transactions (id INTEGER PRIMARY KEY AUTOINCREMENT,invoice TEXT UNIQUE,created_at TEXT DEFAULT CURRENT_TIMESTAMP,total INTEGER NOT NULL,paid INTEGER NOT NULL,change_amount INTEGER NOT NULL)");
            db.execSQL("CREATE TABLE transaction_items (id INTEGER PRIMARY KEY AUTOINCREMENT,transaction_id INTEGER NOT NULL,product_id INTEGER,product_name TEXT NOT NULL,qty INTEGER NOT NULL,price INTEGER NOT NULL,subtotal INTEGER NOT NULL)");
            db.execSQL("CREATE TABLE stock_movements (id INTEGER PRIMARY KEY AUTOINCREMENT,product_id INTEGER NOT NULL,product_name TEXT NOT NULL,kind TEXT NOT NULL,qty INTEGER NOT NULL,note TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        }
        if (oldVersion < 3) db.execSQL("ALTER TABLE products ADD COLUMN image_uri TEXT DEFAULT ''");
        if (oldVersion < 4) {
            db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT,username TEXT NOT NULL UNIQUE,display_name TEXT NOT NULL,password_hash TEXT NOT NULL,password_salt TEXT NOT NULL,role TEXT NOT NULL DEFAULT 'cashier',active INTEGER NOT NULL DEFAULT 1,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            db.execSQL("ALTER TABLE transactions ADD COLUMN cashier_name TEXT NOT NULL DEFAULT ''");
        }
        if (oldVersion < 5) db.execSQL("CREATE TABLE expenses (id INTEGER PRIMARY KEY AUTOINCREMENT,amount INTEGER NOT NULL,note TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE stock_movements ADD COLUMN invoice_code TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE stock_movements ADD COLUMN unit TEXT DEFAULT 'pcs'");
            db.execSQL("ALTER TABLE stock_movements ADD COLUMN before_stock INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE stock_movements ADD COLUMN after_stock INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE stock_movements ADD COLUMN movement_date TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE stock_movements ADD COLUMN created_by TEXT DEFAULT ''");
            db.execSQL("CREATE TABLE cash_drawer_entries (id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT NOT NULL,amount INTEGER NOT NULL,note TEXT NOT NULL,created_by TEXT DEFAULT '',created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            db.execSQL("CREATE TABLE unfit_goods (id INTEGER PRIMARY KEY AUTOINCREMENT,product_id INTEGER,product_name TEXT NOT NULL,qty INTEGER NOT NULL,reason TEXT NOT NULL,notes TEXT,invoice_code TEXT DEFAULT '',entered_by TEXT,examiner_name TEXT,approver_name TEXT,status TEXT NOT NULL DEFAULT 'MENUNGGU',created_at TEXT DEFAULT CURRENT_TIMESTAMP,reviewed_at TEXT)");
        }
        if (oldVersion < 7) db.execSQL("CREATE TABLE service_orders (id INTEGER PRIMARY KEY AUTOINCREMENT,ticket_no TEXT NOT NULL UNIQUE,customer_name TEXT NOT NULL,phone TEXT NOT NULL,device_type TEXT NOT NULL,brand TEXT NOT NULL,model TEXT NOT NULL,imei TEXT DEFAULT '',complaint TEXT NOT NULL,diagnosis TEXT DEFAULT '',technician TEXT DEFAULT '',status TEXT NOT NULL DEFAULT 'DITERIMA',service_fee INTEGER NOT NULL DEFAULT 0,parts_cost INTEGER NOT NULL DEFAULT 0,total INTEGER NOT NULL DEFAULT 0,deposit INTEGER NOT NULL DEFAULT 0,paid INTEGER NOT NULL DEFAULT 0,warranty_days INTEGER NOT NULL DEFAULT 0,notes TEXT DEFAULT '',created_at TEXT DEFAULT CURRENT_TIMESTAMP,updated_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        if (oldVersion < 8) db.execSQL("ALTER TABLE service_orders ADD COLUMN photo_uri TEXT DEFAULT ''");
        if (oldVersion < 9) db.execSQL("CREATE TABLE service_parts (id INTEGER PRIMARY KEY AUTOINCREMENT,service_order_id INTEGER NOT NULL,product_id INTEGER NOT NULL,product_name TEXT NOT NULL,qty INTEGER NOT NULL,unit_price INTEGER NOT NULL,cost_price INTEGER NOT NULL,created_by TEXT DEFAULT '',created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        if (oldVersion < 9) db.execSQL("INSERT OR IGNORE INTO categories(name) VALUES('Sparepart'),('Aksesoris'),('Hardware')");
        if (oldVersion < 10) {
            db.execSQL("ALTER TABLE service_orders ADD COLUMN manual_parts_cost INTEGER NOT NULL DEFAULT 0");
            db.execSQL("UPDATE service_orders SET manual_parts_cost=MAX(0,parts_cost-COALESCE((SELECT SUM(qty*unit_price) FROM service_parts WHERE service_order_id=service_orders.id),0)), parts_cost=COALESCE((SELECT SUM(qty*unit_price) FROM service_parts WHERE service_order_id=service_orders.id),0)");
            db.execSQL("UPDATE service_orders SET total=service_fee+manual_parts_cost+parts_cost");
            db.execSQL("CREATE TABLE service_payments (id INTEGER PRIMARY KEY AUTOINCREMENT,service_order_id INTEGER NOT NULL,amount INTEGER NOT NULL,note TEXT DEFAULT '',created_by TEXT DEFAULT '',created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
        }
    }


    public long createServiceOrder(String ticket,String customer,String phone,String deviceType,String brand,String model,String imei,String complaint,String diagnosis,String technician,long serviceFee,long partsCost,long deposit,int warranty,String notes,String photoUri,String createdBy) {
        if(customer==null||customer.trim().isEmpty()||phone==null||phone.trim().isEmpty()||complaint==null||complaint.trim().isEmpty()||serviceFee<0||partsCost<0||deposit<0||warranty<0||deposit>serviceFee+partsCost)return -1;
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            ContentValues v=new ContentValues();v.put("ticket_no",ticket);v.put("customer_name",customer.trim());v.put("phone",phone.trim());v.put("device_type",deviceType);v.put("brand",brand.trim());v.put("model",model.trim());v.put("imei",imei.trim());v.put("complaint",complaint.trim());v.put("diagnosis",diagnosis.trim());v.put("technician",technician.trim());v.put("status","DITERIMA");v.put("service_fee",serviceFee);v.put("parts_cost",0);v.put("manual_parts_cost",partsCost);v.put("total",serviceFee+partsCost);v.put("deposit",deposit);v.put("paid",deposit);v.put("warranty_days",warranty);v.put("notes",notes);v.put("photo_uri",photoUri==null?"":photoUri);
            long id=db.insert("service_orders",null,v);if(id<0)return -1;
            if(deposit>0){ContentValues payment=new ContentValues();payment.put("service_order_id",id);payment.put("amount",deposit);payment.put("note","Uang muka saat penerimaan unit");payment.put("created_by",createdBy==null?"":createdBy);db.insert("service_payments",null,payment);}
            db.setTransactionSuccessful();return id;
        }finally{db.endTransaction();}
    }
    public List<String[]> getServiceOrders() {
        List<String[]> rows=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id,ticket_no,customer_name,phone,device_type,brand,model,complaint,diagnosis,technician,status,service_fee,parts_cost,total,deposit,paid,warranty_days,notes,created_at,photo_uri FROM service_orders ORDER BY id DESC",null)){while(c.moveToNext()){String[] r=new String[c.getColumnCount()];for(int i=0;i<r.length;i++)r[i]=c.getString(i);rows.add(r);}}return rows;
    }
    public String[] getServiceOrder(long id) {
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,ticket_no,customer_name,phone,device_type,brand,model,imei,complaint,diagnosis,technician,status,service_fee,parts_cost,total,deposit,paid,warranty_days,notes,created_at,photo_uri,manual_parts_cost FROM service_orders WHERE id=?",new String[]{String.valueOf(id)})){if(c.moveToFirst()){String[] r=new String[c.getColumnCount()];for(int i=0;i<r.length;i++)r[i]=c.getString(i);return r;}}return null;
    }
    public boolean updateServiceOrderStatus(long id,String status,String diagnosis,String technician) {
        if(!java.util.Arrays.asList("DITERIMA","DIPERIKSA","MENUNGGU SPAREPART","DALAM PENGERJAAN","SIAP DIAMBIL","SUDAH DIAMBIL","BATAL").contains(status))return false;
        if("SIAP DIAMBIL".equals(status)&&(diagnosis==null||diagnosis.trim().isEmpty()))return false;
        ContentValues v=new ContentValues();v.put("status",status);v.put("diagnosis",diagnosis==null?"":diagnosis.trim());v.put("technician",technician==null?"":technician.trim());v.put("updated_at",new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss",java.util.Locale.getDefault()).format(new java.util.Date()));
        return getWritableDatabase().update("service_orders",v,"id=?",new String[]{String.valueOf(id)})>0;
    }
    public List<String[]> getReadyServiceOrders(){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,ticket_no,customer_name,phone,device_type,brand,model,complaint,diagnosis,technician,status,photo_uri,updated_at FROM service_orders WHERE status='SIAP DIAMBIL' ORDER BY updated_at DESC",null)){
            while(c.moveToNext()){String[] r=new String[c.getColumnCount()];for(int i=0;i<r.length;i++)r[i]=c.getString(i);rows.add(r);}
        }return rows;
    }
    public int getTodayCompletedServiceCount(){try(Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM service_orders WHERE status IN ('SIAP DIAMBIL','SUDAH DIAMBIL') AND date(updated_at,'localtime')=date('now','localtime')",null)){return c.moveToFirst()?c.getInt(0):0;}}
    public int getReadyServiceCount(){try(Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM service_orders WHERE status='SIAP DIAMBIL'",null)){return c.moveToFirst()?c.getInt(0):0;}}
    public boolean updateServiceOrderPayment(long id,long paid,String createdBy) {
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            long total,current;
            try(Cursor c=db.rawQuery("SELECT total,paid FROM service_orders WHERE id=?",new String[]{String.valueOf(id)})){if(!c.moveToFirst())return false;total=c.getLong(0);current=c.getLong(1);}
            if(paid<current||paid>total)return false;
            long delta=paid-current;
            if(delta>0){ContentValues payment=new ContentValues();payment.put("service_order_id",id);payment.put("amount",delta);payment.put("note","Pembayaran tiket servis");payment.put("created_by",createdBy==null?"":createdBy);if(db.insert("service_payments",null,payment)<0)return false;}
            ContentValues v=new ContentValues();v.put("paid",paid);v.put("updated_at",new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss",java.util.Locale.getDefault()).format(new java.util.Date()));
            if(db.update("service_orders",v,"id=?",new String[]{String.valueOf(id)})<=0)return false;
            db.setTransactionSuccessful();return true;
        }finally{db.endTransaction();}
    }
    public List<String[]> getAllServicePaymentsForExport(){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT o.ticket_no,o.customer_name,p.amount,p.note,p.created_by,p.created_at FROM service_payments p INNER JOIN service_orders o ON o.id=p.service_order_id ORDER BY p.id",null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5)});
        }return rows;
    }

    @Override public void onOpen(SQLiteDatabase db) { super.onOpen(db); }

    public void setProductImage(long id,String uri){ContentValues v=new ContentValues();v.put("image_uri",uri);getWritableDatabase().update("products",v,"id=?",new String[]{String.valueOf(id)});}

    public long addProduct(String name,String category,String barcode,long cost,long sell,int stock) {
        if(name==null||name.trim().isEmpty()||cost<0||sell<0||stock<0)return -1;
        ContentValues v=new ContentValues();v.put("name",name.trim());v.put("category",category.trim().isEmpty()?"Umum":category.trim());
        v.put("barcode",barcode.trim().isEmpty()?null:barcode.trim());v.put("cost_price",cost);v.put("sell_price",sell);v.put("stock",stock);
        long id=getWritableDatabase().insert("products",null,v);
        if(id>0 && stock>0) addStockMovement(id,name,"MASUK",stock,"Stok awal");
        return id;
    }
    public int updateProduct(long id,String name,String category,String barcode,long cost,long sell,int stock) {
        if(name==null||name.trim().isEmpty()||cost<0||sell<0||stock<0)return -1;
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try {
            int oldStock;
            try(Cursor c=db.rawQuery("SELECT stock FROM products WHERE id=?",new String[]{String.valueOf(id)})){
                if(!c.moveToFirst())return 0;
                oldStock=c.getInt(0);
            }
            ContentValues v=new ContentValues();v.put("name",name.trim());v.put("category",category.trim().isEmpty()?"Umum":category.trim());
            v.put("barcode",barcode.trim().isEmpty()?null:barcode.trim());v.put("cost_price",cost);v.put("sell_price",sell);v.put("stock",stock);
            int updated=db.update("products",v,"id=?",new String[]{String.valueOf(id)});
            if(updated<=0)return updated;
            int difference=stock-oldStock;
            if(difference!=0){
                ContentValues movement=new ContentValues();
                movement.put("product_id",id);movement.put("product_name",name.trim());
                movement.put("kind",difference>0?"MASUK":"KELUAR");movement.put("qty",Math.abs(difference));
                movement.put("note","Penyesuaian stok melalui edit produk");
                movement.put("unit","pcs");movement.put("before_stock",oldStock);movement.put("after_stock",stock);
                movement.put("movement_date",new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.getDefault()).format(new java.util.Date()));
                db.insert("stock_movements",null,movement);
            }
            db.setTransactionSuccessful();
            return updated;
        } finally { db.endTransaction(); }
    }

    public boolean consumeServicePart(long serviceOrderId,long productId,int qty,String createdBy){
        if(qty<=0)return false;
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            String name;long sell,cost;int stock;
            try(Cursor p=db.rawQuery("SELECT name,sell_price,cost_price,stock FROM products WHERE id=?",new String[]{String.valueOf(productId)})){
                if(!p.moveToFirst()||p.getInt(3)<qty)return false;
                name=p.getString(0);sell=p.getLong(1);cost=p.getLong(2);stock=p.getInt(3);
            }
            try(Cursor order=db.rawQuery("SELECT id FROM service_orders WHERE id=?",new String[]{String.valueOf(serviceOrderId)})){if(!order.moveToFirst())return false;}
            ContentValues used=new ContentValues();
            used.put("service_order_id",serviceOrderId);used.put("product_id",productId);used.put("product_name",name);
            used.put("qty",qty);used.put("unit_price",sell);used.put("cost_price",cost);used.put("created_by",createdBy==null?"":createdBy);
            if(db.insert("service_parts",null,used)<0)return false;
            db.execSQL("UPDATE products SET stock=stock-? WHERE id=? AND stock>=?",new Object[]{qty,productId,qty});
            try(Cursor changed=db.rawQuery("SELECT changes()",null)){if(!changed.moveToFirst()||changed.getInt(0)!=1)return false;}
            long amount=sell*qty;
            db.execSQL("UPDATE service_orders SET parts_cost=parts_cost+?,total=total+?,updated_at=CURRENT_TIMESTAMP WHERE id=?",new Object[]{amount,amount,serviceOrderId});
            ContentValues movement=new ContentValues();
            movement.put("product_id",productId);movement.put("product_name",name);movement.put("kind","PEMAKAIAN_SERVIS");
            movement.put("qty",qty);movement.put("note","Pemakaian untuk tiket servis ID "+serviceOrderId);
            movement.put("unit","pcs");movement.put("before_stock",stock);movement.put("after_stock",stock-qty);
            movement.put("movement_date",new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.getDefault()).format(new java.util.Date()));
            movement.put("created_by",createdBy==null?"":createdBy);db.insert("stock_movements",null,movement);
            db.setTransactionSuccessful();return true;
        }catch(Exception e){return false;}finally{db.endTransaction();}
    }
    public List<String[]> getServiceParts(long serviceOrderId){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT product_name,qty,unit_price,cost_price,created_at FROM service_parts WHERE service_order_id=? ORDER BY id",new String[]{String.valueOf(serviceOrderId)})){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),String.valueOf(c.getLong(2)*c.getLong(1)),c.getString(3),c.getString(4)});
        }return rows;
    }
    public List<String[]> getProducts() {
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,name,category,barcode,cost_price,sell_price,stock,image_uri FROM products ORDER BY name",null)){
            while(c.moveToNext()) rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6),c.getString(7)});
        } return rows;
    }
    public String[] getProductByBarcode(String barcode) {
        if(barcode==null||barcode.trim().isEmpty())return null;
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,name,category,barcode,cost_price,sell_price,stock,image_uri FROM products WHERE barcode=? LIMIT 1",new String[]{barcode.trim()})){
            if(c.moveToFirst())return new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6),c.getString(7)};
        }
        return null;
    }
    public List<String[]> getCategories() {
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,name FROM categories ORDER BY name",null)){while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1)});}
        return rows;
    }
    public long addCategory(String name){
        if(name==null||name.trim().isEmpty())return -1;
        ContentValues v=new ContentValues();v.put("name",name.trim());
        return getWritableDatabase().insert("categories",null,v);
    }
    public int updateCategory(long id,String name){
        if(name==null||name.trim().isEmpty())return -1;
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            String oldName=null;
            try(Cursor c=db.rawQuery("SELECT name FROM categories WHERE id=?",new String[]{String.valueOf(id)})){if(c.moveToFirst())oldName=c.getString(0);}
            if(oldName==null)return 0;
            ContentValues v=new ContentValues();v.put("name",name.trim());
            int changed=db.update("categories",v,"id=?",new String[]{String.valueOf(id)});
            if(changed>0){ContentValues products=new ContentValues();products.put("category",name.trim());db.update("products",products,"category=?",new String[]{oldName});}
            db.setTransactionSuccessful();return changed;
        }catch(Exception e){return -1;}finally{db.endTransaction();}
    }
    public int deleteCategory(long id){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            String name=null;
            try(Cursor c=db.rawQuery("SELECT name FROM categories WHERE id=?",new String[]{String.valueOf(id)})){if(c.moveToFirst())name=c.getString(0);}
            if(name==null||"Umum".equalsIgnoreCase(name))return 0;
            ContentValues fallback=new ContentValues();fallback.put("category","Umum");
            db.update("products",fallback,"category=?",new String[]{name});
            int deleted=db.delete("categories","id=?",new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();return deleted;
        }catch(Exception e){return -1;}finally{db.endTransaction();}
    }
    public int deleteProduct(long id){return getWritableDatabase().delete("products","id=?",new String[]{String.valueOf(id)});}
    private void addStockMovement(long id,String name,String kind,int qty,String note){
        ContentValues v=new ContentValues();v.put("product_id",id);v.put("product_name",name);v.put("kind",kind);v.put("qty",qty);v.put("note",note);
        v.put("unit","pcs");v.put("before_stock",0);v.put("after_stock",qty);
        v.put("movement_date",new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.getDefault()).format(new java.util.Date()));
        getWritableDatabase().insert("stock_movements",null,v);
    }
    public boolean changeStock(long id,int qty,boolean incoming,String note){return changeStock(id,qty,incoming,note,"","pcs","","");}
    public boolean changeStock(long id,int qty,boolean incoming,String note,String invoice,String unit,String movementDate,String user){
        if(qty<=0)return false;
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try(Cursor c=db.rawQuery("SELECT name,stock FROM products WHERE id=?",new String[]{String.valueOf(id)})){
            if(!c.moveToFirst())return false;String name=c.getString(0);int old=c.getInt(1);if(!incoming && old<qty)return false;
            int next=incoming?old+qty:old-qty;
            ContentValues v=new ContentValues();v.put("stock",next);db.update("products",v,"id=?",new String[]{String.valueOf(id)});
            ContentValues m=new ContentValues();m.put("product_id",id);m.put("product_name",name);m.put("kind",incoming?"MASUK":"KELUAR");m.put("qty",qty);m.put("note",note);m.put("invoice_code",invoice);m.put("unit",unit);m.put("before_stock",old);m.put("after_stock",next);m.put("movement_date",movementDate);m.put("created_by",user);db.insert("stock_movements",null,m);
            db.setTransactionSuccessful();return true;
        } finally {db.endTransaction();}
    }
    public boolean setStockOpname(long id,int physical,String note,String user){
        if(physical<0)return false;SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try(Cursor c=db.rawQuery("SELECT name,stock FROM products WHERE id=?",new String[]{String.valueOf(id)})){
            if(!c.moveToFirst())return false;String name=c.getString(0);int old=c.getInt(1);int diff=physical-old;
            ContentValues v=new ContentValues();v.put("stock",physical);db.update("products",v,"id=?",new String[]{String.valueOf(id)});
            ContentValues m=new ContentValues();m.put("product_id",id);m.put("product_name",name);m.put("kind","OPNAME");m.put("qty",Math.abs(diff));m.put("note",note==null?"":note);m.put("before_stock",old);m.put("after_stock",physical);m.put("movement_date",new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.getDefault()).format(new java.util.Date()));m.put("created_by",user);db.insert("stock_movements",null,m);
            db.setTransactionSuccessful();return true;
        }finally{db.endTransaction();}
    }
    public List<String[]> getStockMovements(){
        List<String[]> rows=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT product_name,kind,qty,('Invoice: '||COALESCE(invoice_code,'-')||' | Satuan: '||COALESCE(unit,'pcs')||' | Stok: '||COALESCE(before_stock,0)||' → '||COALESCE(after_stock,0)||' | Tanggal: '||COALESCE(NULLIF(movement_date,''),created_at)||' | Petugas: '||COALESCE(created_by,'-')||CASE WHEN COALESCE(note,'')='' THEN '' ELSE ' | '||note END),COALESCE(NULLIF(movement_date,''),created_at) FROM stock_movements ORDER BY id DESC LIMIT 500",null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4)});
        }return rows;
    }
    public boolean checkout(List<String[]> cart,long paid,String invoice){ return checkout(cart,paid,invoice,""); }
    public boolean checkout(List<String[]> cart,long paid,String invoice,String cashierName){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            long total=0;for(String[] item:cart){int q=Integer.parseInt(item[2]);long price=Long.parseLong(item[3]);if(q<=0||price<0)return false;total+=q*price;
                try(Cursor c=db.rawQuery("SELECT stock FROM products WHERE id=?",new String[]{item[0]})){if(!c.moveToFirst()||c.getInt(0)<q)return false;}}
            if(cart.isEmpty()||paid<total)return false;
            ContentValues t=new ContentValues();t.put("invoice",invoice);t.put("total",total);t.put("paid",paid);t.put("change_amount",paid-total);t.put("cashier_name",cashierName==null?"":cashierName);long tid=db.insert("transactions",null,t);if(tid<0)return false;
            for(String[] item:cart){long pid=Long.parseLong(item[0]);String name=item[1];int q=Integer.parseInt(item[2]);long price=Long.parseLong(item[3]);
                ContentValues it=new ContentValues();it.put("transaction_id",tid);it.put("product_id",pid);it.put("product_name",name);it.put("qty",q);it.put("price",price);it.put("subtotal",q*price);db.insert("transaction_items",null,it);
                db.execSQL("UPDATE products SET stock=stock-? WHERE id=?",new Object[]{q,pid});
                int beforeStock;
                try(Cursor current=db.rawQuery("SELECT stock+? FROM products WHERE id=?",new String[]{String.valueOf(q),String.valueOf(pid)})){beforeStock=current.moveToFirst()?current.getInt(0):q;}
                ContentValues m=new ContentValues();m.put("product_id",pid);m.put("product_name",name);m.put("kind","PENJUALAN");m.put("qty",q);m.put("note",invoice);
                m.put("invoice_code",invoice);m.put("unit","pcs");m.put("before_stock",beforeStock);m.put("after_stock",beforeStock-q);
                m.put("movement_date",new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.getDefault()).format(new java.util.Date()));m.put("created_by",cashierName==null?"":cashierName);db.insert("stock_movements",null,m);
            }
            db.setTransactionSuccessful();return true;
        }finally{db.endTransaction();}
    }
    public List<String[]> getTransactions(){
        List<String[]> rows=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id,invoice,created_at,total,paid,change_amount,cashier_name FROM transactions ORDER BY id DESC LIMIT 500",null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6)});
        }return rows;
    }
    public List<String[]> getTransactionsForCashier(String cashierName){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,invoice,created_at,total,paid,change_amount,cashier_name FROM transactions WHERE cashier_name=? ORDER BY id DESC LIMIT 500",new String[]{cashierName==null?"":cashierName})){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6)});
        }return rows;
    }
    public List<String[]> getTransactionItems(long id){
        List<String[]> rows=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT product_name,qty,price,subtotal FROM transaction_items WHERE transaction_id=?",new String[]{String.valueOf(id)})){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3)});
        }return rows;
    }

    // Complete export data: no 200/500 row display limits.
    public List<String[]> getAllTransactionsForExport(){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,invoice,created_at,total,paid,change_amount,cashier_name FROM transactions ORDER BY id ASC",null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6)});
        }return rows;
    }
    public List<String[]> getAllTransactionItemsForExport(){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT t.invoice,t.created_at,t.cashier_name,i.product_name,COALESCE(p.barcode,''),i.qty,i.price,i.subtotal FROM transaction_items i INNER JOIN transactions t ON t.id=i.transaction_id LEFT JOIN products p ON p.id=i.product_id ORDER BY t.id ASC,i.id ASC",null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6),c.getString(7)});
        }return rows;
    }
    public List<String[]> getStockSummaryForExport(){
        List<String[]> rows=new ArrayList<>();
        String sql="SELECT p.id,p.name,p.category,COALESCE(p.barcode,''),p.cost_price,p.sell_price,p.stock,"+
          "COALESCE((SELECT SUM(qty) FROM stock_movements m WHERE m.product_id=p.id AND m.kind='MASUK' AND COALESCE(m.note,'')='Stok awal'),0),"+
          "COALESCE((SELECT SUM(qty) FROM stock_movements m WHERE m.product_id=p.id AND m.kind='MASUK' AND COALESCE(m.note,'')<>'Stok awal'),0),"+
          "COALESCE((SELECT SUM(qty) FROM stock_movements m WHERE m.product_id=p.id AND m.kind IN ('KELUAR','PENJUALAN','TIDAK_LAYAK','PEMAKAIAN_SERVIS')),0) "+
          "FROM products p ORDER BY p.name";
        try(Cursor c=getReadableDatabase().rawQuery(sql,null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6),c.getString(7),c.getString(8),c.getString(9)});
        }return rows;
    }

    public List<String[]> getAllStockMovementsForExport(){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT product_name,kind,qty,('Invoice: '||COALESCE(invoice_code,'-')||' | Satuan: '||COALESCE(unit,'pcs')||' | Stok: '||COALESCE(before_stock,0)||' → '||COALESCE(after_stock,0)||CASE WHEN COALESCE(note,'')='' THEN '' ELSE ' | '||note END),COALESCE(NULLIF(movement_date,''),created_at) FROM stock_movements ORDER BY id ASC",null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4)});
        }return rows;
    }

    public long[] getTodaySummary(){
        try(Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(total),0),COUNT(*) FROM transactions WHERE date(created_at,'localtime')=date('now','localtime')",null)){
            if(c.moveToFirst())return new long[]{c.getLong(0),c.getLong(1)};
        }return new long[]{0,0};
    }
    public long getTodayExpenses(){
        try(Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount),0) FROM expenses WHERE date(created_at,'localtime')=date('now','localtime')",null)){return c.moveToFirst()?c.getLong(0):0;}
    }
    public long getTodayDrawerBalance(){
        try(Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE((SELECT SUM(total) FROM transactions WHERE date(created_at,'localtime')=date('now','localtime')),0)+COALESCE((SELECT SUM(amount) FROM cash_drawer_entries WHERE kind='MASUK' AND date(created_at,'localtime')=date('now','localtime')),0)-COALESCE((SELECT SUM(amount) FROM cash_drawer_entries WHERE kind='KELUAR' AND date(created_at,'localtime')=date('now','localtime')),0)-COALESCE((SELECT SUM(amount) FROM expenses WHERE date(created_at,'localtime')=date('now','localtime')),0)+COALESCE((SELECT SUM(amount) FROM service_payments WHERE date(created_at,'localtime')=date('now','localtime')),0)",null)){return c.moveToFirst()?c.getLong(0):0;}
    }
    public long addCashDrawerEntry(String kind,long amount,String note,String user){
        if((!"MASUK".equals(kind)&&!"KELUAR".equals(kind))||amount<=0||note==null||note.trim().isEmpty())return -1;
        ContentValues v=new ContentValues();v.put("kind",kind);v.put("amount",amount);v.put("note",note.trim());v.put("created_by",user==null?"":user);
        return getWritableDatabase().insert("cash_drawer_entries",null,v);
    }
    public List<String[]> getCashDrawerEntries(){
        List<String[]> rows=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT kind,amount,note,created_by,created_at FROM cash_drawer_entries ORDER BY id DESC LIMIT 500",null)){while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4)});}return rows;
    }
    public List<String[]> getTodayCashDrawerEntries(){
        List<String[]> rows=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT kind,amount,note,created_by,created_at FROM cash_drawer_entries WHERE date(created_at,'localtime')=date('now','localtime') ORDER BY id DESC",null)){while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4)});}return rows;
    }
    public List<String[]> getAllCashDrawerEntriesForExport(){
        List<String[]> rows=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT kind,amount,note,created_by,created_at FROM cash_drawer_entries ORDER BY id",null)){while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4)});}return rows;
    }
    public long submitUnfitGoods(long productId,String productName,int qty,String reason,String notes,String invoice,String enteredBy,String examiner){
        if(productId<=0||qty<=0||productName==null||reason==null||reason.trim().isEmpty())return -1;
        try(Cursor p=getReadableDatabase().rawQuery("SELECT stock FROM products WHERE id=?",new String[]{String.valueOf(productId)})){
            if(!p.moveToFirst()||p.getInt(0)<qty)return -1;
        }
        ContentValues v=new ContentValues();v.put("product_id",productId);v.put("product_name",productName);v.put("qty",qty);v.put("reason",reason.trim());v.put("notes",notes);v.put("invoice_code",invoice);v.put("entered_by",enteredBy);v.put("examiner_name",examiner);v.put("status","MENUNGGU");
        return getWritableDatabase().insert("unfit_goods",null,v);
    }
    public List<String[]> getUnfitGoods(){
        List<String[]> rows=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id,product_name,qty,reason,COALESCE(notes,''),COALESCE(invoice_code,''),COALESCE(entered_by,''),COALESCE(examiner_name,''),COALESCE(approver_name,''),status,created_at FROM unfit_goods ORDER BY id DESC",null)){while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6),c.getString(7),c.getString(8),c.getString(9),c.getString(10)});}return rows;
    }
    public boolean reviewUnfitGoods(long recordId,boolean approve,String approver){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try(Cursor c=db.rawQuery("SELECT product_id,product_name,qty,status FROM unfit_goods WHERE id=?",new String[]{String.valueOf(recordId)})){
            if(!c.moveToFirst()||!"MENUNGGU".equals(c.getString(3)))return false;
            long pid=c.getLong(0);String name=c.getString(1);int qty=c.getInt(2);
            if(approve){
                try(Cursor p=db.rawQuery("SELECT stock FROM products WHERE id=?",new String[]{String.valueOf(pid)})){if(!p.moveToFirst()||p.getInt(0)<qty)return false;int before=p.getInt(0);int after=before-qty;ContentValues stock=new ContentValues();stock.put("stock",after);db.update("products",stock,"id=?",new String[]{String.valueOf(pid)});ContentValues m=new ContentValues();m.put("product_id",pid);m.put("product_name",name);m.put("kind","TIDAK_LAYAK");m.put("qty",qty);m.put("note","Pemeriksaan barang disetujui");m.put("before_stock",before);m.put("after_stock",after);m.put("created_by",approver);db.insert("stock_movements",null,m);}
            }
            ContentValues v=new ContentValues();v.put("status",approve?"DISETUJUI":"DITOLAK");v.put("approver_name",approver);v.put("reviewed_at",new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss",java.util.Locale.getDefault()).format(new java.util.Date()));db.update("unfit_goods",v,"id=?",new String[]{String.valueOf(recordId)});
            db.setTransactionSuccessful();return true;
        }finally{db.endTransaction();}
    }
    public List<String[]> getAllUnfitGoodsForExport(){return getUnfitGoods();}
    public long addExpense(long amount,String note){
        if(amount<=0||note==null||note.trim().isEmpty())return -1;
        ContentValues v=new ContentValues();v.put("amount",amount);v.put("note",note.trim());
        return getWritableDatabase().insert("expenses",null,v);
    }
    public List<String[]> getAllExpensesForExport(){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,amount,note,created_at FROM expenses ORDER BY id ASC",null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3)});
        }return rows;
    }

    public List<String[]> getTodayExpenseRows(){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,amount,note,created_at FROM expenses WHERE date(created_at,'localtime')=date('now','localtime') ORDER BY id DESC",null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3)});
        }return rows;
    }

    public long[] getPeriodSummary(String period){
        String where=period.equals("Tahun")?"strftime('%Y',created_at,'localtime')=strftime('%Y','now','localtime')":period.equals("Bulan")?"strftime('%Y-%m',created_at,'localtime')=strftime('%Y-%m','now','localtime')":"date(created_at,'localtime')=date('now','localtime')";
        try(Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(total),0),COUNT(*) FROM transactions WHERE "+where,null)){if(c.moveToFirst())return new long[]{c.getLong(0),c.getLong(1)};}
        return new long[]{0,0};
    }
    public String[] getStore(){
        try(Cursor c=getReadableDatabase().rawQuery("SELECT store_name,address,phone,logo_uri FROM store_settings WHERE id=1",null)){
            if(c.moveToFirst())return new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3)};
        }return new String[]{"Toko Saya","","",""};
    }
    public void saveStore(String name,String address,String phone){
        saveStore(name,address,phone,getStore()[3]);
    }
    public void saveStore(String name,String address,String phone,String logoUri){
        ContentValues v=new ContentValues();v.put("store_name",name);v.put("address",address);v.put("phone",phone);v.put("logo_uri",logoUri);
        getWritableDatabase().update("store_settings",v,"id=1",null);
    }

    public int countUsers(){try(Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM users",null)){return c.moveToFirst()?c.getInt(0):0;}}
    private String hashPassword(String password,String saltText) throws Exception {
        boolean modern=saltText!=null&&saltText.startsWith("v2:");
        String encoded=modern?saltText.substring(3):saltText;
        byte[] salt=android.util.Base64.decode(encoded,android.util.Base64.NO_WRAP);
        String algorithm=modern?"PBKDF2WithHmacSHA256":"PBKDF2WithHmacSHA1";
        javax.crypto.SecretKeyFactory factory;
        try{factory=javax.crypto.SecretKeyFactory.getInstance(algorithm);}
        catch(Exception unavailable){factory=javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");}
        javax.crypto.spec.PBEKeySpec spec=new javax.crypto.spec.PBEKeySpec(password.toCharArray(),salt,modern?210000:120000,256);
        try{return android.util.Base64.encodeToString(factory.generateSecret(spec).getEncoded(),android.util.Base64.NO_WRAP);}
        finally{spec.clearPassword();}
    }
    public boolean createUser(String username,String displayName,String password,String role){
        try{
            String u=username==null?"":username.trim().toLowerCase(java.util.Locale.ROOT);
            String n=displayName==null?"":displayName.trim();
            if(u.length()<3||n.isEmpty()||password==null||password.length()<6)return false;
            byte[] salt=new byte[16];new java.security.SecureRandom().nextBytes(salt);
            String saltText="v2:"+android.util.Base64.encodeToString(salt,android.util.Base64.NO_WRAP);
            String hash=hashPassword(password,saltText);
            ContentValues v=new ContentValues();v.put("username",u);v.put("display_name",n);v.put("password_hash",hash);v.put("password_salt",saltText);v.put("role",role==null?"cashier":role);
            return getWritableDatabase().insert("users",null,v)>0;
        }catch(Exception e){return false;}
    }
    public String[] authenticateUser(String username,String password){
        String u=username==null?"":username.trim().toLowerCase(java.util.Locale.ROOT);
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,username,display_name,password_hash,password_salt,role FROM users WHERE username=? AND active=1",new String[]{u})){
            if(!c.moveToFirst())return null;
            String expected=c.getString(3),storedSalt=c.getString(4),actual=hashPassword(password==null?"":password,storedSalt);
            byte[] a=android.util.Base64.decode(expected,android.util.Base64.NO_WRAP),b=android.util.Base64.decode(actual,android.util.Base64.NO_WRAP);
            if(!java.security.MessageDigest.isEqual(a,b))return null;
            if(storedSalt==null||!storedSalt.startsWith("v2:")){
                byte[] fresh=new byte[16];new java.security.SecureRandom().nextBytes(fresh);
                String upgradedSalt="v2:"+android.util.Base64.encodeToString(fresh,android.util.Base64.NO_WRAP);
                String upgradedHash=hashPassword(password==null?"":password,upgradedSalt);
                ContentValues upgrade=new ContentValues();upgrade.put("password_salt",upgradedSalt);upgrade.put("password_hash",upgradedHash);
                getWritableDatabase().update("users",upgrade,"id=?",new String[]{c.getString(0)});
            }
            return new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(5)};
        }catch(Exception e){return null;}
    }
    public List<String[]> getUsers(){
        List<String[]> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,username,display_name,role,active FROM users ORDER BY id",null)){
            while(c.moveToNext())rows.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4)});
        }return rows;
    }
    public boolean setUserActive(long id,boolean active){
        ContentValues v=new ContentValues();v.put("active",active?1:0);
        return getWritableDatabase().update("users",v,"id=?",new String[]{String.valueOf(id)})>0;
    }

    public int getProductCount(){try(Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM products",null)){return c.moveToFirst()?c.getInt(0):0;}}
    public int getLowStockCount(){try(Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM products WHERE stock<=5",null)){return c.moveToFirst()?c.getInt(0):0;}}
}
