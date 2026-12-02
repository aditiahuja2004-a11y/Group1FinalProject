package com.example.nutrilicious;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Local SQLite storage for daily health records (calories + water).
 *
 * Matches the HEALTH_RECORDS table in docs/Nutrilicious_Database_Diagram.md.
 * One entry per user per date: saving again for the same date updates the entry.
 */
public class HealthDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "nutrilicious.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_HEALTH_RECORDS = "health_records";
    public static final String COLUMN_RECORD_ID = "record_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_RECORD_DATE = "record_date";
    public static final String COLUMN_CALORIES_INTAKE = "calories_intake";
    public static final String COLUMN_CALORIES_BURNT = "calories_burnt";
    public static final String COLUMN_WATER_INTAKE = "water_intake_litres";

    public static final String COLUMN_STEPS = "step_count";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_HEALTH_RECORDS + " (" +
                    COLUMN_RECORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USERNAME + " TEXT NOT NULL, " +
                    COLUMN_RECORD_DATE + " TEXT NOT NULL, " +
                    COLUMN_CALORIES_INTAKE + " REAL NOT NULL, " +
                    COLUMN_CALORIES_BURNT + " REAL NOT NULL, " +
                    COLUMN_WATER_INTAKE + " REAL NOT NULL, " +
                    COLUMN_STEPS + " INTEGER, " +
                    "UNIQUE(" + COLUMN_USERNAME + ", " + COLUMN_RECORD_DATE + ")" +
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
                    " ADD COLUMN " + COLUMN_STEPS + " INTEGER");
        }
    }

    /**
     * Saves one day's record for a user. If a record already exists for the
     * same user and date, it is updated instead of duplicated.
     *
     * @return true if the record was stored, false if saving failed
     */
    public boolean saveRecord(String username, String recordDate,
                              double caloriesIntake, double caloriesBurnt,
                              double waterIntakeLitres, int steps) {
        if (username == null || username.trim().isEmpty() || steps < 0) return false;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_RECORD_DATE, recordDate);
        values.put(COLUMN_CALORIES_INTAKE, caloriesIntake);
        values.put(COLUMN_CALORIES_BURNT, caloriesBurnt);
        values.put(COLUMN_WATER_INTAKE, waterIntakeLitres);
        values.put(COLUMN_STEPS, steps);

        long rowId = db.insertWithOnConflict(TABLE_HEALTH_RECORDS, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return rowId != -1;
    }

    public java.util.ArrayList<String> getSavedDates(String username) {
        java.util.ArrayList<String> dates = new java.util.ArrayList<>();
        if (username == null || username.trim().isEmpty()) return dates;
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_HEALTH_RECORDS,
                new String[]{COLUMN_RECORD_DATE}, COLUMN_USERNAME + " = ?",
                new String[]{username}, null, null, COLUMN_RECORD_DATE + " DESC")) {
            while (cursor.moveToNext()) dates.add(cursor.getString(0));
        } finally {
            db.close();
        }
        return dates;
    }

    /**
     * Returns the saved record for a user and date, or null if there is none.
     *
     * @return double array {caloriesIntake, caloriesBurnt, waterIntakeLitres, steps (-1 if not recorded)}, or null
     */
    public double[] getRecord(String username, String recordDate) {
        if (username == null || username.trim().isEmpty()) return null;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_HEALTH_RECORDS,
                new String[]{COLUMN_CALORIES_INTAKE, COLUMN_CALORIES_BURNT, COLUMN_WATER_INTAKE, COLUMN_STEPS},
                COLUMN_USERNAME + " = ? AND " + COLUMN_RECORD_DATE + " = ?",
                new String[]{username, recordDate},
                null, null, null);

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
        db.close();
        return record;
    }
}
