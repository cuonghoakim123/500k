package com.example.rise_of_city.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.rise_of_city.R;
import com.example.rise_of_city.data.database.DatabaseHelper;
import com.example.rise_of_city.ui.lesson.LessonActivity;
import com.google.android.material.card.MaterialCardView;

public class RoadMapFragment extends Fragment {

    private TextView tvLevelName, tvProgress;
    private ProgressBar pbLevel;
    private int currentLevel = 1;
    private int completedLessons = 0;
    private int totalLessons = 9;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_road_map, container, false);
        
        databaseHelper = DatabaseHelper.getInstance(requireContext());
        
        initViews(view);
        loadUserProgress();
        setupStageButtons(view);
        
        return view;
    }
    
    private void initViews(View view) {
        tvLevelName = view.findViewById(R.id.tvLevelName);
        tvProgress = view.findViewById(R.id.tvProgress);
        pbLevel = view.findViewById(R.id.pbLevel);
    }
    
    private void loadUserProgress() {
        String userId = databaseHelper.getUserId();
        if (userId != null) {
            databaseHelper.getUserInfo(userId, new DatabaseHelper.UserCallback() {
                @Override
                public void onSuccess(com.example.rise_of_city.data.api.response.UserResponse response) {
                    if (getActivity() != null && response != null) {
                        getActivity().runOnUiThread(() -> {
                            currentLevel = response.getLevel();
                            completedLessons = Math.min(currentLevel, totalLessons);
                            updateUI();
                            if (getView() != null) {
                                refreshStageVisuals(getView());
                            }
                        });
                    }
                }

                @Override
                public void onFailure(String error) {
                    currentLevel = 1;
                    completedLessons = 0;
                    updateUI();
                }
            });
        } else {
            currentLevel = 1;
            completedLessons = 0;
            updateUI();
        }
    }
    
    private void updateUI() {
        if (tvLevelName == null || pbLevel == null || tvProgress == null) return;
        
        String levelName = getLevelName(currentLevel);
        tvLevelName.setText("LEVEL: " + levelName);
        
        int progress = (completedLessons * 100) / totalLessons;
        pbLevel.setProgress(progress);
        tvProgress.setText(completedLessons + "/" + totalLessons + " Thử thách hoàn thành");
    }
    
    private String getLevelName(int level) {
        if (level <= 3) return "BEGINNER";
        if (level <= 6) return "INTERMEDIATE";
        return "ADVANCED";
    }
    
    private void setupStageButtons(View view) {
        String[][] lessons = {
            {"btnStage1", "My House", "Giới thiệu bản thân"},
            {"btnStage2", "Coffee Shop", "Thì hiện tại đơn"},
            {"btnStage3", "Library", "Từ vựng hàng ngày"},
            {"btnStage4", "The Park", "Câu hỏi Wh-"},
            {"btnStage5", "Shopping Mall", "Số đếm và giá cả"},
            {"btnStage6", "Restaurant", "Thì quá khứ đơn"}
        };
        
        for (int i = 0; i < lessons.length; i++) {
            final int stageIndex = i + 1;
            final String lessonName = lessons[i][2];
            final String placeName = lessons[i][1];
            
            int btnId = getResources().getIdentifier(lessons[i][0], "id", requireActivity().getPackageName());
            MaterialCardView btnStage = view.findViewById(btnId);
            
            if (btnStage != null) {
                btnStage.setOnClickListener(v -> onStageClicked(stageIndex, placeName, lessonName));
                updateStageVisual(btnStage, stageIndex);
            }
        }
    }
    
    private void refreshStageVisuals(View view) {
        String[] btnIds = {"btnStage1", "btnStage2", "btnStage3", "btnStage4", "btnStage5", "btnStage6"};
        for (int i = 0; i < btnIds.length; i++) {
            int btnId = getResources().getIdentifier(btnIds[i], "id", requireActivity().getPackageName());
            MaterialCardView btnStage = view.findViewById(btnId);
            if (btnStage != null) {
                updateStageVisual(btnStage, i + 1);
            }
        }
    }
    
    private void updateStageVisual(MaterialCardView card, int stageIndex) {
        if (stageIndex <= currentLevel) {
            card.setCardBackgroundColor(0xFF3FD0F1);
            card.setStrokeColor(0xFFB2EBF2);
            card.setStrokeWidth(4);
            card.setAlpha(1.0f);
            card.setClickable(true);
        } else {
            card.setCardBackgroundColor(0xFFE0E0E0);
            card.setStrokeColor(0x00000000);
            card.setStrokeWidth(0);
            card.setAlpha(0.6f);
            card.setClickable(true);
        }
    }
    
    private void onStageClicked(int stageIndex, String placeName, String lessonName) {
        if (stageIndex <= currentLevel) {
            Intent intent = new Intent(getActivity(), LessonActivity.class);
            intent.putExtra("lessonName", lessonName);
            intent.putExtra("placeName", placeName);
            intent.putExtra("stageIndex", stageIndex);
            startActivity(intent);
        } else {
            Toast.makeText(getContext(), 
                "🔒 Hoàn thành bài học trước để mở khóa " + placeName + "!", 
                Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        loadUserProgress();
    }
}

