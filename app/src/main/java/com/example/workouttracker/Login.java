package com.example.workouttracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class Login extends AppCompatActivity {

    private FirebaseAuth auth;

    private EditText emailInput;
    private EditText passwordInput;

    private Button loginButton;
    private Button openSignupButton;
    private Button forgotPasswordButton;

    private ProgressBar loginProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        loginButton = findViewById(R.id.loginButton);
        openSignupButton = findViewById(R.id.openSignupButton);
        forgotPasswordButton = findViewById(R.id.forgotPasswordButton);

        loginProgressBar = findViewById(R.id.loginProgressBar);

        loginButton.setOnClickListener(v -> loginUser());

        openSignupButton.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, Signup.class);
            startActivity(intent);
        });

        forgotPasswordButton.setOnClickListener(v -> resetPassword());
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();

        // Do not trim passwords: spaces may be intentional.
        String password = passwordInput.getText().toString();

        if (!validateEmail(email)) {
            return;
        }

        if (password.isEmpty()) {
            passwordInput.setError("Enter your password");
            passwordInput.requestFocus();
            return;
        }

        setLoading(true);

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    setLoading(false);

                    if (task.isSuccessful()) {
                        openHome();
                    } else {
                        Toast.makeText(
                                Login.this,
                                "Could not log in. Check your email, password, and connection.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void resetPassword() {
        String email = emailInput.getText().toString().trim();

        if (!validateEmail(email)) {
            return;
        }

        setLoading(true);

        auth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    setLoading(false);

                    if (task.isSuccessful()) {
                        Toast.makeText(
                                Login.this,
                                "If an account exists for this email, check your inbox for reset instructions.",
                                Toast.LENGTH_LONG
                        ).show();
                    } else {
                        Toast.makeText(
                                Login.this,
                                "Could not request a reset. Please try again.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private boolean validateEmail(String email) {
        if (email.isEmpty()) {
            emailInput.setError("Enter your email");
            emailInput.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Enter a valid email address");
            emailInput.requestFocus();
            return false;
        }

        return true;
    }

    private void setLoading(boolean loading) {
        loginProgressBar.setVisibility(
                loading ? View.VISIBLE : View.GONE
        );

        loginButton.setEnabled(!loading);
        openSignupButton.setEnabled(!loading);
        forgotPasswordButton.setEnabled(!loading);
        emailInput.setEnabled(!loading);
        passwordInput.setEnabled(!loading);
    }

    private void openHome() {
        Intent intent = new Intent(Login.this, MainActivity.class);

        // Prevent Back from returning to Login after signing in.
        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}