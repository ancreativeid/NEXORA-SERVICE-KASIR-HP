package id.nexoradigital.kasirumkm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public final class AppUpdateManager {
    private static final String API = "https://nexora-service-kasir-hp.ancreative-id.workers.dev/v1/app-version";
    private static final String PREFS = "nexora_app_updates";
    private static final String LAST_CHECK = "last_successful_check";
    private static volatile boolean checking = false;

    private AppUpdateManager() {}

    public static void check(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || checking) return;
        Context app = activity.getApplicationContext();
        long last = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(LAST_CHECK, 0L);
        if (System.currentTimeMillis() - last < 12L * 60L * 60L * 1000L) return;
        checking = true;
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(API).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                connection.setRequestProperty("Accept", "application/json");
                int status = connection.getResponseCode();
                if (status < 200 || status >= 300) return;
                StringBuilder body = new StringBuilder();
                try (InputStream stream = connection.getInputStream();
                     BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                }
                JSONObject data = new JSONObject(body.toString());
                if (!data.optBoolean("ok")) return;
                String latest = data.optString("latestVersionName", "").trim();
                String download = data.optString("downloadUrl", "").trim();
                if (latest.isEmpty() || !download.startsWith("https://")) return;
                app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                        .putLong(LAST_CHECK, System.currentTimeMillis()).apply();
                String installed = activity.getPackageManager()
                        .getPackageInfo(activity.getPackageName(), 0).versionName;
                if (compareVersions(latest, installed) <= 0) return;
                String notes = data.optString("releaseNotes", "").trim();
                if (notes.isEmpty()) notes = "Perbaikan dan penyempurnaan aplikasi.";
                final String version = latest;
                final String releaseNotes = notes;
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    new AlertDialog.Builder(activity)
                            .setTitle("UPDATE TERSEDIA • v" + version)
                            .setMessage("Versi terbaru NEXORA SERVICE & KASIR HP sudah tersedia.\n\n" +
                                    releaseNotes + "\n\nLisensi Anda tetap berlaku. Data aplikasi tersimpan di perangkat; lakukan backup sebelum memasang update.")
                            .setPositiveButton("UNDUH UPDATE", (dialog, which) -> {
                                try {
                                    activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(download)));
                                } catch (Exception ignored) { }
                            })
                            .setNegativeButton("NANTI", null)
                            .show();
                });
            } catch (Exception ignored) {
                // Update checks are optional; offline app use must never be interrupted.
            } finally {
                if (connection != null) connection.disconnect();
                checking = false;
            }
        }).start();
    }

    private static int compareVersions(String a, String b) {
        String[] left = a.replaceFirst("^[vV]", "").split("\\.");
        String[] right = (b == null ? "" : b).replaceFirst("^[vV]", "").split("\\.");
        int count = Math.max(left.length, right.length);
        for (int i = 0; i < count; i++) {
            long x = i < left.length ? number(left[i]) : 0;
            long y = i < right.length ? number(right[i]) : 0;
            if (x != y) return Long.compare(x, y);
        }
        return 0;
    }

    private static long number(String value) {
        try { return Long.parseLong(value.replaceAll("[^0-9].*$", "")); }
        catch (Exception ignored) { return 0; }
    }
}
