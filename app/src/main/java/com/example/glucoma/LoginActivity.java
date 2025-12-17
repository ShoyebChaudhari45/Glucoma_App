package com.example.glucoma;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.glucoma.network.ApiClient;
import com.example.glucoma.network.AuthApi;
import com.example.glucoma.network.model.AuthResponse;
import com.example.glucoma.network.model.LoginRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * LoginActivity
 *
 * PURPOSE:
 * - Authenticate user
 * - Receive JWT token
 * - Save token securely
 *
 * UX PRINCIPLES:
 * - Never mislead user
 * - Clear distinction between:
 *   credentials issue vs server/network issue
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView txtSignup;
    private SessionManager sessionManager;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtSignup = findViewById(R.id.txtSignup);

        btnLogin.setOnClickListener(v -> attemptLogin());
        txtSignup.setOnClickListener(v ->
                startActivity(new Intent(this, SignUp.class)));
    }

    private void attemptLogin() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        /* ---------------------------
           Input Validation
         --------------------------- */

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showError("Please enter a valid email address.");
            return;
        }

        if (password.length() < 8) {
            showError("Password must be at least 8 characters.");
            return;
        }

        AuthApi api = ApiClient.getClient().create(AuthApi.class);
        LoginRequest request = new LoginRequest(email, password);

        btnLogin.setEnabled(false);

        api.login(request).enqueue(new Callback<AuthResponse>() {

            @Override
            public void onResponse(Call<AuthResponse> call,
                                   Response<AuthResponse> response) {

                btnLogin.setEnabled(true);

                /* ---------------------------
                   SUCCESS CASE
                 --------------------------- */
                if (response.isSuccessful() && response.body() != null) {

                    AuthResponse auth = response.body();

                    if (auth.accessToken != null && !auth.accessToken.isEmpty()) {

                        sessionManager.saveAuthToken(auth.accessToken);

                        Intent intent = new Intent(
                                LoginActivity.this,
                                HomeActivity.class
                        );
                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );
                        startActivity(intent);

                    } else {
                        showError("Login failed. Please try again.");
                    }

                    return;
                }

                /* ---------------------------
                   ERROR HANDLING BY STATUS
                 --------------------------- */
                int code = response.code();

                if (code == 401) {
                    showError("Incorrect email or password.");
                } else if (code == 400) {
                    showError("Invalid login request. Please check details.");
                } else if (code >= 500) {
                    showError("Server is currently unavailable. Please try later.");
                } else {
                    showError("Unexpected error occurred. Please try again.");
                }
            }

//            @Override
//            public void onFailure(Call<AuthResponse> call, Throwable t) {
//
//                btnLogin.setEnabled(true);
//
//                showError(
//                        "Unable to connect to server. " +
//                                "Please check your internet connection."
//                );
//            }
@Override
public void onFailure(Call<AuthResponse> call, Throwable t) {
    btnLogin.setEnabled(true);

    t.printStackTrace(); // 👈 MUST

    Toast.makeText(
            LoginActivity.this,
            "Error: " + t.getClass().getSimpleName() + "\n" + t.getMessage(),
            Toast.LENGTH_LONG
    ).show();
}

        });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
