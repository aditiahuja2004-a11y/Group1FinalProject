
package com.example.nutrilicious;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class HealthDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "nutrilicious.db";
    private static final int DATABASE_VERSION = 3;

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

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_HEALTH_RECORDS +
                    " ADD COLUMN " + COLUMN_SYSTOLIC +
                    " INTEGER NOT NULL DEFAULT 0");

            db.execSQL("ALTER TABLE " + TABLE_HEALTH_RECORDS +
                    " ADD COLUMN " + COLUMN_DIASTOLIC +
                    " INTEGER NOT NULL DEFAULT 0");
        }

        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_HEALTH_RECORDS +
                    " ADD COLUMN " + COLUMN_STEPS +
                    " INTEGER NOT NULL DEFAULT 0");
        }
    }

    // Saves calories and water without overwriting BP or steps.
    public boolean saveRecord(String username, String recordDate,
                              double caloriesIntake, double caloriesBurnt,
                              double waterIntakeLitres) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_CALORIES_INTAKE, caloriesIntake);
        values.put(COLUMN_CALORIES_BURNT, caloriesBurnt);
        values.put(COLUMN_WATER_INTAKE, waterIntakeLitres);

        int updated = db.update(
                TABLE_HEALTH_RECORDS,
                values,
                COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?",
                new String[]{username, recordDate}
        );

        if (updated == 0) {
            values.put(COLUMN_USERNAME, username);
            values.put(COLUMN_RECORD_DATE, recordDate);
            values.put(COLUMN_SYSTOLIC, 0);
            values.put(COLUMN_DIASTOLIC, 0);
            values.put(COLUMN_STEPS, 0);

            long result = db.insert(TABLE_HEALTH_RECORDS, null, values);
            db.close();
            return result != -1;
        }

        db.close();
        return true;
    }

    // Saves blood pressure without overwriting other health data.
    public boolean saveBloodPressure(String username, String recordDate,
                                     int systolic, int diastolic) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_SYSTOLIC, systolic);
        values.put(COLUMN_DIASTOLIC, diastolic);

        int updated = db.update(
                TABLE_HEALTH_RECORDS,
                values,
                COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?",
                new String[]{username, recordDate}
        );

        if (updated == 0) {
            values.put(COLUMN_USERNAME, username);
            values.put(COLUMN_RECORD_DATE, recordDate);
            values.put(COLUMN_CALORIES_INTAKE, 0);
            values.put(COLUMN_CALORIES_BURNT, 0);
            values.put(COLUMN_WATER_INTAKE, 0);
            values.put(COLUMN_STEPS, 0);

            long result = db.insert(TABLE_HEALTH_RECORDS, null, values);
            db.close();
            return result != -1;
        }

        db.close();
        return true;
    }

    // Returns {systolic, diastolic}, or null if no BP reading exists.
    public int[] getBloodPressure(String username, String recordDate) {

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
        db.close();

        return result;
    }

    // Saves daily steps without overwriting calories, water or BP.
    public boolean saveStepCount(String username, String recordDate, int steps) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_STEPS, steps);

        int updated = db.update(
                TABLE_HEALTH_RECORDS,
                values,
                COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?",
                new String[]{username, recordDate}
        );

        if (updated == 0) {
            values.put(COLUMN_USERNAME, username);
            values.put(COLUMN_RECORD_DATE, recordDate);
            values.put(COLUMN_CALORIES_INTAKE, 0);
            values.put(COLUMN_CALORIES_BURNT, 0);
            values.put(COLUMN_WATER_INTAKE, 0);
            values.put(COLUMN_SYSTOLIC, 0);
            values.put(COLUMN_DIASTOLIC, 0);

            long result = db.insert(TABLE_HEALTH_RECORDS, null, values);
            db.close();
            return result != -1;
        }

        db.close();
        return true;
    }

    // Returns saved steps, or null if no record exists for that date.
    public Integer getStepCount(String username, String recordDate) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_HEALTH_RECORDS,
                new String[]{COLUMN_STEPS},
                COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?",
                new String[]{username, recordDate},
                null, null, null
        );

        Integer steps = null;

        if (cursor.moveToFirst()) {
            steps = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return steps;
    }

    // Gets the saved calories and water record.
    public double[] getRecord(String username, String recordDate) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_HEALTH_RECORDS,
                new String[]{
                        COLUMN_CALORIES_INTAKE,
                        COLUMN_CALORIES_BURNT,
                        COLUMN_WATER_INTAKE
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
                    cursor.getDouble(2)
            };
        }

        cursor.close();
        db.close();

        return record;
    }
}
