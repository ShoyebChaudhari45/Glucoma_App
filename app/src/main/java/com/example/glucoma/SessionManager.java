package com.example.glucoma;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

/**
 * SessionManager
 *
 * WHY THIS CLASS EXISTS:
 * - Securely stores JWT token received ONLY on login
 * - Determines whether user is authenticated
 * - Handles logout & account deletion cleanup
 *
 * DESIGN PRINCIPLE:
 * - Token presence == Logged in
 * - No fake login flags
 * - Backend is the source of truth
 */
public class SessionManager {

    private static final String PREF_NAME = "secure_session";
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_USER_EMAIL = "user_email";

    private final SharedPreferences sharedPreferences;

    public SessionManager(@NonNull Context context) {

        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            sharedPreferences = EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize secure session storage", e);
        }
    }

    /* --------------------------------
       Authentication State
     -------------------------------- */

    /**
     * User is logged in ONLY if JWT token exists
     */
    public boolean isLoggedIn() {
        return getAuthToken() != null;
    }

    /* --------------------------------
       Token Handling
     -------------------------------- */

    /**
     * Save JWT token received from backend on LOGIN
     */
    public void saveAuthToken(@NonNull String token) {
        sharedPreferences.edit()
                .putString(KEY_AUTH_TOKEN, token)
                .apply();
    }

    /**
     * Returns stored JWT token or null
     */
    public String getAuthToken() {
        return sharedPreferences.getString(KEY_AUTH_TOKEN, null);
    }

    /* --------------------------------
       Optional User Info
     -------------------------------- */

    public void saveUserEmail(@NonNull String email) {
        sharedPreferences.edit()
                .putString(KEY_USER_EMAIL, email)
                .apply();
    }

    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, null);
    }

    /* --------------------------------
       Logout / Delete Account
     -------------------------------- */

    /**
     * Clears all locally stored session data
     * MUST be called on:
     * - Logout
     * - Delete Account
     */
    public void clearSession() {
        sharedPreferences.edit().clear().apply();
    }
}
