package com.example.focusguard;

/**
 * Modèle de données représentant une application installée et son statut de blocage réel.
 */
public class AppItem {
    private String name;
    private String packageName;
    private String category;
    private int usageMinutes;
    private int limitMinutes;
    private boolean isBlocked;

    public AppItem(String name, String packageName, String category, int usageMinutes) {
        this.name = name;
        this.packageName = packageName;
        this.category = category;
        this.usageMinutes = usageMinutes;
        this.limitMinutes = 0;
        this.isBlocked = false;
    }

    public String getName() {
        return name;
    }

    public String getPackageName() {
        return packageName;
    }

    public String getCategory() {
        return category;
    }

    public int getUsageMinutes() {
        return usageMinutes;
    }

    public void setUsageMinutes(int usageMinutes) {
        this.usageMinutes = usageMinutes;
    }

    public int getLimitMinutes() {
        return limitMinutes;
    }

    public void setLimitMinutes(int limitMinutes) {
        this.limitMinutes = limitMinutes;
        if (limitMinutes > 0 && usageMinutes >= limitMinutes) {
            this.isBlocked = true;
        } else {
            this.isBlocked = false;
        }
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }

    public String getFormattedTime() {
        if (usageMinutes >= 60) {
            int h = usageMinutes / 60;
            int m = usageMinutes % 60;
            return m > 0 ? h + "h " + m + "m" : h + "h 00m";
        }
        return usageMinutes + " min";
    }
}
