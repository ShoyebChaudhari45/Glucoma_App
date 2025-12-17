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
 * - Receive JWT token from backend
 * - Save token securely
 *
 * IMPORTANT:
 * - JWT comes ONLY from login
 * - Token presence = authenticated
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

        // Email validation
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showError("Enter a valid email address");
            return;
        }

        // Password validation
        if (password.length() < 8) {
            showError("Enter a valid password");
            return;
        }

        AuthApi api = ApiClient.getClient().create(AuthApi.class);

        LoginRequest request = new LoginRequest(email, password);
        api.login(request)
                .enqueue(new Callback<AuthResponse>() {

            @Override
            public void onResponse(Call<AuthResponse> call,
                                   Response<AuthResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    AuthResponse auth = response.body();

                    // ✅ JWT is the source of truth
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
                        showError(
                                auth.message != null
                                        ? auth.message
                                        : "Invalid login credentials"
                        );
                    }

                } else {
                    showError("Invalid email or password");
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                showError("Network error. Please try again.");
            }
        });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
