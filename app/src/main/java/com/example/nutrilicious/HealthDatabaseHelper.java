package com.example.nutrilicious;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import org.json.JSONArray;
import org.json.JSONException;

/** Version 2 encrypts each day's health measurements with the Android Keystore key. */
public class HealthDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "nutrilicious.db";
    private static final int DATABASE_VERSION = 2;
    public static final String TABLE_HEALTH_RECORDS = "health_records";
    public static final String COLUMN_RECORD_ID = "record_id", COLUMN_USERNAME = "username", COLUMN_RECORD_DATE = "record_date";
    public static final String COLUMN_CALORIES_INTAKE = "calories_intake", COLUMN_CALORIES_BURNT = "calories_burnt", COLUMN_WATER_INTAKE = "water_intake_litres";
    private static final String PAYLOAD = "encrypted_measurements";
    private static final String CREATE_TABLE = "CREATE TABLE health_records (record_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "username TEXT NOT NULL, record_date TEXT NOT NULL, encrypted_measurements TEXT NOT NULL, UNIQUE(username, record_date))";

    public HealthDatabaseHelper(Context context) { super(context, DATABASE_NAME, null, DATABASE_VERSION); }
    @Override public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        try (Cursor cursor = db.rawQuery("PRAGMA secure_delete=ON", null)) { cursor.moveToFirst(); }
    }
    @Override public void onCreate(SQLiteDatabase db) { db.execSQL(CREATE_TABLE); }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion != 1 || newVersion != 2) throw new IllegalStateException("Unsupported health database migration");
        // SQLiteOpenHelper runs this upgrade in a transaction: a failure rolls it back.
        db.execSQL("ALTER TABLE health_records RENAME TO health_records_legacy");
        onCreate(db);
        try (Cursor c = db.query("health_records_legacy", new String[]{COLUMN_RECORD_ID, COLUMN_USERNAME, COLUMN_RECORD_DATE,
                COLUMN_CALORIES_INTAKE, COLUMN_CALORIES_BURNT, COLUMN_WATER_INTAKE}, null, null, null, null, null)) {
            while (c.moveToNext()) {
                ContentValues values = values(c.getString(1), c.getString(2), c.getDouble(3), c.getDouble(4), c.getDouble(5));
                values.put(COLUMN_RECORD_ID, c.getLong(0));
                db.insertOrThrow(TABLE_HEALTH_RECORDS, null, values);
            }
        }
        db.execSQL("DROP TABLE health_records_legacy");
    }
    private static String context(String user, String date) { return "health:" + user.length() + ":" + user + ":" + date; }
    private static ContentValues values(String user, String date, double intake, double burnt, double water) {
        try {
            JSONArray measurements = new JSONArray().put(intake).put(burnt).put(water);
            ContentValues values = new ContentValues();
            values.put(COLUMN_USERNAME, user); values.put(COLUMN_RECORD_DATE, date);
            values.put(PAYLOAD, SecureData.encrypt(measurements.toString(), context(user, date)));
            return values;
        } catch (JSONException e) { throw new IllegalArgumentException("Invalid measurement", e); }
    }
    public boolean saveRecord(String username, String recordDate, double intake, double burnt, double water) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            return db.insertWithOnConflict(TABLE_HEALTH_RECORDS, null, values(username, recordDate, intake, burnt, water), SQLiteDatabase.CONFLICT_REPLACE) != -1;
        } catch (RuntimeException e) { return false; }
        finally { close(); }
    }
    public double[] getRecord(String username, String recordDate) {
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor c = db.query(TABLE_HEALTH_RECORDS, new String[]{PAYLOAD}, COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?",
                    new String[]{username, recordDate}, null, null, null)) {
                if (!c.moveToFirst()) return null;
                JSONArray data = new JSONArray(SecureData.decrypt(c.getString(0), context(username, recordDate)));
                return new double[]{data.getDouble(0), data.getDouble(1), data.getDouble(2)};
            }
        } catch (JSONException e) { throw new IllegalStateException("Invalid health record", e); }
        finally { close(); }
    }
}
