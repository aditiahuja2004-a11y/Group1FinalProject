package com.example.nutrilicious;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Date;

public class HealthTracker extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_healthtracker);
        Intent intent2=getIntent();

        EditText inputCaloriesIntake = findViewById(R.id.input_calories_intake);
        EditText inputCaloriesBurnt = findViewById(R.id.input_calories_burnt);
        Spinner inputWaterIntakeSpinner = findViewById(R.id.input_water_intake_spinner);
        Button buttonSubmit = findViewById(R.id.button_submit);
        TextView outputFeedback = findViewById(R.id.output_feedback);
        Button buttonSave = findViewById(R.id.button_save);

        // Set up Spinner with options
        String[] waterOptions = {
                "Select Water Intake", "0 litre", "0.5 litres", "1 litre", "1.5 litres",
                "2 litres", "2.5 litres", "3 litres", "3.5 litres (ideal)",
                "4 litres", "4.5 litres"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, waterOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        inputWaterIntakeSpinner.setAdapter(adapter);

        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get input values
                String caloriesIntakeStr = inputCaloriesIntake.getText().toString();
                String caloriesBurntStr = inputCaloriesBurnt.getText().toString();
                String waterIntakeStr = inputWaterIntakeSpinner.getSelectedItem().toString();

                // Check if fields are empty
                if (caloriesIntakeStr.isEmpty() || caloriesBurntStr.isEmpty()) {
                    outputFeedback.setText("Please fill all fields.");
                    return;
                }

                // Parse inputs to numbers
                double caloriesIntake = Double.parseDouble(caloriesIntakeStr);
                double caloriesBurnt = Double.parseDouble(caloriesBurntStr);

                if (waterIntakeStr.equals("Select Water Intake")) {
                    Toast.makeText(HealthTracker.this, "Please select Water Intake", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Logic to provide feedback
                String feedback = "";
                if (waterIntakeStr.equals("0 litre")) {
                    feedback += "You should drink enough water to ensure proper functioning of your body. ";
                }

                // Parse water intake
                double waterIntake = 0;
                if (!waterIntakeStr.equals("0 litre") && !waterIntakeStr.equals("Select Water Intake")) {
                    waterIntake = Double.parseDouble(waterIntakeStr.split(" ")[0]);
                }

                double waterIdealAmount = 3.5;
                if (waterIntake < waterIdealAmount) {
                    feedback += "You need to drink " + String.format("%.1f", (waterIdealAmount - waterIntake)) + " litres more water to reach the daily ideal amount. ";
                } else {
                    feedback += "You have met your water intake goal. Well done! ";
                }

                double netCalories = caloriesIntake - caloriesBurnt;
                if (netCalories < 0) {
                    feedback += "You have consumed significantly less calories than you have burnt. You can consider eating a dish with around " + (int)(Math.abs(netCalories)) + " calories to make up for the calorie deficit.\n";
                } else if (netCalories > 500) {
                    feedback += "You have consumed significantly more calories than you have burnt. You can consider following low calorie dishes along with some moderate exercises in the following days.\n";
                } else if (netCalories > 200) {
                    feedback += "You have consumed slightly more calories than you have burnt. You can consider doing some light exercises today to burn the extra calories.\n";
                } else {
                    feedback += "Your calorie balance is fine. Good job!\n";
                }

                // Display feedback
                outputFeedback.setText(feedback);
                outputFeedback.setBackgroundColor(ContextCompat.getColor(HealthTracker.this, R.color.tvColor));

                // Show the Save button
                buttonSave.setVisibility(View.VISIBLE);
                buttonSave.setBackgroundColor(ContextCompat.getColor(HealthTracker.this, R.color.tvColor));
                String currentDate = String.valueOf(new Date());

                // Set up Save button action
                buttonSave.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Prepare data for Google Keep
                        String noteText = "Date: " + currentDate + "\nCalorie Intake: " + caloriesIntake +
                                "\nCalories Burnt: " + caloriesBurnt +
                                "\nWater Intake: " + waterIntakeStr;

                        // Open Google Keep with pre-filled data
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_TEXT, noteText);

                        // Verify Google Keep exists
                        // intent.setPackage("com.google.android.keep");
                        if (intent.resolveActivity(getPackageManager()) != null) {
                            startActivity(intent);
                        } else {
                            Toast.makeText(HealthTracker.this, "No app available to save notes", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }
}
