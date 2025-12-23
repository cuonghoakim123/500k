package com.example.rise_of_city.data.database;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.rise_of_city.data.api.ApiConfig;
import com.example.rise_of_city.data.api.ApiService;
import com.example.rise_of_city.data.api.response.BuildingResponse;
import com.example.rise_of_city.data.api.response.LoginResponse;
import com.example.rise_of_city.data.api.response.RegisterResponse;
import com.example.rise_of_city.data.api.response.UserResponse;
import com.example.rise_of_city.data.model.Building;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * DatabaseHelper - Quản lý kết nối với MySQL database thông qua PHP API
 */
public class DatabaseHelper {
    
    private static final String TAG = "DatabaseHelper";
    private static final String PREF_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "userId";
    
    private static DatabaseHelper instance;
    private ApiService apiService;
    private SharedPreferences sharedPreferences;
    private Context context;
    
    private DatabaseHelper(Context context) {
        this.context = context.getApplicationContext();
        this.apiService = ApiConfig.getApiService();
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context);
        }
        return instance;
    }
    
    // Save current user ID
    public void saveUserId(String userId) {
        sharedPreferences.edit().putString(KEY_USER_ID, userId).apply();
    }
    
    // Get current user ID
    public String getUserId() {
        return sharedPreferences.getString(KEY_USER_ID, null);
    }
    
    // Clear user session
    public void clearSession() {
        sharedPreferences.edit().clear().apply();
    }
    
    // User Authentication Methods
    public interface AuthCallback {
        void onSuccess(LoginResponse response);
        void onFailure(String message);
    }
    
    public interface RegisterCallback {
        void onSuccess(RegisterResponse response);
        void onFailure(String message);
    }
    
    public interface UserCallback {
        void onSuccess(UserResponse response);
        void onFailure(String message);
    }
    
    public interface BuildingCallback {
        void onSuccess(List<Building> buildings);
        void onFailure(String message);
    }
    
    // Login user
    public void loginUser(String email, String password, final AuthCallback callback) {
        apiService.login(email, password).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    if (loginResponse.isSuccess()) {
                        saveUserId(loginResponse.getUserId());
                        callback.onSuccess(loginResponse);
                    } else {
                        callback.onFailure(loginResponse.getMessage());
                    }
                } else {
                    callback.onFailure("Server error: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e(TAG, "Login failed", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    // Register user
    public void registerUser(String email, String password, String fullName, final RegisterCallback callback) {
        apiService.register(email, password, fullName).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RegisterResponse registerResponse = response.body();
                    if (registerResponse.isSuccess()) {
                        saveUserId(registerResponse.getUserId());
                        callback.onSuccess(registerResponse);
                    } else {
                        callback.onFailure(registerResponse.getMessage());
                    }
                } else {
                    callback.onFailure("Server error: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                Log.e(TAG, "Registration failed", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    // Get user info
    public void getUserInfo(String userId, final UserCallback callback) {
        apiService.getUserInfo(userId).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse userResponse = response.body();
                    if (userResponse.isSuccess()) {
                        callback.onSuccess(userResponse);
                    } else {
                        callback.onFailure(userResponse.getMessage());
                    }
                } else {
                    callback.onFailure("Server error: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Log.e(TAG, "Get user info failed", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    // Update user info
    public void updateUserInfo(String userId, String fullName, int level, int coins, int gems, final UserCallback callback) {
        apiService.updateUserInfo(userId, fullName, level, coins, gems).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse userResponse = response.body();
                    if (userResponse.isSuccess()) {
                        callback.onSuccess(userResponse);
                    } else {
                        callback.onFailure(userResponse.getMessage());
                    }
                } else {
                    callback.onFailure("Server error: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Log.e(TAG, "Update user info failed", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    // Building Methods
    public void getAllBuildings(String userId, final BuildingCallback callback) {
        apiService.getAllBuildings(userId).enqueue(new Callback<BuildingResponse>() {
            @Override
            public void onResponse(Call<BuildingResponse> call, Response<BuildingResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BuildingResponse buildingResponse = response.body();
                    if (buildingResponse.isSuccess()) {
                        callback.onSuccess(buildingResponse.getBuildings());
                    } else {
                        callback.onFailure(buildingResponse.getMessage());
                    }
                } else {
                    callback.onFailure("Server error: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<BuildingResponse> call, Throwable t) {
                Log.e(TAG, "Get buildings failed", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    // Update building
    public void updateBuilding(String userId, String buildingId, int level, int coinsProduced, boolean isUnlocked, boolean isLocked, final BuildingCallback callback) {
        apiService.updateBuilding(userId, buildingId, level, coinsProduced, isUnlocked, isLocked).enqueue(new Callback<BuildingResponse>() {
            @Override
            public void onResponse(Call<BuildingResponse> call, Response<BuildingResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BuildingResponse buildingResponse = response.body();
                    if (buildingResponse.isSuccess()) {
                        callback.onSuccess(buildingResponse.getBuildings());
                    } else {
                        callback.onFailure(buildingResponse.getMessage());
                    }
                } else {
                    callback.onFailure("Server error: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<BuildingResponse> call, Throwable t) {
                Log.e(TAG, "Update building failed", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    // Unlock building
    public void unlockBuilding(String userId, String buildingId, final BuildingCallback callback) {
        apiService.unlockBuilding(userId, buildingId).enqueue(new Callback<BuildingResponse>() {
            @Override
            public void onResponse(Call<BuildingResponse> call, Response<BuildingResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BuildingResponse buildingResponse = response.body();
                    if (buildingResponse.isSuccess()) {
                        callback.onSuccess(buildingResponse.getBuildings());
                    } else {
                        callback.onFailure(buildingResponse.getMessage());
                    }
                } else {
                    callback.onFailure("Server error: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<BuildingResponse> call, Throwable t) {
                Log.e(TAG, "Unlock building failed", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
}
