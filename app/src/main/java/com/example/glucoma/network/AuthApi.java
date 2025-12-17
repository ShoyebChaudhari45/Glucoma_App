package com.example.glucoma.network;

import com.example.glucoma.network.model.AuthResponse;
import com.example.glucoma.network.model.LoginRequest;
import com.example.glucoma.network.model.SignUpRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * AuthApi
 *
 * PURPOSE:
 * - Authentication & account management APIs
 *
 * IMPORTANT:
 * - Signup → JSON body (NO token returned)
 * - Login  → JSON body (JWT returned)
 * - Delete → Authorization header (JWT required)
 */
public interface AuthApi {

    // -------- Signup --------
    @POST("auth/signup")
    Call<AuthResponse> signUp(@Body SignUpRequest request);

    // -------- Login --------
    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    // -------- Delete Account (MANDATORY for Play Store) --------
    @DELETE("auth/delete")
    Call<Void> deleteAccount(
            @Header("Authorization") String bearerToken
    );
}
