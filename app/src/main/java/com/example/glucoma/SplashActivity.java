package com.example.glucoma;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

public class SplashActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Android 12+ splash
        SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        // Manually initialize SessionManager
        sessionManager = new SessionManager(this);
        new android.os.Handler(getMainLooper()).postDelayed(
                this::navigateNext,
                800 // subtle branding pause
        );

        navigateNext();
    }

    private void navigateNext() {

        Intent intent;

        if (sessionManager.isLoggedIn()) {
            intent = new Intent(this, HomeActivity.class);
        } else {
            intent = new Intent(this, LoginActivity.class);
            intent.putExtra("navigate_to_login", true);
        }

        startActivity(intent);
        finish();
    }
}
