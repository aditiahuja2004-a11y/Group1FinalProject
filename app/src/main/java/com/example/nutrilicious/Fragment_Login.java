package com.example.nutrilicious;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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

public class Fragment_Login extends Fragment {

    private static final String PREFS_NAME = "MyPrefs";
    private static final String USERNAME_KEY = "name";
    private static final String PASSWORD_KEY = "password";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        EditText usernameEditText = view.findViewById(R.id.login_username);
        EditText passwordEditText = view.findViewById(R.id.login_password);
        Button loginButton = view.findViewById(R.id.login_button);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameEditText.getText().toString();
                String password = passwordEditText.getText().toString();

                if (validateLogin(username, password)) {
                    Toast.makeText(getContext(), "Login Successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(getActivity(), HomePage.class);
                    intent.putExtra("user", username); // Pass the username
                    startActivity(intent);
                } else {
                    Toast.makeText(getContext(), "Invalid Username or Password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return view;
    }

    private boolean validateLogin(String username, String password) {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedUsername = sharedPreferences.getString(USERNAME_KEY, null);
        String savedPassword = sharedPreferences.getString(PASSWORD_KEY, null);

        return username.equals(savedUsername) && password.equals(savedPassword);
    }
}
