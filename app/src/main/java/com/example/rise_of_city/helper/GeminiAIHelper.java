package com.example.rise_of_city.helper;

import android.util.Log;

import com.example.rise_of_city.api.GeminiApiService;
import com.example.rise_of_city.data.model.GeminiRequest;
import com.example.rise_of_city.data.model.GeminiResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.List;

public class GeminiAIHelper {
    private static final String TAG = "GeminiAIHelper";
    private static final String API_KEY = "AIzaSyB-x8NXk92iHWSffAgXva4YKjVqxvc_A8I";
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";
    private static GeminiAIHelper instance;
    private GeminiApiService apiService;

    public interface GeminiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    private GeminiAIHelper() {
        Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build();
        
        apiService = retrofit.create(GeminiApiService.class);
    }

    public static synchronized GeminiAIHelper getInstance() {
        if (instance == null) {
            instance = new GeminiAIHelper();
        }
        return instance;
    }

    public void sendMessage(String userMessage, GeminiCallback callback) {
        sendMessage(userMessage, null, callback);
    }
    
    public void sendMessage(String userMessage, List<GeminiRequest.Content> history, GeminiCallback callback) {
        GeminiRequest request;
        if (history != null && !history.isEmpty()) {
            request = new GeminiRequest(userMessage, history);
        } else {
            request = new GeminiRequest(userMessage);
        }
        
        apiService.generateContent(API_KEY, request).enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    GeminiResponse geminiResponse = response.body();
                    
                    // Kiểm tra lỗi trong response
                    if (geminiResponse.getError() != null) {
                        String errorMsg = geminiResponse.getError().getMessage();
                        Log.e(TAG, "API Error: " + errorMsg);
                        callback.onError(errorMsg);
                        return;
                    }
                    
                    // Lấy text từ response
                    String text = geminiResponse.getText();
                    if (text != null && !text.isEmpty()) {
                        Log.d(TAG, "Response received: " + text);
                        callback.onSuccess(text);
                    } else {
                        Log.e(TAG, "No text in response");
                        callback.onError("Không nhận được phản hồi từ AI");
                    }
                } else {
                    String errorMsg = "HTTP " + response.code();
                    if (response.errorBody() != null) {
                        try {
                            errorMsg += ": " + response.errorBody().string();
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading error body", e);
                        }
                    }
                    Log.e(TAG, "API request failed: " + errorMsg);
                    callback.onError("Lỗi kết nối: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {
                Log.e(TAG, "Network error: " + t.getMessage(), t);
                callback.onError("Lỗi mạng: " + t.getMessage());
            }
        });
    }
}
