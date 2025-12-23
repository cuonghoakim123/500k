package com.example.rise_of_city.data.api.response;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("userId")
    private String userId;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("fullName")
    private String fullName;
    
    @SerializedName("level")
    private int level;
    
    @SerializedName("coins")
    private int coins;
    
    @SerializedName("gems")
    private int gems;
    
    public boolean isSuccess() {
        return success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public int getLevel() {
        return level;
    }
    
    public int getCoins() {
        return coins;
    }
    
    public int getGems() {
        return gems;
    }
}
