package com.example.rise_of_city.data.repository;

import android.content.Context;
import android.util.Log;

import com.example.rise_of_city.data.database.DatabaseHelper;
import com.example.rise_of_city.data.model.Building;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameRepository {

    private static final String TAG = "GameRepository";
    private static GameRepository instance;

    // Dùng Map để tìm kiếm nhanh bằng ID (VD: "school", "library")
    private Map<String, Building> buildingMap;
    // Dùng List nếu cần hiển thị danh sách (VD: RoadMap)
    private List<Building> buildingList;
    
    // Database helper
    private DatabaseHelper databaseHelper;
    private Context context;

    // Singleton Pattern
    public static GameRepository getInstance(Context context) {
        if (instance == null) {
            instance = new GameRepository(context);
        }
        return instance;
    }

    private GameRepository(Context context) {
        this.context = context.getApplicationContext();
        this.databaseHelper = DatabaseHelper.getInstance(context);
        buildingMap = new HashMap<>();
        buildingList = new ArrayList<>();
        
        // Khởi tạo dữ liệu khi Repository được tạo ra
        // Sẽ load từ MySQL database thay vì mock data
        initMockData(); // Giữ lại để fallback khi offline
    }

    private void initMockData() {
        buildingMap = new HashMap<>();
        buildingList = new ArrayList<>();

        // Thêm dữ liệu giả lập (Khớp với các ID trong InGameActivity)
        // Buildings unlocked (không bị khóa) - để test fragment Unlock
        addBuilding(new Building("house", "Nhà Của Tôi", 1, 100, 100, true, false, null));
        addBuilding(new Building("library", "Thư Viện", 5, 50, 100, false, false, null)); // Unlocked để test
        addBuilding(new Building("school", "Trường học", 3, 75, 150, true, false, null)); // Unlocked để test
        
        // Buildings locked (bị khóa - cần hoàn thành bài học)
        addBuilding(new Building("park", "Công viên", 0, 0, 100, false, true, "Thì tương lai đơn"));
        addBuilding(new Building("farmer", "Nông trại", 0, 0, 200, true, true, "Thì hiện tại tiếp diễn"));
        addBuilding(new Building("coffee", "Tiệm Cafe", 0, 0, 120, true, true, "Thì quá khứ tiếp diễn"));
        addBuilding(new Building("clothers", "Shop Quần Áo", 0, 0, 180, false, true, "Thì tương lai tiếp diễn"));
        addBuilding(new Building("bakery", "Tiệm Bánh", 0, 0, 130, true, true, "Thì hiện tại hoàn thành"));
    }

    // Hàm phụ trợ để thêm vào cả Map và List
    private void addBuilding(Building b) {
        buildingMap.put(b.getId(), b);
        buildingList.add(b);
    }

    // --- CÁC HÀM CUNG CẤP DỮ LIỆU CHO VIEWMODEL ---

    // 1. Lấy thông tin 1 tòa nhà cụ thể
    public Building getBuildingById(String id) {
        return buildingMap.get(id);
    }

    // 2. Lấy danh sách toàn bộ (Dùng cho RoadMap sau này)
    public List<Building> getAllBuildings() {
        return buildingList;
    }
    
    // 3. Load buildings từ MySQL database
    public void loadBuildingsFromDatabase(final BuildingLoadCallback callback) {
        String userId = databaseHelper.getUserId();
        if (userId == null) {
            Log.e(TAG, "User not logged in");
            callback.onFailure("User not logged in");
            return;
        }
        
        databaseHelper.getAllBuildings(userId, new DatabaseHelper.BuildingCallback() {
            @Override
            public void onSuccess(List<Building> buildings) {
                // Clear current data
                buildingMap.clear();
                buildingList.clear();
                
                // Add buildings from database
                for (Building building : buildings) {
                    addBuilding(building);
                }
                
                callback.onSuccess(buildings);
            }
            
            @Override
            public void onFailure(String message) {
                Log.e(TAG, "Failed to load buildings: " + message);
                callback.onFailure(message);
            }
        });
    }
    
    // 4. Update building trong database
    public void updateBuilding(String buildingId, int level, int coinsProduced, boolean isUnlocked, boolean isLocked, final BuildingUpdateCallback callback) {
        String userId = databaseHelper.getUserId();
        if (userId == null) {
            callback.onFailure("User not logged in");
            return;
        }
        
        databaseHelper.updateBuilding(userId, buildingId, level, coinsProduced, isUnlocked, isLocked, new DatabaseHelper.BuildingCallback() {
            @Override
            public void onSuccess(List<Building> buildings) {
                // Update local cache
                buildingMap.clear();
                buildingList.clear();
                for (Building building : buildings) {
                    addBuilding(building);
                }
                callback.onSuccess();
            }
            
            @Override
            public void onFailure(String message) {
                callback.onFailure(message);
            }
        });
    }
    
    // 5. Unlock building
    public void unlockBuilding(String buildingId, final BuildingUpdateCallback callback) {
        String userId = databaseHelper.getUserId();
        if (userId == null) {
            callback.onFailure("User not logged in");
            return;
        }
        
        databaseHelper.unlockBuilding(userId, buildingId, new DatabaseHelper.BuildingCallback() {
            @Override
            public void onSuccess(List<Building> buildings) {
                // Update local cache
                buildingMap.clear();
                buildingList.clear();
                for (Building building : buildings) {
                    addBuilding(building);
                }
                callback.onSuccess();
            }
            
            @Override
            public void onFailure(String message) {
                callback.onFailure(message);
            }
        });
    }
    
    // Callbacks
    public interface BuildingLoadCallback {
        void onSuccess(List<Building> buildings);
        void onFailure(String message);
    }
    
    public interface BuildingUpdateCallback {
        void onSuccess();
        void onFailure(String message);
    }
}