package com.example.sprintproject.util;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;

import com.example.sprintproject.view.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;

import java.io.File;

public final class AppUtils {
    private AppUtils() {}

    public static void logoutAndRestart(Activity activity) {
        // 1) Firebase sign out (safe even if not logged in)
        try { FirebaseAuth.getInstance().signOut(); } catch (Exception ignored) {}

        // 2) Clear caches
        deleteDir(activity.getCacheDir());
        File extCache = activity.getExternalCacheDir();
        if (extCache != null) deleteDir(extCache);

        // 3) Clear shared preferences by deleting xml files in shared_prefs
        try {
            File sharedPrefsDir = new File(activity.getApplicationInfo().dataDir, "shared_prefs");
            if (sharedPrefsDir.exists()) {
                File[] files = sharedPrefsDir.listFiles();
                if (files != null) {
                    for (File f : files) { // delete each preference file
                        //noinspection ResultOfMethodCallIgnored
                        f.delete();
                    }
                }
            }
        } catch (Exception ignored) {}

        // 4) Relaunch LoginActivity with a cleared task
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            activity.finishAffinity();
        } else {
            activity.finish();
        }
    }

    private static boolean deleteDir(File dir) {
        if (dir == null) return false;
        if (dir.isDirectory()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteDir(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        return dir.delete();
    }
}