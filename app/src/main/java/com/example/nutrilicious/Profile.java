package com.example.nutrilicious;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.util.Patterns;
import android.widget.Toast;
import android.text.InputType;

import androidx.appcompat.app.AppCompatActivity;

public class Profile extends AppCompatActivity {

    public boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    EditText password, name, height, age, emailEditText;
    Button save;
    Spinner gender, goalSpinner, workoutDaysSpinner;
    CheckBox showPasswordCheckBox;

    String spassword, sname, sheight, sage, email, sgender, sgoal, sworkoutDay;

    private static final String PREFS_NAME = "MyPrefs";
    private static final String USERNAME_KEY = "username";
    private static final String PASSWORD_KEY = "password";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        password = findViewById(R.id.password1);
        name = findViewById(R.id.name);
        height = findViewById(R.id.height);
        age = findViewById(R.id.age);
        emailEditText = findViewById(R.id.email);
        save = findViewById(R.id.save);
        gender = findViewById(R.id.gender);
        goalSpinner = findViewById(R.id.goalSpinner);
        workoutDaysSpinner = findViewById(R.id.workoutDaysSpinner);
        showPasswordCheckBox = findViewById(R.id.showPasswordCheckBox);

        Intent intent = getIntent();
        String receivedUsername = intent.getStringExtra("username");
        String receivedPassword = intent.getStringExtra("password");

        // Load saved data from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        sname = sharedPreferences.getString("name", receivedUsername);
        email = sharedPreferences.getString("email", "");
        sheight = sharedPreferences.getString("height", "");
        sage = sharedPreferences.getString("age", "");
        spassword = sharedPreferences.getString("password", receivedPassword);
        sgender = sharedPreferences.getString("gender", "");
        sgoal = sharedPreferences.getString("goal", "");
        sworkoutDay = sharedPreferences.getString("workoutDay", "");

        name.setText(sname);
        emailEditText.setText(email);
        height.setText(sheight);
        age.setText(sage);
        password.setText(spassword);

        // Set up gender spinner and load saved gender
        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(this,
                R.array.gender_array, android.R.layout.simple_spinner_item);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        gender.setAdapter(genderAdapter);

        if (!sgender.isEmpty()) {
            int spinnerPosition = genderAdapter.getPosition(sgender);
            gender.setSelection(spinnerPosition);
        }

        // Set up goal spinner and load saved goal
        ArrayAdapter<CharSequence> goalAdapter = ArrayAdapter.createFromResource(this,
                R.array.goal_array, android.R.layout.simple_spinner_item);
        goalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        goalSpinner.setAdapter(goalAdapter);

        if (!sgoal.isEmpty()) {
            int spinnerPosition = goalAdapter.getPosition(sgoal);
            goalSpinner.setSelection(spinnerPosition);
        }

        // Set up workout days spinner and load saved workout day
        ArrayAdapter<CharSequence> workoutDaysAdapter = ArrayAdapter.createFromResource(this,
                R.array.days_array, android.R.layout.simple_spinner_item);
        workoutDaysAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        workoutDaysSpinner.setAdapter(workoutDaysAdapter);

        if (!sworkoutDay.isEmpty()) {
            int spinnerPosition = workoutDaysAdapter.getPosition(sworkoutDay);
            workoutDaysSpinner.setSelection(spinnerPosition);
        }

        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sname = name.getText().toString().trim();
                email = emailEditText.getText().toString().trim();
                sheight = height.getText().toString().trim();
                sage = age.getText().toString().trim();
                spassword = password.getText().toString().trim();
                sgender = gender.getSelectedItem().toString();
                sgoal = goalSpinner.getSelectedItem().toString();
                sworkoutDay = workoutDaysSpinner.getSelectedItem().toString();

                boolean valid = true;

                if (sname.isEmpty()) {
                    name.setError("Name is required");
                    valid = false;
                }

                if (!isValidEmail(email)) {
                    emailEditText.setError("Invalid Email Address");
                    valid = false;
                }

                if (sheight.isEmpty()) {
                    height.setError("Height is required");
                    valid = false;
                }

                if (sage.isEmpty()) {
                    age.setError("Age is required");
                    valid = false;
                }

                if (spassword.isEmpty()) {
                    password.setError("Password is required");
                    valid = false;
                }

                if (valid) {
                    // Save data to SharedPreferences
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("name", sname);
                    editor.putString("email", email);
                    editor.putString("height", sheight);
                    editor.putString("age", sage);
                    editor.putString("password", spassword);
                    editor.putString("gender", sgender);
                    editor.putString("goal", sgoal);
                    editor.putString("workoutDay", sworkoutDay);
                    // Save username and password for login
                    if (receivedUsername != null && !receivedUsername.trim().isEmpty()) {
                        editor.putString(USERNAME_KEY, receivedUsername.trim());
                    }
                    // The edited password was already saved above.
                    editor.apply();

                    Toast.makeText(Profile.this, "Data Saved", Toast.LENGTH_LONG).show();
                    Intent intent3 = new Intent(Profile.this, HomePage.class);
                    intent3.putExtra("user", sname);
                    startActivity(intent3);
                }
            }
        });

        // Show/Hide Password
        showPasswordCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Show Password
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                // Hide Password
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
            password.setSelection(password.length());
        });
    }
}
