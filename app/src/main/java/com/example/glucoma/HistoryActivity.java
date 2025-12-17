package com.example.glucoma;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glucoma.network.ApiClient;
import com.example.glucoma.network.AuthApi;
import com.example.glucoma.network.PredictionApi;
import com.example.glucoma.network.model.HistoryResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private RecyclerView recyclerHistory;
    private View progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        /* 🔐 WHY:
           History contains sensitive medical data.
           Never allow unauthenticated access.
        */
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_history);
        setSupportActionBar(findViewById(R.id.topAppBar));

        recyclerHistory = findViewById(R.id.recyclerHistory);
        progressBar = findViewById(R.id.progressBar);

        recyclerHistory.setLayoutManager(
                new LinearLayoutManager(this)
        );

        loadHistory();
    }

    /* -------------------------
       LOAD HISTORY
       WHY:
       - Fetch user-specific history
       - JWT identifies the user
     ------------------------- */
    private void loadHistory() {

        progressBar.setVisibility(View.VISIBLE);

        PredictionApi api =
                ApiClient.getClient().create(PredictionApi.class);

        api.getHistory("Bearer " + sessionManager.getAuthToken())
                .enqueue(new Callback<List<HistoryResponse>>() {

                    @Override
                    public void onResponse(Call<List<HistoryResponse>> call,
                                           Response<List<HistoryResponse>> response) {

                        progressBar.setVisibility(View.GONE);

                        if (response.code() == 401) {
                            // Token expired / invalid
                            sessionManager.clearSession();
                            redirectToLogin();
                            return;
                        }

                        if (response.isSuccessful()
                                && response.body() != null
                                && !response.body().isEmpty()) {

                            recyclerHistory.setAdapter(
                                    new HistoryAdapter(response.body())
                            );


                        } else {
                            showError("No screening history found.");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<HistoryResponse>> call,
                                          Throwable t) {

                        progressBar.setVisibility(View.GONE);
                        showError(
                                "Unable to load history. Please check your internet connection."
                        );
                    }
                });
    }

    /* -------------------------
       MENU
       WHY:
       - Same menu across app
       - Consistent UX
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

    private void logout() {
        sessionManager.clearSession();
        redirectToLogin();
    }

    private void confirmDeleteAccount() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage(
                        "This will permanently delete your account and all associated data. " +
                                "This action cannot be undone."
                )
                .setPositiveButton("Delete", (d, w) -> deleteAccount())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAccount() {
        AuthApi api = ApiClient.getClient().create(AuthApi.class);

        api.deleteAccount("Bearer " + sessionManager.getAuthToken())
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        sessionManager.clearSession();
                        redirectToLogin();
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        showError("Failed to delete account. Try again.");
                    }
                });
    }

    /* -------------------------
       HELPERS
     ------------------------- */
    private void showError(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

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
