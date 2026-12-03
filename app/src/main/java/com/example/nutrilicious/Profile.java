package com.example.nutrilicious;

import android.content.Intent;
import org.json.JSONObject;
import org.json.JSONException;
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

    String sname, sheight, sage, email, sgender, sgoal, sworkoutDay;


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
        String registrationUsername = intent.getStringExtra("registration_username");
        String registrationHash = intent.getStringExtra("registration_hash");
        boolean registering = registrationUsername != null && registrationHash != null && !AccountStore.exists(this);
        if (!registering && !AccountStore.requireSession(this)) return;
        JSONObject data;
        try { data = registering ? new JSONObject() : AccountStore.profile(this); }
        catch (RuntimeException e) { Toast.makeText(this, "Unable to open secure profile", Toast.LENGTH_LONG).show(); finish(); return; }
        String accountUsername = registering ? registrationUsername : AccountStore.username();
        sname = data.optString("name", accountUsername);
        email = data.optString("email", "");
        sheight = data.optString("height", "");
        sage = data.optString("age", "");
        sgender = data.optString("gender", "");
        sgoal = data.optString("goal", "");
        sworkoutDay = data.optString("workoutDay", "");
        name.setText(sname);
        emailEditText.setText(email);
        height.setText(sheight);
        age.setText(sage);
        password.setSaveEnabled(false);
        password.setHint("Leave blank to keep password");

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
                String newPassword = password.getText().toString();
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

                if (!newPassword.isEmpty() && !PasswordHasher.acceptable(newPassword)) {
                    password.setError("Use 8–256 characters with uppercase, lowercase and a number");
                    valid = false;
                }
                if (valid) {
                    final JSONObject updated = new JSONObject();
                    try {
                        updated.put("username", accountUsername).put("name", sname).put("email", email)
                                .put("height", sheight).put("age", sage).put("gender", sgender)
                                .put("goal", sgoal).put("workoutDay", sworkoutDay);
                    } catch (JSONException e) { Toast.makeText(Profile.this, "Could not prepare profile", Toast.LENGTH_SHORT).show(); return; }
                    save.setEnabled(false); password.setText("");
                    AccountStore.WORKER.execute(() -> {
                        try {
                            String hash = newPassword.isEmpty() ? (registering ? registrationHash : null) : PasswordHasher.hash(newPassword);
                            if (registering) AccountStore.register(getApplicationContext(), updated, hash);
                            else AccountStore.update(getApplicationContext(), updated, hash);
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                save.setEnabled(true);
                                Toast.makeText(Profile.this, "Data Saved Securely", Toast.LENGTH_SHORT).show();
                                Intent next = new Intent(Profile.this, HomePage.class);
                                next.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(next);
                            });
                        } catch (RuntimeException e) {
                            runOnUiThread(() -> { if (!isFinishing() && !isDestroyed()) { save.setEnabled(true); Toast.makeText(Profile.this, "Could not save secure profile", Toast.LENGTH_LONG).show(); } });
                        }
                    });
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
