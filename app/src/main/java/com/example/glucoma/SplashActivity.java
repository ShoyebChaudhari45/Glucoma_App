package com.example.glucoma;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

/**
 * SplashActivity
 *
 * WHY THIS ACTIVITY EXISTS:
 * - Entry point of the app
 * - Shows branding using Android 12+ Splash API
 * - Decides navigation based on authentication state
 *
 * IMPORTANT:
 * - NO heavy work here
 * - NO network calls
 * - ONLY session check + navigation
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 800; // subtle branding delay
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Install system splash screen (Android 12+)
        SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // Delay navigation slightly for branding polish
        new Handler(Looper.getMainLooper()).postDelayed(
                this::navigateNext,
                SPLASH_DELAY_MS
        );
    }

    /**
     * Decides next screen based on JWT presence
     * Token present  -> HomeActivity
     * Token absent   -> LoginActivity
     */
    private void navigateNext() {

        Intent intent;

        if (sessionManager.isLoggedIn()) {
            intent = new Intent(this, HomeActivity.class);
        } else {
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);
        finish(); // remove Splash from back stack
    }
}
