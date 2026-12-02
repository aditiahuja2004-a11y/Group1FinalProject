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

public class Fragment_Login extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);
        EditText usernameInput = view.findViewById(R.id.login_username);
        EditText passwordInput = view.findViewById(R.id.login_password);
        Button button = view.findViewById(R.id.login_button);
        button.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();
            if (username.isEmpty() || password.isEmpty()) { Toast.makeText(requireContext(), "Enter username and password", Toast.LENGTH_SHORT).show(); return; }
            Context context = requireContext().getApplicationContext();
            button.setEnabled(false); passwordInput.setText("");
            AccountStore.WORKER.execute(() -> {
                boolean valid = false; String message = "Invalid Username or Password";
                try { valid = AccountStore.login(context, username, password); }
                catch (RuntimeException e) { message = "Could not access secure account storage"; }
                final boolean success = valid; final String error = message;
                android.app.Activity activity = getActivity();
                if (activity != null) activity.runOnUiThread(() -> {
                    if (!isAdded() || getView() != view) { if (success) AccountStore.signOut(); return; }
                    button.setEnabled(true);
                    if (success) {
                        Intent intent = new Intent(activity, HomePage.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    } else Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                }); else if (success) AccountStore.signOut();
            });
        });
        return view;
    }
}
