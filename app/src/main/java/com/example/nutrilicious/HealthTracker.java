
package com.example.nutrilicious;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class HealthTracker extends AppCompatActivity {

    private static final String PREFS_NAME = "MyPrefs";
    private static final double WATER_IDEAL_LITRES = 3.5;

    private EditText inputCaloriesIntake;
    private EditText inputCaloriesBurnt;
    private EditText inputSystolic;
    private EditText inputDiastolic;
    private EditText inputStepCount;

    private Spinner inputWaterIntakeSpinner;

    private TextView outputFeedback;
    private TextView outputBalance;
    private TextView textSelectedDate;

    private Button buttonSave;
    private View cardSuggestions;
    private Button buttonRecipes;

    private HealthDatabaseHelper dbHelper;
    private Calendar selectedDate;
    private String currentUsername;

    private final SimpleDateFormat dbDateFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private final SimpleDateFormat displayDateFormat =
            new SimpleDateFormat("EEE, dd MMM yyyy", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_healthtracker);

        inputCaloriesIntake = findViewById(R.id.input_calories_intake);
        inputCaloriesBurnt = findViewById(R.id.input_calories_burnt);

        inputSystolic = findViewById(R.id.input_systolic);
        inputDiastolic = findViewById(R.id.input_diastolic);

        inputStepCount = findViewById(R.id.input_step_count);

        inputWaterIntakeSpinner =
                findViewById(R.id.input_water_intake_spinner);

        Button buttonSubmit = findViewById(R.id.button_submit);

        outputFeedback = findViewById(R.id.output_feedback);
        outputBalance = findViewById(R.id.output_balance);
        textSelectedDate = findViewById(R.id.text_selected_date);

        Button buttonSelectDate =
                findViewById(R.id.button_select_date);

        buttonSave = findViewById(R.id.button_save);
        cardSuggestions = findViewById(R.id.card_suggestions);
        buttonRecipes = findViewById(R.id.button_recipes);

        buttonRecipes.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HealthTracker.this,
                    HomePage.class
            );
            startActivity(intent);
        });

        dbHelper = new HealthDatabaseHelper(this);
        currentUsername = getSignedInUsername();

        selectedDate = Calendar.getInstance();
        updateDateLabel();

        // Set up water intake options
        String[] waterOptions = {
                "Select Water Intake",
                "0 litre",
                "0.5 litres",
                "1 litre",
                "1.5 litres",
                "2 litres",
                "2.5 litres",
                "3 litres",
                "3.5 litres (ideal)",
                "4 litres",
                "4.5 litres"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                waterOptions
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        inputWaterIntakeSpinner.setAdapter(adapter);

        // Load saved records for selected date
        loadRecordForSelectedDate();

        // Date selection
        buttonSelectDate.setOnClickListener(v -> {

            DatePickerDialog dialog = new DatePickerDialog(
                    HealthTracker.this,

                    (view, year, month, dayOfMonth) -> {

                        selectedDate.set(
                                year,
                                month,
                                dayOfMonth
                        );

                        updateDateLabel();
                        loadRecordForSelectedDate();
                    },

                    selectedDate.get(Calendar.YEAR),
                    selectedDate.get(Calendar.MONTH),
                    selectedDate.get(Calendar.DAY_OF_MONTH)
            );

            dialog.show();
        });

        // Check button
        buttonSubmit.setOnClickListener(v -> {

            Double caloriesIntake = parseCalories(
                    inputCaloriesIntake,
                    "Calories consumed"
            );

            Double caloriesBurnt = parseCalories(
                    inputCaloriesBurnt,
                    "Calories burned"
            );

            if (caloriesIntake == null || caloriesBurnt == null) {

                Toast.makeText(
                        HealthTracker.this,
                        "Please fix the highlighted fields.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String waterIntakeStr =
                    inputWaterIntakeSpinner.getSelectedItem().toString();

            if (waterIntakeStr.equals("Select Water Intake")) {

                Toast.makeText(
                        HealthTracker.this,
                        "Please select Water Intake",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            double waterIntake =
                    parseWaterIntake(waterIntakeStr);

            showBalance(caloriesIntake, caloriesBurnt);

            showFeedback(
                    caloriesIntake,
                    caloriesBurnt,
                    waterIntakeStr,
                    waterIntake
            );

            buttonSave.setVisibility(View.VISIBLE);
        });

        // Save button
        buttonSave.setOnClickListener(v -> {

            Double caloriesIntake = parseCalories(
                    inputCaloriesIntake,
                    "Calories consumed"
            );

            Double caloriesBurnt = parseCalories(
                    inputCaloriesBurnt,
                    "Calories burned"
            );

            if (caloriesIntake == null || caloriesBurnt == null) {

                Toast.makeText(
                        HealthTracker.this,
                        "Please fix the highlighted fields before saving.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String waterIntakeStr =
                    inputWaterIntakeSpinner.getSelectedItem().toString();

            if (waterIntakeStr.equals("Select Water Intake")) {

                Toast.makeText(
                        HealthTracker.this,
                        "Please select Water Intake",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            double waterIntake =
                    parseWaterIntake(waterIntakeStr);

            // Validate blood pressure
            Integer systolic = parseBloodPressure(
                    inputSystolic,
                    "Systolic pressure",
                    50,
                    300
            );

            Integer diastolic = parseBloodPressure(
                    inputDiastolic,
                    "Diastolic pressure",
                    30,
                    200
            );

            if (systolic == null || diastolic == null) {

                Toast.makeText(
                        HealthTracker.this,
                        "Please enter valid blood pressure readings.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (systolic <= diastolic) {

                inputDiastolic.setError(
                        "Diastolic pressure must be lower than systolic pressure"
                );

                return;
            }

            // Validate step count
            Integer steps = parseStepCount();

            if (steps == null) {

                Toast.makeText(
                        HealthTracker.this,
                        "Please enter a valid step count.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String recordDate =
                    dbDateFormat.format(selectedDate.getTime());

            // Save calories and water
            boolean saved = dbHelper.saveRecord(
                    currentUsername,
                    recordDate,
                    caloriesIntake,
                    caloriesBurnt,
                    waterIntake
            );

            // Save blood pressure
            boolean bpSaved = dbHelper.saveBloodPressure(
                    currentUsername,
                    recordDate,
                    systolic,
                    diastolic
            );

            // Save daily steps
            boolean stepsSaved = dbHelper.saveStepCount(
                    currentUsername,
                    recordDate,
                    steps
            );

            if (saved && bpSaved && stepsSaved) {

                showBalance(caloriesIntake, caloriesBurnt);

                Toast.makeText(
                        HealthTracker.this,
                        "Health records, BP and steps saved for "
                                + displayDateFormat.format(selectedDate.getTime()),
                        Toast.LENGTH_LONG
                ).show();

            } else {

                Toast.makeText(
                        HealthTracker.this,
                        "Save failed. Please try again.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    // Validate calories
    private Double parseCalories(EditText field, String label) {

        String text = field.getText().toString().trim();

        if (text.isEmpty()) {
            field.setError(label + " is required");
            return null;
        }

        double value;

        try {
            value = Double.parseDouble(text);

        } catch (NumberFormatException e) {

            field.setError("Enter a valid number");
            return null;
        }

        if (value < 0) {

            field.setError(label + " cannot be negative");
            return null;
        }

        field.setError(null);
        return value;
    }

    // Validate blood pressure
    private Integer parseBloodPressure(
            EditText field,
            String label,
            int minimum,
            int maximum) {

        String text = field.getText().toString().trim();

        if (text.isEmpty()) {

            field.setError(label + " is required");
            return null;
        }

        int value;

        try {
            value = Integer.parseInt(text);

        } catch (NumberFormatException e) {

            field.setError("Enter a valid whole number");
            return null;
        }

        if (value < minimum || value > maximum) {

            field.setError(
                    "Enter a value between "
                            + minimum + " and " + maximum
            );

            return null;
        }

        field.setError(null);
        return value;
    }

    // Validate daily step count
    private Integer parseStepCount() {

        String text = inputStepCount.getText().toString().trim();

        if (text.isEmpty()) {
            inputStepCount.setError("Step count is required");
            return null;
        }

        int steps;

        try {
            steps = Integer.parseInt(text);

        } catch (NumberFormatException e) {

            inputStepCount.setError("Enter a valid whole number");
            return null;
        }

        if (steps < 0 || steps > 1000000) {

            inputStepCount.setError(
                    "Enter a step count between 0 and 1000000"
            );

            return null;
        }

        inputStepCount.setError(null);
        return steps;
    }

    // Convert water selection into litres
    private double parseWaterIntake(String waterIntakeStr) {

        if (waterIntakeStr.equals("0 litre")
                || waterIntakeStr.equals("Select Water Intake")) {

            return 0;
        }

        return Double.parseDouble(
                waterIntakeStr.split(" ")[0]
        );
    }

    // Display calorie balance
    private void showBalance(
            double caloriesIntake,
            double caloriesBurnt) {

        double balance = caloriesIntake - caloriesBurnt;

        outputBalance.setText(
                "Calorie Balance: "
                        + formatNumber(balance)
                        + " kcal"
        );

        outputBalance.setVisibility(View.VISIBLE);
    }

    // Display suggestions
    private void showFeedback(
            double caloriesIntake,
            double caloriesBurnt,
            String waterIntakeStr,
            double waterIntake) {

        StringBuilder feedback = new StringBuilder();

        // Water suggestion
        if (waterIntake <= 0) {

            feedback.append(
                    "💧 Water: You haven't had any water yet. "
                            + "Aim for about 3.5 litres through the day "
                            + "to keep your body running well."
            );

        } else if (waterIntake < WATER_IDEAL_LITRES) {

            feedback.append("💧 Water: Drink ")
                    .append(String.format(
                            Locale.US,
                            "%.1f",
                            WATER_IDEAL_LITRES - waterIntake
                    ))
                    .append(" litres more to reach your 3.5 litre daily goal. ")
                    .append("Tip: keep a bottle with you and sip regularly.");

        } else {

            feedback.append(
                    "💧 Water: Great job — you've reached your water goal!"
            );
        }

        feedback.append("\n\n");

        // Calorie suggestion
        double netCalories = caloriesIntake - caloriesBurnt;

        if (netCalories < 0) {

            feedback.append("🔥 Calories: You're ")
                    .append((int) Math.abs(netCalories))
                    .append(" kcal under what you burned. ")
                    .append("A balanced snack or meal of around ")
                    .append((int) Math.abs(netCalories))
                    .append(" kcal would even it out — browse our recipe ideas below.");

        } else if (netCalories > 500) {

            feedback.append("🔥 Calories: You're ")
                    .append((int) netCalories)
                    .append(" kcal over today. ")
                    .append("A brisk 30-minute walk burns roughly 120–150 kcal, "
                            + "and lighter meals tomorrow will help balance it.");

        } else if (netCalories > 200) {

            feedback.append("🔥 Calories: Slightly over by ")
                    .append((int) netCalories)
                    .append(" kcal. ")
                    .append("A short walk or some light exercise today can balance it.");

        } else {

            feedback.append(
                    "✅ Calories: Nicely balanced — great job!"
            );
        }

        outputFeedback.setText(feedback.toString());

        cardSuggestions.setVisibility(View.VISIBLE);
        buttonRecipes.setVisibility(View.VISIBLE);
    }

    // Load saved records for selected date
    private void loadRecordForSelectedDate() {

        String recordDate =
                dbDateFormat.format(selectedDate.getTime());

        double[] record = dbHelper.getRecord(
                currentUsername,
                recordDate
        );

        if (record != null) {

            inputCaloriesIntake.setText(
                    formatNumber(record[0])
            );

            inputCaloriesBurnt.setText(
                    formatNumber(record[1])
            );

            selectWaterOption(record[2]);

            showBalance(record[0], record[1]);

            buttonSave.setVisibility(View.VISIBLE);

        } else {

            inputCaloriesIntake.setText("");
            inputCaloriesBurnt.setText("");

            inputWaterIntakeSpinner.setSelection(0);

            outputBalance.setVisibility(View.GONE);
            outputFeedback.setText("");

            cardSuggestions.setVisibility(View.GONE);
            buttonRecipes.setVisibility(View.GONE);

            buttonSave.setVisibility(View.GONE);
        }

        // Load saved blood pressure independently
        int[] bpRecord = dbHelper.getBloodPressure(
                currentUsername,
                recordDate
        );

        if (bpRecord != null) {

            inputSystolic.setText(
                    String.valueOf(bpRecord[0])
            );

            inputDiastolic.setText(
                    String.valueOf(bpRecord[1])
            );

            buttonSave.setVisibility(View.VISIBLE);

        } else {

            inputSystolic.setText("");
            inputDiastolic.setText("");
        }

        // Load saved step count independently
        Integer savedSteps = dbHelper.getStepCount(
                currentUsername,
                recordDate
        );

        if (savedSteps != null) {

            inputStepCount.setText(
                    String.valueOf(savedSteps)
            );

            buttonSave.setVisibility(View.VISIBLE);

        } else {

            inputStepCount.setText("");
        }
    }

    // Select saved water option
    private void selectWaterOption(double litres) {

        for (int i = 0;
             i < inputWaterIntakeSpinner.getCount();
             i++) {

            String option = inputWaterIntakeSpinner
                    .getItemAtPosition(i)
                    .toString();

            if (parseWaterIntake(option) == litres
                    && !option.equals("Select Water Intake")) {

                inputWaterIntakeSpinner.setSelection(i);
                return;
            }
        }

        inputWaterIntakeSpinner.setSelection(0);
    }

    // Update selected date label
    private void updateDateLabel() {

        textSelectedDate.setText(
                "Date: "
                        + displayDateFormat.format(selectedDate.getTime())
        );
    }

    // Get signed-in username
    private String getSignedInUsername() {

        SharedPreferences prefs = getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        String username = prefs.getString("username", null);

        if (username == null || username.isEmpty()) {

            username = prefs.getString("name", "User");
        }

        return username;
    }

    // Format numbers
    private String formatNumber(double value) {

        if (value == Math.floor(value)) {

            return String.valueOf((long) value);
        }

        return String.format(
                Locale.US,
                "%.1f",
                value
        );
    }
}
