package com.example.nutrilicious;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class FragmentSignUp extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup, container, false);

        EditText usernameEditText = view.findViewById(R.id.signup_username);
        EditText passwordEditText = view.findViewById(R.id.signup_password);
        Button signUpButton = view.findViewById(R.id.signup_button);

        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameEditText.getText().toString();
                String password = passwordEditText.getText().toString();

                if (validatePassword(password)) {
                    Toast.makeText(getContext(), "Sign Up Successful", Toast.LENGTH_SHORT).show();
                    // Proceed to the next step, such as navigating to a different fragment or activity
                    Intent intent1 = new Intent(getActivity(), Profile.class);
                    intent1.putExtra("username",username);
                    intent1.putExtra("password",password);
                    startActivity(intent1);
                }
            }
        });

        return view;
    }

    private boolean validatePassword(String password) {
        if (password.length() < 8) {
            Toast.makeText(getContext(), "Password must be at least 8 characters long", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!containsLowerCase(password)) {
            Toast.makeText(getContext(), "Password must contain at least one lowercase letter", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!containsUpperCase(password)) {
            Toast.makeText(getContext(), "Password must contain at least one uppercase letter", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!containsDigit(password)) {
            Toast.makeText(getContext(), "Password must contain at least one number", Toast.LENGTH_SHORT).show();
            return false;
        }

        // If all conditions are met
        return true;
    }

    private boolean containsLowerCase(String str) {
        for (char c : str.toCharArray()) {
            if (Character.isLowerCase(c)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsUpperCase(String str) {
        for (char c : str.toCharArray()) {
            if (Character.isUpperCase(c)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsDigit(String str) {
        for (char c : str.toCharArray()) {
            if (Character.isDigit(c)) {
                return true;
            }
        }
        return false;
    }
}
