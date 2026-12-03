
package com.example.nutrilicious;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class HealthDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "nutrilicious.db";
    private static final int DATABASE_VERSION = 4;

    public static final String TABLE_HEALTH_RECORDS = "health_records";
    public static final String COLUMN_RECORD_ID = "record_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_RECORD_DATE = "record_date";
    public static final String COLUMN_CALORIES_INTAKE = "calories_intake";
    public static final String COLUMN_CALORIES_BURNT = "calories_burnt";
    public static final String COLUMN_WATER_INTAKE = "water_intake_litres";

    public static final String COLUMN_SYSTOLIC = "systolic";
    public static final String COLUMN_DIASTOLIC = "diastolic";

    // New step count column
    public static final String COLUMN_STEPS = "steps";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_HEALTH_RECORDS + " (" +
                    COLUMN_RECORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USERNAME + " TEXT NOT NULL, " +
                    COLUMN_RECORD_DATE + " TEXT NOT NULL, " +
                    COLUMN_CALORIES_INTAKE + " REAL NOT NULL, " +
                    COLUMN_CALORIES_BURNT + " REAL NOT NULL, " +
                    COLUMN_WATER_INTAKE + " REAL NOT NULL, " +
                    COLUMN_SYSTOLIC + " INTEGER NOT NULL DEFAULT 0, " +
                    COLUMN_DIASTOLIC + " INTEGER NOT NULL DEFAULT 0, " +
                    COLUMN_STEPS + " INTEGER NOT NULL DEFAULT 0, " +
                    "UNIQUE(" + COLUMN_USERNAME + ", " +
                    COLUMN_RECORD_DATE + ")" +
                    ")";

    public HealthDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            if (!hasColumn(db, COLUMN_SYSTOLIC)) db.execSQL("ALTER TABLE " + TABLE_HEALTH_RECORDS + " ADD COLUMN " + COLUMN_SYSTOLIC + " INTEGER NOT NULL DEFAULT 0");
            if (!hasColumn(db, COLUMN_DIASTOLIC)) db.execSQL("ALTER TABLE " + TABLE_HEALTH_RECORDS + " ADD COLUMN " + COLUMN_DIASTOLIC + " INTEGER NOT NULL DEFAULT 0");
            boolean hadSteps = hasColumn(db, COLUMN_STEPS);
            if (!hadSteps) db.execSQL("ALTER TABLE " + TABLE_HEALTH_RECORDS + " ADD COLUMN " + COLUMN_STEPS + " INTEGER NOT NULL DEFAULT 0");
            if (!hadSteps && hasColumn(db, "step_count")) {
                db.execSQL("UPDATE " + TABLE_HEALTH_RECORDS + " SET " + COLUMN_STEPS + " = COALESCE(step_count, -1)");
            } else if (!hadSteps) {
                db.execSQL("UPDATE " + TABLE_HEALTH_RECORDS + " SET " + COLUMN_STEPS + " = -1");
            }
        }
    }

    private boolean hasColumn(SQLiteDatabase db, String name) {
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + TABLE_HEALTH_RECORDS + ")", null)) {
            int index = cursor.getColumnIndexOrThrow("name");
            while (cursor.moveToNext()) if (name.equals(cursor.getString(index))) return true;
        }
        return false;
    }

    private boolean validKey(String username, String date) {
        return username != null && !username.trim().isEmpty() && date != null && !date.trim().isEmpty();
    }

    public boolean saveDailyRecord(String username, String date, double intake, double burnt,
                                   double water, int steps, Integer systolic, Integer diastolic) {
        if (!validKey(username, date) || steps < 0 || steps > 1000000) return false;
        ContentValues values = new ContentValues();
        values.put(COLUMN_CALORIES_INTAKE, intake);
        values.put(COLUMN_CALORIES_BURNT, burnt);
        values.put(COLUMN_WATER_INTAKE, water);
        values.put(COLUMN_STEPS, steps);
        if (systolic != null && diastolic != null) {
            values.put(COLUMN_SYSTOLIC, systolic);
            values.put(COLUMN_DIASTOLIC, diastolic);
        }
        return upsert(username, date, values);
    }

    private boolean upsert(String username, String date, ContentValues values) {
        if (!validKey(username, date)) return false;
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            int updated = db.update(TABLE_HEALTH_RECORDS, values,
                    COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?", new String[]{username, date});
            if (updated == 0) {
                values.put(COLUMN_USERNAME, username);
                values.put(COLUMN_RECORD_DATE, date);
                if (!values.containsKey(COLUMN_CALORIES_INTAKE)) values.put(COLUMN_CALORIES_INTAKE, 0);
                if (!values.containsKey(COLUMN_CALORIES_BURNT)) values.put(COLUMN_CALORIES_BURNT, 0);
                if (!values.containsKey(COLUMN_WATER_INTAKE)) values.put(COLUMN_WATER_INTAKE, 0);
                if (!values.containsKey(COLUMN_STEPS)) values.put(COLUMN_STEPS, -1);
                if (db.insert(TABLE_HEALTH_RECORDS, null, values) == -1) return false;
            }
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    // Saves calories and water without overwriting BP or steps.
    public boolean saveRecord(String username, String recordDate, double caloriesIntake, double caloriesBurnt, double waterIntakeLitres) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_CALORIES_INTAKE, caloriesIntake);
        values.put(COLUMN_CALORIES_BURNT, caloriesBurnt);
        values.put(COLUMN_WATER_INTAKE, waterIntakeLitres);
        return upsert(username, recordDate, values);
    }

    public boolean saveRecord(String username, String recordDate, double caloriesIntake, double caloriesBurnt, double waterIntakeLitres, int steps) {
        return saveDailyRecord(username, recordDate, caloriesIntake, caloriesBurnt, waterIntakeLitres, steps, null, null);
    }

    // Saves blood pressure without overwriting other health data.
    public boolean saveBloodPressure(String username, String recordDate, int systolic, int diastolic) {
        if (systolic <= diastolic || diastolic <= 0) return false;
        ContentValues values = new ContentValues();
        values.put(COLUMN_SYSTOLIC, systolic);
        values.put(COLUMN_DIASTOLIC, diastolic);
        return upsert(username, recordDate, values);
    }

    // Returns {systolic, diastolic}, or null if no BP reading exists.
    public int[] getBloodPressure(String username, String recordDate) {
        if (!validKey(username, recordDate)) return null;

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_HEALTH_RECORDS,
                new String[]{COLUMN_SYSTOLIC, COLUMN_DIASTOLIC},
                COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?",
                new String[]{username, recordDate},
                null, null, null
        );

        int[] result = null;

        if (cursor.moveToFirst()) {
            int systolic = cursor.getInt(0);
            int diastolic = cursor.getInt(1);

            if (systolic > 0 && diastolic > 0) {
                result = new int[]{systolic, diastolic};
            }
        }

        cursor.close();

        return result;
    }

    // Saves daily steps without overwriting calories, water or BP.
    public boolean saveStepCount(String username, String recordDate, int steps) {
        if (steps < 0 || steps > 1000000) return false;
        ContentValues values = new ContentValues();
        values.put(COLUMN_STEPS, steps);
        return upsert(username, recordDate, values);
    }

    // Returns saved steps, or null if no record exists for that date.
    public Integer getStepCount(String username, String recordDate) {
        if (!validKey(username, recordDate)) return null;

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_HEALTH_RECORDS,
                new String[]{COLUMN_STEPS},
                COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?",
                new String[]{username, recordDate},
                null, null, null
        );

        Integer steps = null;

        if (cursor.moveToFirst() && !cursor.isNull(0) && cursor.getInt(0) >= 0) {
            steps = cursor.getInt(0);
        }

        cursor.close();

        return steps;
    }

    // Gets the saved calories and water record.
    public double[] getRecord(String username, String recordDate) {
        if (!validKey(username, recordDate)) return null;

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_HEALTH_RECORDS,
                new String[]{
                        COLUMN_CALORIES_INTAKE,
                        COLUMN_CALORIES_BURNT,
                        COLUMN_WATER_INTAKE, COLUMN_STEPS
                },
                COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?",
                new String[]{username, recordDate},
                null, null, null
        );

        double[] record = null;

        if (cursor.moveToFirst()) {
            record = new double[]{
                    cursor.getDouble(0),
                    cursor.getDouble(1),
                    cursor.getDouble(2),
                    cursor.isNull(3) ? -1 : cursor.getInt(3)
            };
        }

        cursor.close();

        return record;
    }
    public java.util.ArrayList<String> getSavedDates(String username) {
        java.util.ArrayList<String> dates = new java.util.ArrayList<>();
        if (username == null || username.trim().isEmpty()) return dates;
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_HEALTH_RECORDS, new String[]{COLUMN_RECORD_DATE},
                COLUMN_USERNAME + " = ?", new String[]{username}, null, null, COLUMN_RECORD_DATE + " DESC")) {
            while (cursor.moveToNext()) dates.add(cursor.getString(0));
        }
        return dates;
    }
}
