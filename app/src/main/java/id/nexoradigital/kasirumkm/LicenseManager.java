package id.nexoradigital.kasirumkm;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public final class LicenseManager {
    // Stable workers.dev route for the deployed Worker (not a version-specific deployment URL).
    private static final String API = "https://nexora-service-kasir-hp.ancreative-id.workers.dev";
    private static final String PREFS = "nexora_license";
    private static final String KEY_ALIAS = "nexora_license_token_key";
    private static final String TOKEN = "device_token";
    private static final String TOKEN_IV = "device_token_iv";
    private static final String DEVICE_ID = "device_id";
    private static final String PACKAGE = "license_package";
    private static final String STORE_ID = "store_id";
    private static final String ROLE = "device_role";

    public interface Callback {
        void onResult(boolean success, String message);
    }

    private LicenseManager() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String getDeviceId(Context c) {
        SharedPreferences p = prefs(c);
        String id = p.getString(DEVICE_ID, null);
        if (id == null || id.length() < 8) {
            // Android ID is stable across reinstall for the same app signing identity on Android 8+.
            String androidId = android.provider.Settings.Secure.getString(
                    c.getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);
            if (androidId != null && androidId.length() >= 8 && !"9774d56d682e549c".equals(androidId)) {
                id = "nexora-android-" + androidId;
            } else {
                id = UUID.randomUUID().toString();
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
                .setUserAuthenticationRequired(false)
                .build());
        return generator.generateKey();
    }

    private static void saveToken(Context c, String token) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        byte[] encrypted = cipher.doFinal(token.getBytes(StandardCharsets.UTF_8));
        prefs(c).edit()
                .putString(TOKEN_IV, Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP))
                .putString(TOKEN, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                .apply();
    }

    public static String getToken(Context c) {
        try {
            SharedPreferences p = prefs(c);
            String ivText = p.getString(TOKEN_IV, null);
            String encryptedText = p.getString(TOKEN, null);
            if (ivText == null || encryptedText == null) return null;
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(),
                    new GCMParameterSpec(128, Base64.decode(ivText, Base64.NO_WRAP)));
            return new String(cipher.doFinal(Base64.decode(encryptedText, Base64.NO_WRAP)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    private static String normalizePackage(String value) {
        if (value == null) return "";
        String pkg = value.trim().toUpperCase(java.util.Locale.ROOT);
        return "STARTER".equals(pkg) ? pkg : "";
    }

    public static boolean hasActivation(Context c) {
        String token = getToken(c);
        return token != null && token.length() >= 32 && !normalizePackage(prefs(c).getString(PACKAGE, "")).isEmpty();
    }

    public static String getPackage(Context c) {
        String pkg = normalizePackage(prefs(c).getString(PACKAGE, ""));
        return pkg.isEmpty() ? "BELUM AKTIF" : pkg;
    }

    public static String getStoreId(Context c) {
        return prefs(c).getString(STORE_ID, "");
    }

    public static String getDeviceRole(Context c) {
        return prefs(c).getString(ROLE, "");
    }

    public static void activate(Context context, String code, Callback callback) {
        Context app = context.getApplicationContext();
        new Thread(() -> {
            HttpURLConnection connection = null;
            boolean success = false;
            String message;
            try {
                URL url = new URL(API + "/v1/license/activate");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");

                JSONObject payload = new JSONObject();
                payload.put("code", code.trim().toUpperCase(java.util.Locale.ROOT));
                payload.put("device_id", getDeviceId(app));
                byte[] bytes = payload.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(bytes);
                }

                int status = connection.getResponseCode();
                InputStream stream = status >= 200 && status < 300
                        ? connection.getInputStream() : connection.getErrorStream();
                StringBuilder response = new StringBuilder();
                if (stream != null) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) response.append(line);
                    }
                }
                JSONObject json = new JSONObject(response.toString());
                if (status >= 200 && status < 300 && json.optBoolean("ok")) {
                    String token = json.optString("device_token", "");
                    String pkg = normalizePackage(json.optString("package", ""));
                    String storeId = json.optString("store_id", "").trim();
                    String deviceRole = json.optString("role", "");
                    if (token.length() < 32) throw new Exception("Token aktivasi dari server tidak valid.");
                    if (pkg.isEmpty()) throw new Exception("Paket lisensi dari server tidak dikenal. Aktivasi dibatalkan.");
                    if (storeId.length() < 3) throw new Exception("Identitas toko dari server tidak valid.");
                    if (!"owner".equals(deviceRole) && !"cashier".equals(deviceRole)) throw new Exception("Peran perangkat dari server tidak valid.");
                    saveToken(app, token);
                    prefs(app).edit()
                            .putString(PACKAGE, pkg)
                            .putString(STORE_ID, storeId)
                            .putString(ROLE, deviceRole)
                            .apply();
                    success = true;
                    message = "Lisensi " + getPackage(app) + " berhasil diaktifkan pada perangkat ini.";
                } else {
                    message = json.optString("error", "Aktivasi gagal. Periksa kode lisensi dan koneksi internet.");
                }
            } catch (Exception e) {
                message = "Tidak dapat terhubung ke server lisensi. Periksa internet lalu coba lagi.";
            } finally {
                if (connection != null) connection.disconnect();
            }
            final boolean result = success;
            final String resultMessage = message;
            new Handler(Looper.getMainLooper()).post(() -> callback.onResult(result, resultMessage));
        }).start();
    }
}
