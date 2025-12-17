package com.example.glucoma;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.glucoma.network.ApiClient;
import com.example.glucoma.network.AuthApi;
import com.example.glucoma.network.model.AuthResponse;
import com.example.glucoma.network.model.SignUpRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * SignUpActivity
 *
 * PURPOSE:
 * - Register new user
 * - Perform strong client-side validation
 *
 * IMPORTANT:
 * - NO JWT is stored here
 * - User must login after successful registration
 */
public class SignUp extends AppCompatActivity {

    private TextInputEditText etName, etMobile, etEmail, etDob, etPassword;
    private MaterialButton btnSignup;
    private TextView txtLogin;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    // At least 8 chars, 1 uppercase, 1 lowercase, 1 number
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        etName = findViewById(R.id.etName);
        etMobile = findViewById(R.id.etMobile);
        etEmail = findViewById(R.id.etEmail);
        etDob = findViewById(R.id.etDob);
        etPassword = findViewById(R.id.etPassword);
        btnSignup = findViewById(R.id.btnSignup);
        txtLogin = findViewById(R.id.txtLogin);

        etDob.setOnClickListener(v -> showDatePicker());
        btnSignup.setOnClickListener(v -> attemptSignup());
        txtLogin.setOnClickListener(v -> finish());
    }

    /* ------------------------------
       Date Picker
     ------------------------------ */
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    String dob = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            day,
                            month + 1,
                            year
                    );
                    etDob.setText(dob);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    /* ------------------------------
       Signup Logic with Validations
     ------------------------------ */
    private void attemptSignup() {

        String name = etName.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Full Name
        if (name.length() < 3 || !name.matches("[a-zA-Z ]+")) {
            showError("Please enter a valid full name.");
            return;
        }

        // Mobile (India)
        if (!mobile.matches("^[6-9]\\d{9}$")) {
            showError("Please enter a valid 10-digit mobile number.");
            return;
        }

        // Email
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showError("Please enter a valid email address.");
            return;
        }

        // DOB
        if (dob.isEmpty()) {
            showError("Please select your date of birth.");
            return;
        }

        if (!isAdult(dob)) {
            showError("You must be at least 18 years old to register.");
            return;
        }

        // Password
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            showError(
                    "Password must be at least 8 characters and include " +
                            "uppercase, lowercase, and a number."
            );
            return;
        }

        // API Request
        SignUpRequest request =
                new SignUpRequest(name, mobile, email, dob, password);

        AuthApi api = ApiClient.getClient().create(AuthApi.class);

        btnSignup.setEnabled(false);

        api.signUp(request).enqueue(new Callback<AuthResponse>() {

            @Override
            public void onResponse(Call<AuthResponse> call,
                                   Response<AuthResponse> response) {

                btnSignup.setEnabled(true);

                if (response.isSuccessful()) {

                    Toast.makeText(
                            SignUp.this,
                            "Registration successful. Please log in to continue.",
                            Toast.LENGTH_LONG
                    ).show();

                    startActivity(
                            new Intent(SignUp.this, LoginActivity.class)
                    );
                    finish();

                } else if (response.code() == 409) {
                    showError("An account with this email already exists.");
                } else if (response.code() >= 500) {
                    showError("Server is currently unavailable. Please try later.");
                } else {
                    showError("Unable to complete registration. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {

                btnSignup.setEnabled(true);

                showError(
                        "Unable to connect. Please check your internet connection."
                );
            }
        });
    }

    /* ------------------------------
       Helpers
     ------------------------------ */
    private boolean isAdult(String dob) {
        try {
            String[] parts = dob.split("/");
            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]) - 1;
            int year = Integer.parseInt(parts[2]);

            Calendar dobCal = Calendar.getInstance();
            dobCal.set(year, month, day);

            Calendar today = Calendar.getInstance();
            int age = today.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR);

            if (today.get(Calendar.DAY_OF_YEAR)
                    < dobCal.get(Calendar.DAY_OF_YEAR)) {
                age--;
            }

            return age >= 18;
        } catch (Exception e) {
            return false;
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
