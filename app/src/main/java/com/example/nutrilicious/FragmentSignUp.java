package com.example.nutrilicious;

import android.content.Context;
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
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup, container, false);
        EditText usernameInput = view.findViewById(R.id.signup_username);
        EditText passwordInput = view.findViewById(R.id.signup_password);
        Button button = view.findViewById(R.id.signup_button);
        button.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();
            if (username.isEmpty()) { usernameInput.setError("Username is required"); return; }
            if (!PasswordHasher.acceptable(password)) { passwordInput.setError("Use 8–256 characters with uppercase, lowercase and a number"); return; }
            Context context = requireContext().getApplicationContext();
            if (AccountStore.exists(context)) { Toast.makeText(context, "A local account already exists. Please log in.", Toast.LENGTH_LONG).show(); return; }
            button.setEnabled(false);
            passwordInput.setText("");
            AccountStore.WORKER.execute(() -> {
                try {
                    String hash = PasswordHasher.hash(password);
                    android.app.Activity activity = getActivity();
                    if (activity == null) return;
                    activity.runOnUiThread(() -> {
                        if (!isAdded() || getView() != view) return;
                        button.setEnabled(true);
                        Intent next = new Intent(activity, Profile.class);
                        next.putExtra("registration_username", username);
                        next.putExtra("registration_hash", hash);
                        startActivity(next);
                    });
                } catch (RuntimeException e) {
                    android.app.Activity activity = getActivity();
                    if (activity != null) activity.runOnUiThread(() -> { button.setEnabled(true); Toast.makeText(context, "Could not prepare registration", Toast.LENGTH_SHORT).show(); });
                }
            });
        });
        return view;
    }
}
