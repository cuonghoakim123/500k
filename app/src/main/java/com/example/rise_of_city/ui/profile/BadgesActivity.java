package com.example.rise_of_city.ui.profile;

import android.os.Bundle;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.rise_of_city.R;

public class BadgesActivity extends AppCompatActivity {

    private GridLayout gridBadges;
    
    // Danh sách huy hiệu mẫu
    private String[] badgeNames = {
        "Người mới", "Học viên", "Chuyên gia", "Bậc thầy",
        "Siêng năng", "Kiên trì", "Hoàn hảo", "Vượt trội",
        "Thành phố A", "Thành phố B", "Thành phố C", "Thành phố D"
    };
    
    private boolean[] badgesUnlocked = {
        true, true, false, false,  // 2 đầu đã mở khóa
        true, false, false, false,
        false, false, false, false
    };
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_badges);
        
        initViews();
        loadBadges();
    }
    
    private void initViews() {
        gridBadges = findViewById(R.id.gridBadges);
        
        // Nút back
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        // Thiết lập số cột cho grid
        gridBadges.setColumnCount(3);
    }
    
    private void loadBadges() {
        for (int i = 0; i < badgeNames.length; i++) {
            addBadgeCard(badgeNames[i], badgesUnlocked[i], i);
        }
    }
    
    private void addBadgeCard(String badgeName, boolean isUnlocked, int position) {
        // Inflate card view cho badge
        CardView cardView = (CardView) getLayoutInflater()
            .inflate(R.layout.item_badge, gridBadges, false);
        
        ImageView imgBadge = cardView.findViewById(R.id.imgBadge);
        TextView tvBadgeName = cardView.findViewById(R.id.tvBadgeName);
        
        tvBadgeName.setText(badgeName);
        
        if (isUnlocked) {
            // Badge đã mở khóa - màu vàng
            imgBadge.setImageResource(R.drawable.ic_star_gold);
            imgBadge.setAlpha(1.0f);
        } else {
            // Badge chưa mở khóa - màu xám
            imgBadge.setImageResource(R.drawable.ic_star_gold);
            imgBadge.setAlpha(0.3f);
            cardView.setAlpha(0.5f);
        }
        
        cardView.setOnClickListener(v -> {
            if (isUnlocked) {
                Toast.makeText(this, "Huy hiệu: " + badgeName, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Huy hiệu chưa mở khóa", Toast.LENGTH_SHORT).show();
            }
        });
        
        gridBadges.addView(cardView);
    }
}
