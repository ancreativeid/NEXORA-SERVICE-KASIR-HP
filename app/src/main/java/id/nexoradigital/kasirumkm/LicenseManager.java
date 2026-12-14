package id.nexoradigital.kasirumkm;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public final class LicenseManager {
    private static final String PREFS = "nexora_license";
    private static final String KEY_ALIAS = "nexora_license_token_key";
    private static final String TOKEN = "signed_license";
    private static final String TOKEN_IV = "signed_license_iv";
    private static final String DEVICE_ID = "device_id";
    private static final String PACKAGE = "license_package";
    private static final String STORE_ID = "store_id";
    private static final String ROLE = "device_role";

    // Public key only. The matching private key is stored as a Cloudflare Worker secret.
    private static final String PUBLIC_KEY =
            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAj4M+sAmfr1q4pl4usP8P" +
            "OSMDSUaRHAnN6M/1GkLD6yrVsma+LbXuFnCSjYgBtj4IPnzpr27dVLbPhQ+LK6c7" +
            "8kCfyyYisFtBo6jvlf0hyfiiYheNj5seJY1aNTJOAiB1khTb/WiE6ZKnNbScUR9p" +
            "0GKMQ/GwPJMHmLiQzKZ4cgeggIXUle2WI7mXosET/HniL+smgVc5g1cEM8tiWG4M" +
            "Zf3BX35Eyv/tucv2YXdvi5G/fA0Ojko/tBzLpa70aiws0R+jZFD8z4WZY85qa8jI" +
            "Z3wH4w96T1RTAXvVZvNjbdOhgJRmtte+RDpG+1qTP5ir/odX4imdQXjhhYCZf87eDQIDAQAB";

    public interface Callback { void onResult(boolean success, String message); }

    private LicenseManager() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String getDeviceId(Context c) {
        SharedPreferences p = prefs(c);
        String id = p.getString(DEVICE_ID, null);
        if (id == null || id.length() < 8) {
            String androidId = android.provider.Settings.Secure.getString(
                    c.getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);
            if (androidId != null && androidId.length() >= 8 && !"9774d56d682e549c".equals(androidId)) {
                id = "nexora-android-" + androidId;
            } else {
                id = "nexora-" + UUID.randomUUID().toString();
            }
            p.edit().putString(DEVICE_ID, id).apply();
        }
        return id;
    }

    private static SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        java.security.Key existing = ks.getKey(KEY_ALIAS, null);
        if (existing instanceof SecretKey) return (SecretKey) existing;
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .setUserAuthenticationRequired(false).build());
        return generator.generateKey();
    }

    private static void saveLicense(Context c, String license) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        byte[] encrypted = cipher.doFinal(license.getBytes(StandardCharsets.UTF_8));
        prefs(c).edit()
                .putString(TOKEN_IV, Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP))
                .putString(TOKEN, Base64.encodeToString(encrypted, Base64.NO_WRAP)).apply();
    }

    private static String readLicense(Context c) {
        try {
            SharedPreferences p = prefs(c);
            String iv = p.getString(TOKEN_IV, null);
            String encrypted = p.getString(TOKEN, null);
            if (iv == null || encrypted == null) return null;
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(),
                    new GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP)));
            return new String(cipher.doFinal(Base64.decode(encrypted, Base64.NO_WRAP)), StandardCharsets.UTF_8);
        } catch (Exception e) { return null; }
    }

    private static byte[] decodeUrl(String value) {
        return Base64.decode(value, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    private static JSONObject verifyLicense(Context c, String license) throws Exception {
        String[] parts = license.trim().split("\\.", -1);
        if (parts.length != 2) throw new Exception("Format lisensi tidak valid.");
        byte[] payload = decodeUrl(parts[0]);
        byte[] signatureBytes = decodeUrl(parts[1]);
        byte[] publicBytes = Base64.decode(PUBLIC_KEY, Base64.DEFAULT);
        java.security.PublicKey publicKey = KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(publicBytes));
        Signature verifier = Signature.getInstance("SHA256withRSA");
        verifier.initVerify(publicKey);
        verifier.update(payload);
        if (!verifier.verify(signatureBytes)) throw new Exception("Tanda tangan lisensi tidak sah.");
        JSONObject data = new JSONObject(new String(payload, StandardCharsets.UTF_8));
        if (!"SERVICE".equals(data.optString("package"))) throw new Exception("Lisensi bukan untuk aplikasi SERVICE.");
        if (!data.optBoolean("permanent", false)) throw new Exception("Lisensi tidak bersifat permanen.");
        if (!getDeviceId(c).equals(data.optString("device_id"))) throw new Exception("Lisensi ini diterbitkan untuk perangkat lain.");
        if (data.optString("store_id").trim().length() < 3) throw new Exception("Identitas toko pada lisensi tidak valid.");
        return data;
    }

    public static boolean hasActivation(Context c) {
        try {
            String license = readLicense(c);
            if (license == null) return false;
            JSONObject data = verifyLicense(c, license);
            prefs(c).edit().putString(PACKAGE, data.optString("package"))
                    .putString(STORE_ID, data.optString("store_id"))
                    .putString(ROLE, data.optString("role", "owner")).apply();
            return true;
        } catch (Exception e) { return false; }
    }

    public static String getPackage(Context c) {
        return hasActivation(c) ? prefs(c).getString(PACKAGE, "SERVICE") : "BELUM AKTIF";
    }
    public static String getStoreId(Context c) { return prefs(c).getString(STORE_ID, ""); }
    public static String getDeviceRole(Context c) { return prefs(c).getString(ROLE, ""); }

    // Offline activation: no HTTP request and no internet connection required.
    public static void activate(Context context, String code, Callback callback) {
        boolean success = false;
        String message;
        try {
            String cleaned = code == null ? "" : code.trim().replaceAll("\\s+", "");
            JSONObject data = verifyLicense(context, cleaned);
            saveLicense(context, cleaned);
            prefs(context).edit().putString(PACKAGE, data.optString("package"))
                    .putString(STORE_ID, data.optString("store_id"))
                    .putString(ROLE, data.optString("role", "owner")).apply();
            success = true;
            message = "Lisensi SERVICE berhasil diverifikasi dan diaktifkan secara offline untuk toko " + data.optString("store_id") + ".";
        } catch (Exception e) {
            message = e.getMessage() == null ? "Kode lisensi tidak valid." : e.getMessage();
        }
        callback.onResult(success, message);
    }
}
