package com.example.glucoma;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.glucoma.network.ApiClient;
import com.example.glucoma.network.AuthApi;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private MaterialButton btnCamera, btnGallery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // 🔐 Protect HomeActivity
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_home);
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);


        btnCamera = findViewById(R.id.btnCamera);
        btnGallery = findViewById(R.id.btnGallery);

        btnCamera.setOnClickListener(v ->
                Toast.makeText(this, "Camera flow will be added", Toast.LENGTH_SHORT).show());

        btnGallery.setOnClickListener(v ->
                Toast.makeText(this, "Gallery flow will be added", Toast.LENGTH_SHORT).show());
    }

    /* ---------------------------
       Menu
     --------------------------- */

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.menu_logout) {
            logout();
            return true;
        }

        if (item.getItemId() == R.id.menu_delete_account) {
            confirmDeleteAccount();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /* ---------------------------
       Logout
     --------------------------- */

    private void logout() {
        sessionManager.clearSession();
        redirectToLogin();
    }

    /* ---------------------------
       Delete Account (MANDATORY)
     --------------------------- */

    private void confirmDeleteAccount() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("This will permanently delete your account and all associated data. This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteAccount())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAccount() {

        AuthApi api = ApiClient.getClient().create(AuthApi.class);

        // Backend should delete user based on JWT
        api.deleteAccount("Bearer " + sessionManager.getAuthToken())
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {

                        if (response.isSuccessful()) {

                            sessionManager.clearSession();
                            Toast.makeText(HomeActivity.this,
                                    "Account deleted successfully",
                                    Toast.LENGTH_LONG).show();

                            redirectToLogin();

                        } else {
                            Toast.makeText(HomeActivity.this,
                                    "Failed to delete account",
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(HomeActivity.this,
                                "Network error. Try again.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
