package com.example.rise_of_city.data.api.response;

import com.google.gson.annotations.SerializedName;

public class RegisterResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("userId")
    private String userId;
    
    public boolean isSuccess() {
        return success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public String getUserId() {
        return userId;
    }
}
