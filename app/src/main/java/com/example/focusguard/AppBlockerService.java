package com.example.focusguard;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

/**
 * SERVICE SYSTÈME EN ARRIÈRE-PLAN
 * Surveille les applications actives.
 * - Mode Strict : Verrouillage immédiat avec compte à rebours.
 * - Mode Souple : Avertissement simple avec possibilité de continuer.
 */
public class AppBlockerService extends AccessibilityService {

    private static final String TAG = "FocusGuardBlocker";
    private static long lastSoftAlertTime = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;

        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            String packageName = event.getPackageName().toString();

            // Ne pas intercepter FocusGuard lui-même
            if (packageName.equals(getPackageName())) return;

            DatabaseHelper dbHelper = new DatabaseHelper(this);
            int limitMinutes = dbHelper.getAppLimit(packageName);
            if (limitMinutes <= 0) {
                dbHelper.close();
                return;
            }

            boolean isStrict = dbHelper.isAppStrict(packageName);
            boolean isBlocked = dbHelper.isAppBlocked(packageName);
            dbHelper.close();

            // Vérifier le vrai temps d'utilisation
            int realUsage = UsageStatsHelper.getRealUsageMinutes(this, packageName);
            if (realUsage >= limitMinutes) {
                isBlocked = true;
            }

            // Si la limite est atteinte
            if (isBlocked) {
                // Pour le mode souple : éviter de réafficher l'alerte en boucle si l'utilisateur a choisi de continuer
                if (!isStrict) {
                    long now = System.currentTimeMillis();
                    if (now - lastSoftAlertTime < 2 * 60 * 1000) { // 2 minutes de répit
                        return;
                    }
                    lastSoftAlertTime = now;
                }

                Log.w(TAG, "⚠️ LIMITE ATTEINTE : " + packageName + " | Mode Strict : " + isStrict);

                Intent lockIntent = new Intent(this, LockActivity.class);
                lockIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                lockIntent.putExtra("blockedPackage", packageName);
                String blockedName = packageName.contains("youtube") ? "YouTube"
                        : (packageName.contains("chrome") ? "Chrome" : packageName);
                lockIntent.putExtra("blockedName", blockedName);
                lockIntent.putExtra("isStrict", isStrict);
                startActivity(lockIntent);
            }
        }
    }

    @Override
    public void onInterrupt() {
        Log.e(TAG, "Service interrompu");
    }
}
