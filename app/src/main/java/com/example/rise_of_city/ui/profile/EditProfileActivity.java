package com.example.rise_of_city.ui.profile;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rise_of_city.R;
import com.example.rise_of_city.data.database.DatabaseHelper;
import com.example.rise_of_city.data.api.response.UserResponse;

public class EditProfileActivity extends AppCompatActivity {

    private EditText edtFullName, edtEmail;
    private Button btnSave, btnCancel;
    private DatabaseHelper databaseHelper;
    private String userId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        
        databaseHelper = DatabaseHelper.getInstance(this);
        userId = databaseHelper.getUserId();
        
        initViews();
        loadUserData();
        setupListeners();
    }
    
    private void initViews() {
        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtEmail);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        
        // Nút back
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
    
    private void loadUserData() {
        if (userId == null) {
            Toast.makeText(this, "Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        databaseHelper.getUserInfo(userId, new DatabaseHelper.UserCallback() {
            @Override
            public void onSuccess(UserResponse response) {
                edtFullName.setText(response.getFullName());
                edtEmail.setText(response.getEmail());
                edtEmail.setEnabled(false); // Email không được chỉnh sửa
            }
            
            @Override
            public void onFailure(String message) {
                Toast.makeText(EditProfileActivity.this, 
                    "Không thể tải thông tin: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupListeners() {
        btnCancel.setOnClickListener(v -> finish());
        
        btnSave.setOnClickListener(v -> saveProfile());
    }
    
    private void saveProfile() {
        String fullName = edtFullName.getText().toString().trim();
        
        if (fullName.isEmpty()) {
            edtFullName.setError("Vui lòng nhập họ tên");
            edtFullName.requestFocus();
            return;
        }
        
        btnSave.setEnabled(false);
        
        // Get current user info để lấy level, coins, gems
        databaseHelper.getUserInfo(userId, new DatabaseHelper.UserCallback() {
            @Override
            public void onSuccess(UserResponse currentUser) {
                // Update với thông tin mới
                databaseHelper.updateUserInfo(
                    userId, 
                    fullName,
                    currentUser.getLevel(),
                    currentUser.getCoins(),
                    currentUser.getGems(),
                    new DatabaseHelper.UserCallback() {
                        @Override
                        public void onSuccess(UserResponse response) {
                            btnSave.setEnabled(true);
                            Toast.makeText(EditProfileActivity.this, 
                                "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                        
                        @Override
                        public void onFailure(String message) {
                            btnSave.setEnabled(true);
                            Toast.makeText(EditProfileActivity.this, 
                                "Cập nhật thất bại: " + message, Toast.LENGTH_SHORT).show();
                        }
                    }
                );
            }
            
            @Override
            public void onFailure(String message) {
                btnSave.setEnabled(true);
                Toast.makeText(EditProfileActivity.this, 
                    "Lỗi: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
