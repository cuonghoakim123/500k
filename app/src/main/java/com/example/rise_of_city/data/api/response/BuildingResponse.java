package com.example.rise_of_city.data.api.response;

import com.example.rise_of_city.data.model.Building;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class BuildingResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("buildings")
    private List<Building> buildings;
    
    public boolean isSuccess() {
        return success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public List<Building> getBuildings() {
        return buildings;
    }
}
