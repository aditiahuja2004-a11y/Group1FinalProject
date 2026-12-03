
package com.example.nutrilicious;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import org.json.JSONArray;
import org.json.JSONException;

/**
 * Secure health record storage using AES-256-GCM.
 * Supports calories, water, blood pressure and steps.
 */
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
    public static final String COLUMN_STEPS = "steps";

    private static final String PAYLOAD = "encrypted_measurements";

    private static final String CREATE_TABLE =
            "CREATE TABLE health_records (" +
            "record_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "username TEXT NOT NULL, " +
            "record_date TEXT NOT NULL, " +
            "encrypted_measurements TEXT NOT NULL, " +
            "UNIQUE(username, record_date))";

    public HealthDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        try (Cursor cursor = db.rawQuery(
                "PRAGMA secure_delete=ON", null)) {
            cursor.moveToFirst();
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        if (oldVersion >= 4 || newVersion != 4) {
            throw new IllegalStateException(
                    "Unsupported health database migration");
        }

        db.execSQL("ALTER TABLE health_records " +
                "RENAME TO health_records_legacy");

        onCreate(db);

        try (Cursor c = db.query(
                "health_records_legacy",
                null, null, null, null, null, null)) {

            while (c.moveToNext()) {

                String user = c.getString(
                        c.getColumnIndexOrThrow(COLUMN_USERNAME));

                String date = c.getString(
                        c.getColumnIndexOrThrow(COLUMN_RECORD_DATE));

                double[] data;

                int encryptedIndex = c.getColumnIndex(PAYLOAD);

                if (encryptedIndex >= 0) {
                    data = decode(
                            c.getString(encryptedIndex), user, date);
                } else {
                    data = new double[]{
                            readNumber(c, COLUMN_CALORIES_INTAKE),
                            readNumber(c, COLUMN_CALORIES_BURNT),
                            readNumber(c, COLUMN_WATER_INTAKE),
                            readNumber(c, COLUMN_SYSTOLIC),
                            readNumber(c, COLUMN_DIASTOLIC),
                            readNumber(c, COLUMN_STEPS)
                    };
                }

                ContentValues values = values(user, date, data);

                values.put(COLUMN_RECORD_ID, c.getLong(
                        c.getColumnIndexOrThrow(COLUMN_RECORD_ID)));

                db.insertOrThrow(TABLE_HEALTH_RECORDS, null, values);
            }
        }

        db.execSQL("DROP TABLE health_records_legacy");
    }

    private static double readNumber(Cursor cursor, String column) {
        int index = cursor.getColumnIndex(column);
        return index >= 0 ? cursor.getDouble(index) : 0;
    }

    private static String context(String user, String date) {
        return "health:" + user.length() + ":" + user + ":" + date;
    }

    private static ContentValues values(
            String user, String date, double[] data) {

        try {
            JSONArray measurements = new JSONArray();

            for (double value : data) {
                measurements.put(value);
            }

            ContentValues values = new ContentValues();
            values.put(COLUMN_USERNAME, user);
            values.put(COLUMN_RECORD_DATE, date);

            values.put(PAYLOAD, SecureData.encrypt(
                    measurements.toString(), context(user, date)));

            return values;

        } catch (JSONException e) {
            throw new IllegalArgumentException(
                    "Invalid health measurement", e);
        }
    }

    private static double[] decode(
            String encrypted, String user, String date) {

        try {
            JSONArray array = new JSONArray(
                    SecureData.decrypt(encrypted, context(user, date)));

            if (array.length() != 3 && array.length() != 6) {
                throw new IllegalStateException(
                        "Invalid health record length");
            }

            double[] data = new double[6];

            for (int i = 0; i < array.length(); i++) {
                data[i] = array.getDouble(i);
            }

            return data;

        } catch (JSONException e) {
            throw new IllegalStateException(
                    "Invalid health record", e);
        }
    }

    private double[] readRecord(
            SQLiteDatabase db, String username, String date) {

        try (Cursor cursor = db.query(
                TABLE_HEALTH_RECORDS,
                new String[]{PAYLOAD},
                COLUMN_USERNAME + " = ? AND " +
                        COLUMN_RECORD_DATE + " = ?",
                new String[]{username, date},
                null, null, null)) {

            if (!cursor.moveToFirst()) {
                return null;
            }

            return decode(cursor.getString(0), username, date);
        }
    }

    private boolean updateMeasurements(
            String username, String date,
            int offset, double... measurements) {

        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {
            double[] data = readRecord(db, username, date);

            if (data == null) {
                data = new double[6];
            }

            System.arraycopy(measurements, 0, data,
                    offset, measurements.length);

            ContentValues values = values(username, date, data);

            int updated = db.update(
                    TABLE_HEALTH_RECORDS,
                    values,
                    COLUMN_USERNAME + " = ? AND " +
                            COLUMN_RECORD_DATE + " = ?",
                    new String[]{username, date});

            if (updated == 0) {
                db.insertOrThrow(
                        TABLE_HEALTH_RECORDS, null, values);
            }

            db.setTransactionSuccessful();
            return true;

        } catch (RuntimeException e) {
            return false;

        } finally {
            db.endTransaction();
        }
    }

    // Save calories and water without overwriting BP or steps.
    public boolean saveRecord(
            String username, String recordDate,
            double caloriesIntake, double caloriesBurnt,
            double waterIntakeLitres) {

        return updateMeasurements(
                username, recordDate, 0,
                caloriesIntake, caloriesBurnt, waterIntakeLitres);
    }

    // Save blood pressure without overwriting other measurements.
    public boolean saveBloodPressure(
            String username, String recordDate,
            int systolic, int diastolic) {

        return updateMeasurements(
                username, recordDate, 3, systolic, diastolic);
    }

    // Retrieve blood pressure.
    public int[] getBloodPressure(
            String username, String recordDate) {

        double[] data = readRecord(
                getReadableDatabase(), username, recordDate);

        if (data == null || data[3] <= 0 || data[4] <= 0) {
            return null;
        }

        return new int[]{(int) data[3], (int) data[4]};
    }

    // Save steps without overwriting other measurements.
    public boolean saveStepCount(
            String username, String recordDate, int steps) {

        return updateMeasurements(
                username, recordDate, 5, steps);
    }

    // Retrieve step count.
    public Integer getStepCount(
            String username, String recordDate) {

        double[] data = readRecord(
                getReadableDatabase(), username, recordDate);

        return data == null ? null : (int) data[5];
    }

    // Retrieve calories and water.
    public double[] getRecord(
            String username, String recordDate) {

        double[] data = readRecord(
                getReadableDatabase(), username, recordDate);

        return data == null ? null :
                new double[]{data[0], data[1], data[2]};
    }
}
