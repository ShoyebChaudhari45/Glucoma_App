package com.example.glucoma.network;

import com.example.glucoma.network.model.HistoryResponse;
import com.example.glucoma.network.model.PredictionResponse;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface PredictionApi {

    // ---------- Predict ----------
    @Multipart
    @POST("predict")
    Call<PredictionResponse> predict(
            @Header("Authorization") String bearerToken,
            @Part MultipartBody.Part image
    );

    // ---------- History ----------
    @GET("user/history")
    Call<List<HistoryResponse>> getHistory(
            @Header("Authorization") String bearerToken
    );
}
