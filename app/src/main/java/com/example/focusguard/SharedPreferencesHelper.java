package com.example.focusguard;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gestionnaire SharedPreferences pour sauvegarder les limites et l'état de blocage réel des applications.
 */
public class SharedPreferencesHelper {

    private static final String PREF_NAME = "FocusGuardPrefs";
    private static final String KEY_LIMIT_PREFIX = "limit_";
    private static final String KEY_STRICT_PREFIX = "strict_";
    private static final String KEY_BLOCKED_PREFIX = "blocked_";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void saveAppLimit(Context context, String packageName, int limitMinutes, boolean isStrict, boolean isBlocked) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putInt(KEY_LIMIT_PREFIX + packageName, limitMinutes);
        editor.putBoolean(KEY_STRICT_PREFIX + packageName, isStrict);
        editor.putBoolean(KEY_BLOCKED_PREFIX + packageName, isBlocked);
        editor.apply();
    }

    public static int getAppLimit(Context context, String packageName) {
        return getPrefs(context).getInt(KEY_LIMIT_PREFIX + packageName, 0);
    }

    public static boolean isAppStrict(Context context, String packageName) {
        return getPrefs(context).getBoolean(KEY_STRICT_PREFIX + packageName, false);
    }

    public static boolean isAppBlocked(Context context, String packageName) {
        return getPrefs(context).getBoolean(KEY_BLOCKED_PREFIX + packageName, false);
    }

    public static void setAppBlocked(Context context, String packageName, boolean blocked) {
        getPrefs(context).edit().putBoolean(KEY_BLOCKED_PREFIX + packageName, blocked).apply();
    }
}
