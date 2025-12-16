package com.example.glucoma;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class SessionManager {

    private static final String PREF_NAME = "secure_session";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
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
            throw new RuntimeException("Failed to initialize secure session", e);
        }
    }

    /* ---------------------------
       Session State
     --------------------------- */

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void setLoggedIn(boolean loggedIn) {
        sharedPreferences.edit()
                .putBoolean(KEY_IS_LOGGED_IN, loggedIn)
                .apply();
    }

    /* ---------------------------
       Token Handling
     --------------------------- */

    public void saveAuthToken(String token) {
        sharedPreferences.edit()
                .putString(KEY_AUTH_TOKEN, token)
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .apply();
    }

    public String getAuthToken() {
        return sharedPreferences.getString(KEY_AUTH_TOKEN, null);
    }

    /* ---------------------------
       Optional User Info
     --------------------------- */

    public void saveUserEmail(String email) {
        sharedPreferences.edit()
                .putString(KEY_USER_EMAIL, email)
                .apply();
    }

    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, null);
    }

    /* ---------------------------
       Logout / Delete Account
     --------------------------- */

    public void clearSession() {
        sharedPreferences.edit().clear().apply();
    }
}
