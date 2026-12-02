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

    private EditText inputSteps;
    private TextView recordStatus;
    private EditText inputCaloriesIntake;
    private EditText inputCaloriesBurnt;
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

        inputSteps = findViewById(R.id.input_steps);
        recordStatus = findViewById(R.id.record_status);
        inputCaloriesIntake = findViewById(R.id.input_calories_intake);
        inputCaloriesBurnt = findViewById(R.id.input_calories_burnt);
        inputWaterIntakeSpinner = findViewById(R.id.input_water_intake_spinner);
        Button buttonSubmit = findViewById(R.id.button_submit);
        outputFeedback = findViewById(R.id.output_feedback);
        outputBalance = findViewById(R.id.output_balance);
        textSelectedDate = findViewById(R.id.text_selected_date);
        Button buttonSelectDate = findViewById(R.id.button_select_date);
        buttonSave = findViewById(R.id.button_save);
        cardSuggestions = findViewById(R.id.card_suggestions);
        buttonRecipes = findViewById(R.id.button_recipes);

        buttonRecipes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HealthTracker.this, HomePage.class);
                startActivity(intent);
            }
        });

        dbHelper = new HealthDatabaseHelper(this);
        currentUsername = getSignedInUsername();
        if (currentUsername == null || currentUsername.trim().isEmpty()) {
            Toast.makeText(this, "Please sign in to access health records", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        selectedDate = Calendar.getInstance();
        updateDateLabel();

        // Set up Spinner with options
        String[] waterOptions = {
                "Select Water Intake", "0 litre", "0.5 litres", "1 litre", "1.5 litres",
                "2 litres", "2.5 litres", "3 litres", "3.5 litres (ideal)",
                "4 litres", "4.5 litres"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, waterOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        inputWaterIntakeSpinner.setAdapter(adapter);

        findViewById(R.id.button_saved_dates).setOnClickListener(v -> showSavedDates(false));
        findViewById(R.id.button_compare_dates).setOnClickListener(v -> showSavedDates(true));

        // If today already has a saved entry, show it
        loadRecordForSelectedDate();

        buttonSelectDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerDialog dialog = new DatePickerDialog(
                        HealthTracker.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(android.widget.DatePicker view,
                                                  int year, int month, int dayOfMonth) {
                                selectedDate.set(year, month, dayOfMonth);
                                updateDateLabel();
                                loadRecordForSelectedDate();
                            }
                        },
                        selectedDate.get(Calendar.YEAR),
                        selectedDate.get(Calendar.MONTH),
                        selectedDate.get(Calendar.DAY_OF_MONTH));
                dialog.show();
            }
        });

        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Double caloriesIntake = parseCalories(inputCaloriesIntake, "Calories consumed");
                Double caloriesBurnt = parseCalories(inputCaloriesBurnt, "Calories burned");
                if (caloriesIntake == null || caloriesBurnt == null) {
                    Toast.makeText(HealthTracker.this,
                            "Please fix the highlighted fields.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                String waterIntakeStr = inputWaterIntakeSpinner.getSelectedItem().toString();
                if (waterIntakeStr.equals("Select Water Intake")) {
                    Toast.makeText(HealthTracker.this, "Please select Water Intake", Toast.LENGTH_SHORT).show();
                    return;
                }
                double waterIntake = parseWaterIntake(waterIntakeStr);

                if (parseSteps() == null) return;
                showBalance(caloriesIntake, caloriesBurnt);
                showFeedback(caloriesIntake, caloriesBurnt, waterIntakeStr, waterIntake);

                // Show the Save button
                buttonSave.setVisibility(View.VISIBLE);
            }
        });

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Double caloriesIntake = parseCalories(inputCaloriesIntake, "Calories consumed");
                Double caloriesBurnt = parseCalories(inputCaloriesBurnt, "Calories burned");
                if (caloriesIntake == null || caloriesBurnt == null) {
                    Toast.makeText(HealthTracker.this,
                            "Please fix the highlighted fields before saving.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                String waterIntakeStr = inputWaterIntakeSpinner.getSelectedItem().toString();
                if (waterIntakeStr.equals("Select Water Intake")) {
                    Toast.makeText(HealthTracker.this, "Please select Water Intake", Toast.LENGTH_SHORT).show();
                    return;
                }
                double waterIntake = parseWaterIntake(waterIntakeStr);

                Integer steps = parseSteps();
                if (steps == null) return;

                boolean saved = dbHelper.saveRecord(
                        currentUsername,
                        dbDateFormat.format(selectedDate.getTime()),
                        caloriesIntake,
                        caloriesBurnt,
                        waterIntake, steps);

                if (saved) {
                    recordStatus.setText("Saved record for this date");
                    showBalance(caloriesIntake, caloriesBurnt);
                    Toast.makeText(HealthTracker.this,
                            "Saved for " + displayDateFormat.format(selectedDate.getTime()),
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(HealthTracker.this,
                            "Save failed. Please try again.",
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Reads and validates a calorie field.
     *
     * @return the value if it is a zero or positive number, otherwise null
     *         (and an error is shown on the field)
     */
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
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            field.setError(label + " cannot be negative");
            return null;
        }
        field.setError(null);
        return value;
    }

    private double parseWaterIntake(String waterIntakeStr) {
        if (waterIntakeStr.equals("0 litre") || waterIntakeStr.equals("Select Water Intake")) {
            return 0;
        }
        return Double.parseDouble(waterIntakeStr.split(" ")[0]);
    }

    private void showBalance(double caloriesIntake, double caloriesBurnt) {
        double balance = caloriesIntake - caloriesBurnt;
        outputBalance.setText("Calorie Balance: " + formatNumber(balance) + " kcal");
        outputBalance.setVisibility(View.VISIBLE);
    }

    private void showFeedback(double caloriesIntake, double caloriesBurnt,
                              String waterIntakeStr, double waterIntake) {
        StringBuilder feedback = new StringBuilder();

        // Water suggestion
        if (waterIntake <= 0) {
            feedback.append("💧 Water: You haven't had any water yet. ")
                    .append("Aim for about 3.5 litres through the day to keep your body running well.");
        } else if (waterIntake < WATER_IDEAL_LITRES) {
            feedback.append("💧 Water: Drink ")
                    .append(String.format(Locale.US, "%.1f", (WATER_IDEAL_LITRES - waterIntake)))
                    .append(" litres more to reach your 3.5 litre daily goal. ")
                    .append("Tip: keep a bottle with you and sip regularly.");
        } else {
            feedback.append("💧 Water: Great job — you've reached your water goal!");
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
                    .append("A brisk 30-minute walk burns roughly 120–150 kcal, and lighter meals tomorrow will help balance it.");
        } else if (netCalories > 200) {
            feedback.append("🔥 Calories: Slightly over by ")
                    .append((int) netCalories)
                    .append(" kcal. ")
                    .append("A short walk or some light exercise today can balance it.");
        } else {
            feedback.append("✅ Calories: Nicely balanced — great job!");
        }

        outputFeedback.setText(feedback.toString());
        cardSuggestions.setVisibility(View.VISIBLE);
        buttonRecipes.setVisibility(View.VISIBLE);
    }

    /**
     * Loads the saved entry for the selected date (if any) into the fields,
     * so the user can see or update what was recorded for that day.
     */
    private void loadRecordForSelectedDate() {
        double[] record = dbHelper.getRecord(
                currentUsername, dbDateFormat.format(selectedDate.getTime()));
        outputFeedback.setText("");
        cardSuggestions.setVisibility(View.GONE);
        buttonRecipes.setVisibility(View.GONE);
        inputSteps.setError(null);
        inputCaloriesIntake.setError(null);
        inputCaloriesBurnt.setError(null);
        if (record != null) {
            recordStatus.setText("Saved record for this date");
            inputSteps.setText(record[3] < 0 ? "" : String.valueOf((int) record[3]));
            inputCaloriesIntake.setText(formatNumber(record[0]));
            inputCaloriesBurnt.setText(formatNumber(record[1]));
            selectWaterOption(record[2]);
            showBalance(record[0], record[1]);
            buttonSave.setVisibility(View.VISIBLE);
        } else {
            recordStatus.setText("No saved record for this date");
            inputSteps.setText("");
            inputCaloriesIntake.setText("");
            inputCaloriesBurnt.setText("");
            inputWaterIntakeSpinner.setSelection(0);
            outputBalance.setVisibility(View.GONE);
            outputFeedback.setText("");
            cardSuggestions.setVisibility(View.GONE);
            buttonRecipes.setVisibility(View.GONE);
            buttonSave.setVisibility(View.GONE);
        }
    }

    private Integer parseSteps() {
        try {
            int steps = Integer.parseInt(inputSteps.getText().toString().trim());
            if (steps >= 0) {
                inputSteps.setError(null);
                return steps;
            }
        } catch (NumberFormatException ignored) { }
        inputSteps.setError("Enter a whole number of steps (0 or more)");
        return null;
    }

    private void showSavedDates(boolean compare) {
        java.util.ArrayList<String> dates = dbHelper.getSavedDates(currentUsername);
        String selected = dbDateFormat.format(selectedDate.getTime());
        if (compare) {
            if (dbHelper.getRecord(currentUsername, selected) == null) {
                Toast.makeText(this, "Select a saved date first", Toast.LENGTH_SHORT).show();
                return;
            }
            dates.remove(selected);
        }
        if (dates.isEmpty()) {
            Toast.makeText(this, compare ? "No other saved dates" : "No saved records yet",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(compare ? "Compare with saved date" : "Choose a saved date")
                .setItems(dates.toArray(new String[0]), (dialog, which) -> {
                    String date = dates.get(which);
                    if (compare) {
                        showComparison(selected, date);
                    } else {
                        String[] parts = date.split("-");
                        selectedDate.set(Integer.parseInt(parts[0]),
                                Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
                        updateDateLabel();
                        loadRecordForSelectedDate();
                    }
                }).show();
    }

    private void showComparison(String firstDate, String secondDate) {
        double[] first = dbHelper.getRecord(currentUsername, firstDate);
        double[] second = dbHelper.getRecord(currentUsername, secondDate);
        if (first == null || second == null) return;
        String[] labels = {"Calories consumed (kcal)", "Calories burned (kcal)",
                "Water (L)", "Steps"};
        StringBuilder result = new StringBuilder(firstDate + " → " + secondDate);
        for (int i = 0; i < labels.length; i++) {
            result.append("\n\n").append(labels[i]).append(": ");
            if (i == 3 && (first[i] < 0 || second[i] < 0)) {
                result.append("Not recorded for one or both dates");
            } else {
                double difference = second[i] - first[i];
                result.append(formatNumber(first[i])).append(" → ")
                        .append(formatNumber(second[i])).append(" (change: ")
                        .append(difference > 0 ? "+" : "")
                        .append(formatNumber(difference)).append(")");
            }
        }
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Saved record comparison")
                .setMessage(result.toString()).setPositiveButton("Close", null).show();
    }

    private void selectWaterOption(double litres) {
        for (int i = 0; i < inputWaterIntakeSpinner.getCount(); i++) {
            String option = inputWaterIntakeSpinner.getItemAtPosition(i).toString();
            if (parseWaterIntake(option) == litres && !option.equals("Select Water Intake")) {
                inputWaterIntakeSpinner.setSelection(i);
                return;
            }
        }
        inputWaterIntakeSpinner.setSelection(0);
    }

    private void updateDateLabel() {
        textSelectedDate.setText("Date: " + displayDateFormat.format(selectedDate.getTime()));
    }

    private String getSignedInUsername() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString("username", null);
    }

    private String formatNumber(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.US, "%.1f", value);
    }
}
