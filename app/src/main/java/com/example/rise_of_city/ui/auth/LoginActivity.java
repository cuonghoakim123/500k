package com.example.rise_of_city.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.rise_of_city.ui.main.MainActivity;
import com.example.rise_of_city.R;
import com.example.rise_of_city.data.database.DatabaseHelper;
import com.example.rise_of_city.data.api.response.LoginResponse;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;

public class LoginActivity extends AppCompatActivity {
    private EditText edtEmail, edtPassword;
    private CheckBox checkBox;
    private Button logInBtn, signUpBtn;
    private MaterialButton btnGoogle, btnFacebook, btnApple;
    private TextView forgotPassword;
    private ProgressBar progressBar;
    private DatabaseHelper databaseHelper;
    private GoogleSignInClient mGoogleSignInClient;
    private static final String TAG = "LoginActivity";

    // Launcher cho Google Sign-In
    private final ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                try {
                    GoogleSignInAccount account = task.getResult(ApiException.class);
                    // Google Sign-In với MySQL sẽ implement sau
                    Toast.makeText(this, "Google Sign-In chưa được hỗ trợ với MySQL", Toast.LENGTH_SHORT).show();
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                } catch (ApiException e) {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (e.getStatusCode() == CommonStatusCodes.CANCELED) {
                        Toast.makeText(this, "Đăng nhập Google bị hủy", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Lỗi Google Sign-In: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                    Log.e(TAG, "Google Sign-In failed: ", e);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupFirebase();
        setupGoogleSignIn();
        setupClickListeners();
        checkIfLoggedIn();
    }

    private void initViews() {
        edtEmail = findViewById(R.id.email);
        edtPassword = findViewById(R.id.password);
        checkBox = findViewById(R.id.checkBox);
        logInBtn = findViewById(R.id.loginButton);
        signUpBtn = findViewById(R.id.signupButton);
        btnGoogle = findViewById(R.id.btn_google);
        btnFacebook = findViewById(R.id.btn_facebook);
        btnApple = findViewById(R.id.btn_apple);
        forgotPassword = findViewById(R.id.forgotPassword);

        // Safe lookup for progressBar
        int pbId = getResources().getIdentifier("progressBar", "id", getPackageName());
        if (pbId != 0) {
            progressBar = findViewById(pbId);
        } else {
            progressBar = null;
        }

        // Gạch chân text "Quên mật khẩu?"
        if (forgotPassword != null) {
            SpannableString content = new SpannableString(forgotPassword.getText());
            content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
            forgotPassword.setText(content);
        }
        
        // Auto-fill email nếu được truyền từ SignUpActivity
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("email")) {
            String email = intent.getStringExtra("email");
            edtEmail.setText(email);
        }
    }

    private void setupFirebase() {
        // Khởi tạo DatabaseHelper thay vì Firebase
        databaseHelper = DatabaseHelper.getInstance(this);
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void checkIfLoggedIn() {
        // Kiểm tra xem user đã đăng nhập chưa
        String userId = databaseHelper.getUserId();
        if (userId != null && !userId.isEmpty()) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        }
    }

    private void signInWithGoogle() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        googleSignInLauncher.launch(signInIntent);
    }

    private void sendPasswordReset() {
        String email = edtEmail.getText().toString().trim();

        if (email.isEmpty()) {
            edtEmail.setError("Vui lòng nhập email để đặt lại mật khẩu");
            edtEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không hợp lệ");
            edtEmail.requestFocus();
            return;
        }

        // Password reset chưa được implement trong MySQL
        Toast.makeText(this, "Tính năng đặt lại mật khẩu đang được phát triển", Toast.LENGTH_SHORT).show();
    }

    private void loginUserWithEmail() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (!validateLoginInput(email, password)) {
            return;
        }

        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        logInBtn.setEnabled(false);

        // Đăng nhập qua MySQL API
        databaseHelper.loginUser(email, password, new DatabaseHelper.AuthCallback() {
            @Override
            public void onSuccess(LoginResponse response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                logInBtn.setEnabled(true);
                
                Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Login successful: " + response.getUserId());
                
                // Chuyển đến MainActivity
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(String message) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                logInBtn.setEnabled(true);
                
                Toast.makeText(LoginActivity.this, "Đăng nhập thất bại: " + message, Toast.LENGTH_LONG).show();
                Log.e(TAG, "Login failed: " + message);
            }
        });
    }

    private boolean validateLoginInput(String email, String password) {
        if (email.isEmpty()) {
            edtEmail.setError("Vui lòng nhập email");
            edtEmail.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không hợp lệ");
            edtEmail.requestFocus();
            return false;
        }

        if (password.isEmpty()) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            edtPassword.requestFocus();
            return false;
        }

        if (!checkBox.isChecked()) {
            Toast.makeText(this, "Vui lòng xác nhận không phải robot", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void setupClickListeners() {
        logInBtn.setOnClickListener(v -> loginUserWithEmail());

        signUpBtn.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            finish();
        });

        btnGoogle.setOnClickListener(v -> signInWithGoogle());

        btnFacebook.setOnClickListener(v -> {
            Toast.makeText(this, "Tính năng đăng nhập Facebook đang phát triển", Toast.LENGTH_SHORT).show();
        });

        btnApple.setOnClickListener(v -> {
            Toast.makeText(this, "Tính năng đăng nhập Apple đang phát triển", Toast.LENGTH_SHORT).show();
        });

        if (forgotPassword != null) {
            forgotPassword.setOnClickListener(v -> sendPasswordReset());
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
        logInBtn.setEnabled(true);
    }
}
