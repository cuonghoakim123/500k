package com.example.rise_of_city.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rise_of_city.R;
import com.example.rise_of_city.data.database.DatabaseHelper;
import com.example.rise_of_city.data.api.response.RegisterResponse;

public class SignUpActivity extends AppCompatActivity {
    private EditText edtEmail, edtPassword, edtConfirmPassword, edtFullName;
    private Button signUp;
    private DatabaseHelper databaseHelper;
    private static final String TAG = "SignUpActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Khởi tạo DatabaseHelper
        databaseHelper = DatabaseHelper.getInstance(this);

        // Tìm view
        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtSignEmail);
        edtPassword = findViewById(R.id.editSignPassword);
        edtConfirmPassword = findViewById(R.id.edtPasswordConfirm);
        signUp = findViewById(R.id.SignUpBtn);

        // Nút back - Navigate về màn hình đăng nhập
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Đóng màn hình đăng ký sau khi mở màn hình đăng nhập
        });

        signUp.setOnClickListener(e -> CreateUser());
    }

    private void CreateUser() {
        // Lấy dữ liệu
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String confirmPassword = edtConfirmPassword.getText().toString().trim();
        String fullName = edtFullName.getText().toString().trim();

        // VALIDATION NÂNG CAO
        if (!validateInputs(email, password, confirmPassword, fullName)) {
            return;
        }

        // Hiển thị progress bar
        signUp.setEnabled(false);
        Toast.makeText(this, "Đang đăng ký...", Toast.LENGTH_SHORT).show();

        // Đăng ký user qua MySQL API
        databaseHelper.registerUser(email, password, fullName, new DatabaseHelper.RegisterCallback() {
            @Override
            public void onSuccess(RegisterResponse response) {
                signUp.setEnabled(true);
                Toast.makeText(SignUpActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "User registered successfully: " + response.getUserId());
                
                // Chuyển về màn hình đăng nhập
                Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                intent.putExtra("email", email); // Truyền email để tự động điền
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(String message) {
                signUp.setEnabled(true);
                Toast.makeText(SignUpActivity.this, "Đăng ký thất bại: " + message, Toast.LENGTH_LONG).show();
                Log.e(TAG, "Registration failed: " + message);
            }
        });
    }

    // VALIDATION CHI TIẾT
    private boolean validateInputs(String email, String password, String confirmPassword, String fullName) {
        // Validate email
        if (email.isEmpty()) {
            edtEmail.setError("Vui lòng nhập email");
            edtEmail.requestFocus();
            return false;
        }

        if (fullName.isEmpty()) {
            edtFullName.setError("Vui lòng nhập họ và tên");
            edtFullName.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không hợp lệ");
            edtEmail.requestFocus();
            return false;
        }

        // Validate mật khẩu
        if (password.isEmpty()) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            edtPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            edtPassword.setError("Mật khẩu phải có ít nhất 6 kí tự");
            edtPassword.requestFocus();
            return false;
        }

        // Check password strength
        PasswordValidationResult validationResult = validatePasswordStrength(password);
        if (!validationResult.isValid) {
            Toast.makeText(this, validationResult.message, Toast.LENGTH_LONG).show();
            return false;
        }


        // Validate xác nhận mật khẩu
        if (confirmPassword.isEmpty()) {
            edtConfirmPassword.setError("Vui lòng xác nhận mật khẩu");
            edtConfirmPassword.requestFocus();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            edtConfirmPassword.setError("Mật khẩu không khớp");
            edtConfirmPassword.requestFocus();
            return false;
        }

        return true;
    }

    private PasswordValidationResult validatePasswordStrength(String password) {
        boolean hasUpper = password.matches(".*[A-Z].*");
        boolean hasLower = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*[0-9].*");
        boolean hasSpecial = password.matches(".*[^a-zA-Z0-9].*");

        StringBuilder message = new StringBuilder("Mật khẩu cần có: ");
        boolean isValid = true;

        if (!hasUpper) {
            message.append("chữ hoa, ");
            isValid = false;
        }
        if (!hasLower) {
            message.append("chữ thường, ");
            isValid = false;
        }
        if (!hasDigit) {
            message.append("số, ");
            isValid = false;
        }
        if (!hasSpecial) {
            message.append("ký tự đặc biệt");
            isValid = false;
        }

        if (!isValid) {
            if (message.toString().endsWith(", ")) {
                message.delete(message.length() - 2, message.length());
            }
        }

        return new PasswordValidationResult(isValid, message.toString());
    }

    // Helper class for password validation
    private static class PasswordValidationResult {
        boolean isValid;
        String message;

        PasswordValidationResult(boolean isValid, String message) {
            this.isValid = isValid;
            this.message = message;
        }
    }
}