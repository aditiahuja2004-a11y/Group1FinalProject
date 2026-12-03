package com.example.nutrilicious;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.ArrayList;

/** Encrypted health measurements, with the daily-save and comparison APIs. */
public class HealthDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "nutrilicious.db";
    private static final int DATABASE_VERSION = 5;
    public static final String TABLE_HEALTH_RECORDS = "health_records";
    public static final String COLUMN_RECORD_ID = "record_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_RECORD_DATE = "record_date";
    public static final String COLUMN_CALORIES_INTAKE = "calories_intake";
    public static final String COLUMN_CALORIES_BURNT = "calories_burnt";
    public static final String COLUMN_WATER_INTAKE = "water_intake_litres";
    public static final String COLUMN_SYSTOLIC = "systolic";
    public static final String COLUMN_DIASTOLIC = "diastolic";
    public static final String COLUMN_STEPS = "steps";
    private static final String PAYLOAD = "encrypted_measurements";
    private static final String WHERE_RECORD = COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?";
    private static final String CREATE_TABLE = "CREATE TABLE health_records (record_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "username TEXT NOT NULL, record_date TEXT NOT NULL, encrypted_measurements TEXT NOT NULL, UNIQUE(username, record_date))";

    public HealthDatabaseHelper(Context context) { super(context, DATABASE_NAME, null, DATABASE_VERSION); }

    @Override public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        try (Cursor c = db.rawQuery("PRAGMA secure_delete=ON", null)) { c.moveToFirst(); }
    }

    @Override public void onCreate(SQLiteDatabase db) { db.execSQL(CREATE_TABLE); }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 1 || oldVersion >= 5 || newVersion != 5) {
            throw new IllegalStateException("Unsupported health database migration");
        }
        // SQLiteOpenHelper runs this upgrade transactionally. Preserve IDs and all measurements.
        db.execSQL("ALTER TABLE health_records RENAME TO health_records_legacy");
        onCreate(db);
        try (Cursor c = db.query("health_records_legacy", null, null, null, null, null, null)) {
            while (c.moveToNext()) {
                String user = c.getString(c.getColumnIndexOrThrow(COLUMN_USERNAME));
                String date = c.getString(c.getColumnIndexOrThrow(COLUMN_RECORD_DATE));
                double[] data;
                int encrypted = c.getColumnIndex(PAYLOAD);
                if (encrypted >= 0) {
                    data = decode(c.getString(encrypted), user, date);
                } else {
                    data = new double[]{readNumber(c, COLUMN_CALORIES_INTAKE),
                            readNumber(c, COLUMN_CALORIES_BURNT), readNumber(c, COLUMN_WATER_INTAKE),
                            readNumber(c, COLUMN_SYSTOLIC), readNumber(c, COLUMN_DIASTOLIC), readLegacySteps(c)};
                }
                ContentValues row = values(user, date, data);
                row.put(COLUMN_RECORD_ID, c.getLong(c.getColumnIndexOrThrow(COLUMN_RECORD_ID)));
                db.insertOrThrow(TABLE_HEALTH_RECORDS, null, row);
            }
        }
        db.execSQL("DROP TABLE health_records_legacy");
    }

    private static double readNumber(Cursor c, String name) {
        int i = c.getColumnIndex(name);
        return i < 0 || c.isNull(i) ? 0 : c.getDouble(i);
    }

    private static double readLegacySteps(Cursor c) {
        int i = c.getColumnIndex(COLUMN_STEPS);
        if (i < 0) i = c.getColumnIndex("step_count");
        return i < 0 || c.isNull(i) ? -1 : c.getDouble(i);
    }

    private static boolean validKey(String user, String date) {
        return user != null && !user.trim().isEmpty() && date != null && !date.trim().isEmpty();
    }

    private static String context(String user, String date) {
        return "health:" + user.length() + ":" + user + ":" + date;
    }

    private static double[] emptyRecord() { return new double[]{0, 0, 0, 0, 0, -1}; }

    private static ContentValues values(String user, String date, double[] data) {
        try {
            JSONArray measurements = new JSONArray();
            for (double n : data) measurements.put(n);
            ContentValues row = new ContentValues();
            row.put(COLUMN_USERNAME, user);
            row.put(COLUMN_RECORD_DATE, date);
            row.put(PAYLOAD, SecureData.encrypt(measurements.toString(), context(user, date)));
            return row;
        } catch (JSONException e) { throw new IllegalArgumentException("Invalid health measurement", e); }
    }

    private static double[] decode(String encrypted, String user, String date) {
        try {
            JSONArray a = new JSONArray(SecureData.decrypt(encrypted, context(user, date)));
            if (a.length() != 3 && a.length() != 6) throw new IllegalStateException("Invalid health record length");
            double[] data = emptyRecord();
            for (int i = 0; i < a.length(); i++) data[i] = a.getDouble(i);
            return data;
        } catch (JSONException e) { throw new IllegalStateException("Invalid health record", e); }
    }

    private double[] readRecord(SQLiteDatabase db, String user, String date) {
        try (Cursor c = db.query(TABLE_HEALTH_RECORDS, new String[]{PAYLOAD}, WHERE_RECORD,
                new String[]{user, date}, null, null, null)) {
            return c.moveToFirst() ? decode(c.getString(0), user, date) : null;
        }
    }

    // Preserve Jimmy's atomic upsert, with encryption instead of plaintext columns.
    private boolean upsert(String user, String date, ContentValues changes) {
        if (!validKey(user, date)) return false;
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();
            try {
                double[] data = readRecord(db, user, date);
                if (data == null) data = emptyRecord();
                String[] fields = {COLUMN_CALORIES_INTAKE, COLUMN_CALORIES_BURNT, COLUMN_WATER_INTAKE,
                        COLUMN_SYSTOLIC, COLUMN_DIASTOLIC, COLUMN_STEPS};
                for (int i = 0; i < fields.length; i++) {
                    if (changes.containsKey(fields[i])) data[i] = changes.getAsDouble(fields[i]);
                }
                ContentValues row = values(user, date, data);
                int updated = db.update(TABLE_HEALTH_RECORDS, row, WHERE_RECORD, new String[]{user, date});
                if (updated == 0) db.insertOrThrow(TABLE_HEALTH_RECORDS, null, row);
                db.setTransactionSuccessful();
                return true;
            } finally { db.endTransaction(); }
        } catch (RuntimeException e) { return false; }
    }

    public boolean saveDailyRecord(String username, String date, double intake, double burnt,
                                   double water, int steps, Integer systolic, Integer diastolic) {
        if (!validKey(username, date) || steps < 0 || steps > 1000000) return false;
        ContentValues changes = new ContentValues();
        changes.put(COLUMN_CALORIES_INTAKE, intake);
        changes.put(COLUMN_CALORIES_BURNT, burnt);
        changes.put(COLUMN_WATER_INTAKE, water);
        changes.put(COLUMN_STEPS, steps);
        if (systolic != null && diastolic != null) {
            if (systolic <= diastolic || diastolic <= 0) return false;
            changes.put(COLUMN_SYSTOLIC, systolic);
            changes.put(COLUMN_DIASTOLIC, diastolic);
        }
        return upsert(username, date, changes);
    }

    public boolean saveRecord(String username, String date, double intake, double burnt, double water) {
        ContentValues changes = new ContentValues();
        changes.put(COLUMN_CALORIES_INTAKE, intake);
        changes.put(COLUMN_CALORIES_BURNT, burnt);
        changes.put(COLUMN_WATER_INTAKE, water);
        return upsert(username, date, changes);
    }

    public boolean saveRecord(String username, String date, double intake, double burnt, double water, int steps) {
        return saveDailyRecord(username, date, intake, burnt, water, steps, null, null);
    }

    public boolean saveBloodPressure(String username, String date, int systolic, int diastolic) {
        if (systolic <= diastolic || diastolic <= 0) return false;
        ContentValues changes = new ContentValues();
        changes.put(COLUMN_SYSTOLIC, systolic);
        changes.put(COLUMN_DIASTOLIC, diastolic);
        return upsert(username, date, changes);
    }

    public int[] getBloodPressure(String username, String date) {
        if (!validKey(username, date)) return null;
        double[] data = readRecord(getReadableDatabase(), username, date);
        if (data == null || data[3] <= 0 || data[4] <= 0) return null;
        return new int[]{(int) data[3], (int) data[4]};
    }

    public boolean saveStepCount(String username, String date, int steps) {
        if (steps < 0 || steps > 1000000) return false;
        ContentValues changes = new ContentValues();
        changes.put(COLUMN_STEPS, steps);
        return upsert(username, date, changes);
    }

    public Integer getStepCount(String username, String date) {
        if (!validKey(username, date)) return null;
        double[] data = readRecord(getReadableDatabase(), username, date);
        return data == null || data[5] < 0 ? null : (int) data[5];
    }

    // Four values in the order expected by the latest health comparison UI.
    public double[] getRecord(String username, String date) {
        if (!validKey(username, date)) return null;
        double[] data = readRecord(getReadableDatabase(), username, date);
        return data == null ? null : new double[]{data[0], data[1], data[2], data[5]};
    }

    public ArrayList<String> getSavedDates(String username) {
        ArrayList<String> dates = new ArrayList<>();
        if (username == null || username.trim().isEmpty()) return dates;
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_HEALTH_RECORDS, new String[]{COLUMN_RECORD_DATE},
                COLUMN_USERNAME + " = ?", new String[]{username}, null, null, COLUMN_RECORD_DATE + " DESC")) {
            while (c.moveToNext()) dates.add(c.getString(0));
        }
        return dates;
    }
}
