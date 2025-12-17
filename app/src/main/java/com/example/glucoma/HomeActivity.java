package com.example.glucoma;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.glucoma.network.ApiClient;
import com.example.glucoma.network.AuthApi;
import com.example.glucoma.network.PredictionApi;
import com.example.glucoma.network.model.PredictionResponse;
import com.google.android.material.button.MaterialButton;

import java.io.ByteArrayOutputStream;
import java.io.File;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 101;
    private static final int CAPTURE_IMAGE = 102;

    private SessionManager sessionManager;

    private MaterialButton btnCamera, btnGallery, btnDetect;
    private ImageView imgPreview;
    private View layoutProgress;

    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // 🔐 Protect screen
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_home);
        setSupportActionBar(findViewById(R.id.topAppBar));

        btnCamera = findViewById(R.id.btnCamera);
        btnGallery = findViewById(R.id.btnGallery);
        btnDetect = findViewById(R.id.btnDetect);
        imgPreview = findViewById(R.id.imgPreview);
        layoutProgress = findViewById(R.id.layoutProgress);

        btnDetect.setEnabled(false);
        layoutProgress.setVisibility(View.GONE);

        btnCamera.setOnClickListener(v -> openCamera());
        btnGallery.setOnClickListener(v -> openGallery());
        btnDetect.setOnClickListener(v -> uploadImageToBackend());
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

    /* =========================================================
       LOGOUT / DELETE
     ========================================================= */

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

    /* =========================================================
       CAMERA & GALLERY
     ========================================================= */

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, CAPTURE_IMAGE);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) return;

        // 📁 Gallery
        if (requestCode == PICK_IMAGE) {
            selectedImageUri = data.getData();
        }

        // 📸 Camera
        else if (requestCode == CAPTURE_IMAGE) {
            Bitmap bitmap = (Bitmap) data.getExtras().get("data");
            selectedImageUri = getImageUriFromBitmap(bitmap);
        }

        if (selectedImageUri != null) {
            imgPreview.setImageURI(selectedImageUri);
            btnDetect.setEnabled(true);
        }
    }

    /* =========================================================
       IMAGE → URI (Camera Fix)
     ========================================================= */

    private Uri getImageUriFromBitmap(Bitmap bitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);

        String path = MediaStore.Images.Media.insertImage(
                getContentResolver(),
                bitmap,
                "captured_image",
                null
        );

        return Uri.parse(path);
    }

    /* =========================================================
       UPLOAD & PREDICT
     ========================================================= */

    private void uploadImageToBackend() {

        if (selectedImageUri == null) {
            showError("Please select an image first.");
            return;
        }

        layoutProgress.setVisibility(View.VISIBLE);
        btnDetect.setEnabled(false);

        try {
            File file = FileUtils.getFileFromUri(this, selectedImageUri);

            RequestBody reqFile =
                    RequestBody.create(file, MediaType.parse("image/*"));

            MultipartBody.Part body =
                    MultipartBody.Part.createFormData(
                            "image",
                            file.getName(),
                            reqFile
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

                    layoutProgress.setVisibility(View.GONE);

                    if (response.isSuccessful() && response.body() != null) {

                        Intent intent =
                                new Intent(HomeActivity.this, ResultActivity.class);
                        intent.putExtra("prediction", response.body().prediction);
                        intent.putExtra("confidence", response.body().confidence);
                        startActivity(intent);

                    } else {
                        showError("Unable to analyze image. Please try again.");
                        btnDetect.setEnabled(true);
                    }
                }

                @Override
                public void onFailure(Call<PredictionResponse> call, Throwable t) {
                    layoutProgress.setVisibility(View.GONE);
                    btnDetect.setEnabled(true);
                    showError("Network error. Please try again.");
                }
            });

        } catch (Exception e) {
            layoutProgress.setVisibility(View.GONE);
            btnDetect.setEnabled(true);
            showError("Failed to process image.");
        }
    }

    /* =========================================================
       HELPERS
     ========================================================= */

    private void showError(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void redirectToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
