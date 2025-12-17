package com.example.glucoma;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.glucoma.network.ApiClient;
import com.example.glucoma.network.AuthApi;
import com.google.android.material.card.MaterialCardView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResultActivity extends AppCompatActivity {

    private TextView txtPrediction, txtConfidence, txtAdvice;
    private MaterialCardView cardResult;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // 🔐 Protect screen
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_result);
        setSupportActionBar(findViewById(R.id.topAppBar));

        txtPrediction = findViewById(R.id.txtPrediction);
        txtConfidence = findViewById(R.id.txtConfidence);
        txtAdvice = findViewById(R.id.txtAdvice);
        cardResult = findViewById(R.id.cardResult);

        String prediction = getIntent().getStringExtra("prediction");
        String confidence = getIntent().getStringExtra("confidence");

        txtPrediction.setText(prediction);
        txtConfidence.setText(confidence);

        applyResultStyling(prediction);
    }

    /* -------------------------
       RESULT UI LOGIC
     ------------------------- */
    private void applyResultStyling(String prediction) {

        if ("NORMAL".equalsIgnoreCase(prediction)) {

            txtPrediction.setTextColor(getColor(R.color.risk_normal));
            cardResult.setCardBackgroundColor(getColor(R.color.card_normal_bg));

            txtAdvice.setText(
                    "No immediate risk indicators detected. " +
                            "Continue regular eye check-ups as recommended."
            );

        } else {

            txtPrediction.setTextColor(getColor(R.color.risk_detected));
            cardResult.setCardBackgroundColor(getColor(R.color.card_risk_bg));

            txtAdvice.setText(
                    "Risk indicators detected. " +
                            "We strongly recommend consulting a qualified ophthalmologist " +
                            "for further evaluation."
            );
        }
    }

    /* -------------------------
       MENU
     ------------------------- */

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menu_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }

        if (id == R.id.menu_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        }

        if (id == R.id.menu_privacy_policy) {
            startActivity(new Intent(this, PrivacyPolicyActivity.class));
            return true;
        }

        if (id == R.id.menu_logout) {
            logout();
            return true;
        }

        if (id == R.id.menu_delete_account) {
            confirmDeleteAccount();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /* -------------------------
       LOGOUT
     ------------------------- */
    private void logout() {
        sessionManager.clearSession();
        redirectToLogin();
    }

    /* -------------------------
       DELETE ACCOUNT
     ------------------------- */
    private void confirmDeleteAccount() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage(
                        "This will permanently delete your account and all associated data. " +
                                "This action cannot be undone."
                )
                .setPositiveButton("Delete", (dialog, which) -> deleteAccount())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAccount() {

        AuthApi api = ApiClient.getClient().create(AuthApi.class);

        api.deleteAccount("Bearer " + sessionManager.getAuthToken())
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {

                        if (response.isSuccessful()) {

                            sessionManager.clearSession();
                            Toast.makeText(
                                    ResultActivity.this,
                                    "Account deleted successfully",
                                    Toast.LENGTH_LONG
                            ).show();

                            redirectToLogin();

                        } else {
                            Toast.makeText(
                                    ResultActivity.this,
                                    "Failed to delete account",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(
                                ResultActivity.this,
                                "Network error. Please try again.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    /* -------------------------
       NAVIGATION
     ------------------------- */
    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );
        startActivity(intent);
        finish();
    }
}
