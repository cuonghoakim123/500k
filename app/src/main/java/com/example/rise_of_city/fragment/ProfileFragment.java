package com.example.rise_of_city.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.rise_of_city.R;
import com.example.rise_of_city.ui.auth.LoginActivity;
import com.example.rise_of_city.ui.main.MainActivity;
import com.example.rise_of_city.ui.profile.EditProfileActivity;
import com.example.rise_of_city.ui.profile.BadgesActivity;
import com.example.rise_of_city.data.database.DatabaseHelper;
import com.example.rise_of_city.data.api.response.UserResponse;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileFragment extends Fragment {

    private DatabaseHelper databaseHelper;
    private TextView tvUserName;
    private TextView tvLogout;
    private static final String TAG = "ProfileFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        databaseHelper = DatabaseHelper.getInstance(requireContext());

        // Tìm các view
        tvUserName = view.findViewById(R.id.tvUserName);
        tvLogout = view.findViewById(R.id.tvLogout);

        // Nút back - quay lại fragment trước đó
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) getActivity();
                // Quay lại fragment trước đó (mặc định là Home)
                int previousId = mainActivity.getPreviousSelectedItemId();
                if (previousId == R.id.nav_profile) {
                    // Nếu trước đó là profile, quay về Home
                    previousId = R.id.nav_home;
                }
                mainActivity.getBottomNavigationView().setSelectedItemId(previousId);
            }
        });

        // Nút settings (có thể thêm logic sau)
        view.findViewById(R.id.btnSettings).setOnClickListener(v -> {
            Toast.makeText(getContext(), "Tính năng đang phát triển", Toast.LENGTH_SHORT).show();
        });

        // Menu: Chỉnh sửa hồ sơ
        view.findViewById(R.id.cardEditProfile).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });

        // Menu: Bộ sưu tập Huy hiệu
        view.findViewById(R.id.cardBadges).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), BadgesActivity.class);
            startActivity(intent);
        });

        // Menu: Mức độ hoàn thành
        view.findViewById(R.id.cardLevelStatus).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) getActivity();
                // Navigate đến LevelStatusFragment
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new LevelStatusFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });

        // Nút đăng xuất
        tvLogout.setOnClickListener(v -> {
            logout();
        });

        // Load thông tin người dùng
        loadUserInfo();

        return view;
    }

    private void loadUserInfo() {
        String userId = databaseHelper.getUserId();
        if (userId != null && !userId.isEmpty()) {
            // Load thông tin user từ MySQL
            databaseHelper.getUserInfo(userId, new DatabaseHelper.UserCallback() {
                @Override
                public void onSuccess(UserResponse response) {
                    if (getActivity() != null && isAdded()) {
                        String fullName = response.getFullName();
                        if (fullName != null && !fullName.isEmpty()) {
                            tvUserName.setText(fullName);
                        } else {
                            // Fallback: dùng email
                            String email = response.getEmail();
                            if (email != null && email.contains("@")) {
                                tvUserName.setText(email.substring(0, email.indexOf("@")));
                            } else {
                                tvUserName.setText("User");
                            }
                        }
                    }
                }

                @Override
                public void onFailure(String message) {
                    Log.e(TAG, "Failed to load user info: " + message);
                    if (getActivity() != null && isAdded()) {
                        tvUserName.setText("User");
                        Toast.makeText(getContext(), "Không thể tải thông tin người dùng", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            navigateToLogin();
        }
    }

    private void logout() {
        if (databaseHelper != null) {
            databaseHelper.clearSession();
            Toast.makeText(getContext(), "Đã đăng xuất", Toast.LENGTH_SHORT).show();
            navigateToLogin();
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}

