package com.example.rise_of_city.data.api;

import com.example.rise_of_city.data.api.response.BuildingResponse;
import com.example.rise_of_city.data.api.response.LoginResponse;
import com.example.rise_of_city.data.api.response.RegisterResponse;
import com.example.rise_of_city.data.api.response.UserResponse;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {
    
    // User Authentication APIs
    @FormUrlEncoded
    @POST("login.php")
    Call<LoginResponse> login(
            @Field("email") String email,
            @Field("password") String password
    );
    
    @FormUrlEncoded
    @POST("register.php")
    Call<RegisterResponse> register(
            @Field("email") String email,
            @Field("password") String password,
            @Field("fullName") String fullName
    );
    
    @GET("get_user.php")
    Call<UserResponse> getUserInfo(
            @Query("userId") String userId
    );
    
    @FormUrlEncoded
    @POST("update_user.php")
    Call<UserResponse> updateUserInfo(
            @Field("userId") String userId,
            @Field("fullName") String fullName,
            @Field("level") int level,
            @Field("coins") int coins,
            @Field("gems") int gems
    );
    
    // Building APIs
    @GET("get_buildings.php")
    Call<BuildingResponse> getAllBuildings(
            @Query("userId") String userId
    );
    
    @FormUrlEncoded
    @POST("update_building.php")
    Call<BuildingResponse> updateBuilding(
            @Field("userId") String userId,
            @Field("buildingId") String buildingId,
            @Field("level") int level,
            @Field("coinsProduced") int coinsProduced,
            @Field("isUnlocked") boolean isUnlocked,
            @Field("isLocked") boolean isLocked
    );
    
    @FormUrlEncoded
    @POST("unlock_building.php")
    Call<BuildingResponse> unlockBuilding(
            @Field("userId") String userId,
            @Field("buildingId") String buildingId
    );
}
