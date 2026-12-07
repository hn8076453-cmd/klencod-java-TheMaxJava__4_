package com.themax.themes;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import rikka.shizuku.Shizuku;

public final class ShizukuInstaller {
    public interface Callback { void onResult(boolean success, String message); }
    private static final int REQUEST_CODE = 4101;
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private ShizukuInstaller() {}

    public static boolean available() { return !Shizuku.isPreV11() && Shizuku.pingBinder(); }
    public static boolean hasPermission() { return available() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED; }
    public static void requestPermission() { if (available()) Shizuku.requestPermission(REQUEST_CODE); }

    public static void install(Context context, Theme theme, Callback callback) {
        EXECUTOR.execute(() -> {
            try {
                File staging = new File(context.getExternalFilesDir("theme-staging"), theme.fileName);
                copyToStaging(context, Uri.parse(theme.uri), staging);
                String launcher = findLauncher(context);
                if (launcher == null) { post(callback, false, "لم يتم العثور على XOS أو HiOS أو itel Launcher."); return; }
                String source = shellQuote(staging.getAbsolutePath());
                String file = shellQuote(theme.fileName);
                String command = "src=" + source + "; name=" + file + "; " +
                        "for d in " + targetDirectories(launcher) + "; do " +
                        "mkdir -p \"$d\" 2>/dev/null && cp -f \"$src\" \"$d/$name\" 2>/dev/null && echo OK:$d && exit 0; " +
                        "done; echo FAIL; exit 1";
                Process process = Shizuku.newProcess(new String[]{"sh", "-c", command}, null, null);
                byte[] out = readAll(process.getInputStream());
                byte[] err = readAll(process.getErrorStream());
                int code = process.waitFor();
                String output = new String(out, StandardCharsets.UTF_8).trim();
                if (code == 0 && output.startsWith("OK:")) post(callback, true, output.substring(3));
                else post(callback, false, "تعذر الوصول إلى مجلد Theme/DIY عبر Shizuku.");
            } catch (Exception e) { post(callback, false, "Shizuku غير جاهز أو تم رفض الوصول."); }
        });
    }

    private static void copyToStaging(Context context, Uri uri, File target) throws Exception {
        File parent = target.getParentFile(); if (parent != null) parent.mkdirs();
        try (InputStream in = context.getContentResolver().openInputStream(uri); OutputStream out = new FileOutputStream(target)) {
            if (in == null) throw new Exception("source unavailable"); byte[] buffer = new byte[8192]; int n; while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
        }
    }

    private static byte[] readAll(InputStream input) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream(); byte[] buffer = new byte[4096]; int n;
        while ((n = input.read(buffer)) > 0) output.write(buffer, 0, n);
        return output.toByteArray();
    }

    private static String findLauncher(Context context) {
        String[] candidates = {"com.transsion.XOSLauncher", "com.transsion.hilauncher", "com.transsion.itel.launcher", "com.transsion.launcher3"};
        for (String pkg : candidates) try { context.getPackageManager().getPackageInfo(pkg, 0); return pkg; } catch (Exception ignored) {}
        return null;
    }

    private static String targetDirectories(String launcher) {
        String base = "/storage/emulated/0/Android/data/" + launcher + "/files/";
        return shellQuote(base + "Theme/DIY") + " " + shellQuote(base + "theme/DIY") + " " + shellQuote(base + "Theme") + " " + shellQuote(base + "theme");
    }

    private static String shellQuote(String value) { return "'" + value.replace("'", "'\\''") + "'"; }
    private static void post(Callback callback, boolean success, String message) { new Handler(Looper.getMainLooper()).post(() -> callback.onResult(success, message)); }
}
