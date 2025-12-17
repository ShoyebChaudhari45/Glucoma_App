package com.example.glucoma;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.glucoma.network.ApiClient;
import com.example.glucoma.network.AuthApi;
import com.example.glucoma.network.PredictionApi;
import com.example.glucoma.network.model.PredictionResponse;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.io.File;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 101;

    private SessionManager sessionManager;
    private MaterialButton btnCamera, btnGallery;
    private Uri selectedImageUri;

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

        // Camera (later)
        btnCamera.setOnClickListener(v ->
                Toast.makeText(this,
                        "Camera feature coming soon",
                        Toast.LENGTH_SHORT).show());

        // Gallery picker
        btnGallery.setOnClickListener(v -> openGallery());
    }

    /* ---------------------------
       Gallery Picker
     --------------------------- */

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            uploadImageToBackend();
        }
    }

    /* ---------------------------
       Upload & Predict
     --------------------------- */

    private void uploadImageToBackend() {

        if (selectedImageUri == null) {
            Toast.makeText(this,
                    "No image selected",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File file = FileUtils.getFileFromUri(this, selectedImageUri);

            RequestBody requestFile =
                    RequestBody.create(
                            file,
                            MediaType.parse("image/*")
                    );

            MultipartBody.Part body =
                    MultipartBody.Part.createFormData(
                            "image",
                            file.getName(),
                            requestFile
                    );

            PredictionApi api =
                    ApiClient.getClient().create(PredictionApi.class);

            api.predict(
                    "Bearer " + sessionManager.getAuthToken(),
                    body
            ).enqueue(new Callback<PredictionResponse>() {

                @Override
                public void onResponse(Call<PredictionResponse> call,
                                       Response<PredictionResponse> response) {

                    if (response.isSuccessful() && response.body() != null) {

                        PredictionResponse result = response.body();

                        Intent intent =
                                new Intent(HomeActivity.this, ResultActivity.class);

                        intent.putExtra("prediction", result.prediction);
                        intent.putExtra("confidence", result.confidence);
                        startActivity(intent);

                    } else {
                        Toast.makeText(HomeActivity.this,
                                "Prediction failed",
                                Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<PredictionResponse> call, Throwable t) {
                    Toast.makeText(HomeActivity.this,
                            "Network error",
                            Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this,
                    "Failed to process image",
                    Toast.LENGTH_LONG).show();
        }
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
       Delete Account (leave for later)
     --------------------------- */

    private void confirmDeleteAccount() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("This will permanently delete your account and all associated data.")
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
                        Toast.makeText(HomeActivity.this,
                                "Failed to delete account",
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
