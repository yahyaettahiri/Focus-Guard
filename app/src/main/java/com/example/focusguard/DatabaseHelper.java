package com.example.focusguard;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Gestionnaire de base de données SQLite persistant (conforme au cours).
 * Stocke les limites d'applications, le mode (strict/souple) et l'état de blocage.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "focusguard.db";
    private static final int DB_VERSION = 2;

    public static final String TABLE_USERS = "users";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";

    public static final String TABLE_LIMITS = "app_limits";
    public static final String COL_ID = "id";
    public static final String COL_APP_NAME = "app_name";
    public static final String COL_PACKAGE_NAME = "package_name";
    public static final String COL_LIMIT_MINUTES = "limit_minutes";
    public static final String COL_IS_STRICT = "is_strict";
    public static final String COL_IS_BLOCKED = "is_blocked";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_LIMITS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_APP_NAME + " TEXT NOT NULL, " +
                COL_PACKAGE_NAME + " TEXT NOT NULL UNIQUE, " +
                COL_LIMIT_MINUTES + " INTEGER NOT NULL, " +
                COL_IS_STRICT + " INTEGER NOT NULL DEFAULT 0, " +
                COL_IS_BLOCKED + " INTEGER NOT NULL DEFAULT 0)";
        db.execSQL(sql);

        String sqlUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT NOT NULL UNIQUE, " +
                COL_PASSWORD + " TEXT NOT NULL)";
        db.execSQL(sqlUsers);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LIMITS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * Inscrit un nouvel utilisateur dans SQLite. Retourne -1 si le nom existe déjà.
     */
    public long registerUser(String username, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        return db.insert(TABLE_USERS, null, values);
    }

    /**
     * Vérifie si un utilisateur existe dans SQLite avec ce mot de passe.
     */
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_ID + " FROM " + TABLE_USERS +
                        " WHERE " + COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{username, password}
        );
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    /**
     * Insère ou met à jour la limite d'une application (CRUD : Create / Update).
     */
    public long saveAppLimit(String appName, String packageName, int limitMinutes, boolean isStrict, boolean isBlocked) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_APP_NAME, appName != null ? appName : packageName);
        values.put(COL_PACKAGE_NAME, packageName);
        values.put(COL_LIMIT_MINUTES, limitMinutes);
        values.put(COL_IS_STRICT, isStrict ? 1 : 0);
        values.put(COL_IS_BLOCKED, isBlocked ? 1 : 0);

        int rows = db.update(TABLE_LIMITS, values, COL_PACKAGE_NAME + " = ?", new String[]{packageName});
        if (rows > 0) {
            return rows;
        }
        return db.insert(TABLE_LIMITS, null, values);
    }

    /**
     * Retourne toutes les limites sous forme de Cursor (avec alias _id pour SimpleCursorAdapter).
     */
    public Cursor afficherLimites() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT " + COL_ID + " AS _id, " +
                        COL_APP_NAME + ", " +
                        COL_PACKAGE_NAME + ", " +
                        COL_LIMIT_MINUTES + ", " +
                        COL_IS_STRICT + ", " +
                        COL_IS_BLOCKED +
                        " FROM " + TABLE_LIMITS + " ORDER BY " + COL_APP_NAME,
                null
        );
    }

    public int getAppLimit(String packageName) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_LIMIT_MINUTES + " FROM " + TABLE_LIMITS + " WHERE " + COL_PACKAGE_NAME + " = ?",
                new String[]{packageName}
        );
        int limit = 0;
        if (c.moveToFirst()) {
            limit = c.getInt(0);
        }
        c.close();
        return limit;
    }

    public boolean isAppStrict(String packageName) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_IS_STRICT + " FROM " + TABLE_LIMITS + " WHERE " + COL_PACKAGE_NAME + " = ?",
                new String[]{packageName}
        );
        boolean strict = false;
        if (c.moveToFirst()) {
            strict = c.getInt(0) == 1;
        }
        c.close();
        return strict;
    }

    public boolean isAppBlocked(String packageName) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_IS_BLOCKED + " FROM " + TABLE_LIMITS + " WHERE " + COL_PACKAGE_NAME + " = ?",
                new String[]{packageName}
        );
        boolean blocked = false;
        if (c.moveToFirst()) {
            blocked = c.getInt(0) == 1;
        }
        c.close();
        return blocked;
    }

    public int supprimerLimite(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_LIMITS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
