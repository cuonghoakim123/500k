package com.example.rise_of_city.ui.lesson;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rise_of_city.R;
import com.example.rise_of_city.data.database.DatabaseHelper;
import com.example.rise_of_city.data.api.response.UserResponse;

public class LessonActivity extends AppCompatActivity {
    private int lessonNumber;
    private String userId;
    private int currentQuestionIndex = 0;
    private int correctAnswers = 0;
    private String[][] questions;
    private String[][] options;
    private int[] correctAnswerIndices;
    
    private TextView tvLessonContent;
    private LinearLayout llQuestionSection;
    private TextView tvQuestion;
    private RadioGroup rgOptions;
    private Button btnSubmitAnswer;
    private Button btnComplete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getString("userId", null);
        
        String lessonName = getIntent().getStringExtra("lessonName");
        lessonNumber = getIntent().getIntExtra("lessonNumber", 1);
        if (lessonName == null) {
            lessonName = "Giới thiệu bản thân";
        }

        TextView tvLessonTitle = findViewById(R.id.tv_lesson_title);
        tvLessonTitle.setText(lessonName);
        
        tvLessonContent = findViewById(R.id.tv_lesson_content);
        llQuestionSection = findViewById(R.id.ll_question_section);
        tvQuestion = findViewById(R.id.tv_question);
        rgOptions = findViewById(R.id.rg_options);
        btnSubmitAnswer = findViewById(R.id.btn_submit_answer);
        btnComplete = findViewById(R.id.btn_complete_lesson);
        
        setupLessonContent(lessonNumber);
        setupQuestions(lessonNumber);
        
        if (questions != null && questions.length > 0) {
            displayQuestion(currentQuestionIndex);
            
            btnSubmitAnswer.setOnClickListener(v -> checkAnswer());
            btnComplete.setOnClickListener(v -> completeLesson());
        }

        Button btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());
    }
    
    private void setupLessonContent(int lessonNum) {
        String content = "";
        switch (lessonNum) {
            case 1:
                content = "📚 BÀI 1: GIỚI THIỆU BẢN THÂN\n\n" +
                        "🗣️ CÁC CÂU HỘI THOẠI CƠ BẢN:\n\n" +
                        "• Hello! / Hi! - Xin chào!\n" +
                        "• My name is... - Tên tôi là...\n" +
                        "• I'm from... - Tôi đến từ...\n" +
                        "• Nice to meet you! - Rất vui được gặp bạn!\n" +
                        "• How are you? - Bạn khỏe không?\n" +
                        "• I'm fine, thank you! - Tôi khỏe, cảm ơn!\n\n" +
                        "📝 VÍ DỤ HỘI THOẠI:\n\n" +
                        "A: Hello! My name is John. What's your name?\n" +
                        "B: Hi John! I'm Mary. Nice to meet you!\n" +
                        "A: Nice to meet you too! Where are you from?\n" +
                        "B: I'm from Vietnam. How about you?\n" +
                        "A: I'm from America.\n\n" +
                        "💡 MẸO HỌC TẬP:\n" +
                        "- Luyện tập giới thiệu bản thân mỗi ngày\n" +
                        "- Học từ vựng về quốc tịch và nghề nghiệp\n" +
                        "- Thực hành với bạn bè hoặc trước gương";
                break;
            default:
                content = "Nội dung bài học đang được cập nhật...";
        }
        tvLessonContent.setText(content);
    }
    
    private void setupQuestions(int lessonNum) {
        switch (lessonNum) {
            case 1:
                questions = new String[][]{
                    {"How do you greet someone in English?"},
                    {"How do you introduce your name?"},
                    {"What's the correct response to 'Nice to meet you'?"},
                    {"How do you ask about someone's origin?"},
                    {"How do you say 'Tôi đến từ Việt Nam'?"}
                };
                
                options = new String[][]{
                    {"Good night", "Hello", "Goodbye", "Thank you"},
                    {"My name is...", "I have...", "You are...", "This is..."},
                    {"Nice to meet you too", "I'm fine", "Goodbye", "Hello"},
                    {"Where are you from?", "How are you?", "What's your name?", "Who are you?"},
                    {"I'm Vietnam", "I from Vietnam", "I'm from Vietnam", "I come Vietnam"}
                };
                
                correctAnswerIndices = new int[]{1, 0, 0, 0, 2};
                break;
        }
    }
    
    private void displayQuestion(int index) {
        if (index < questions.length) {
            llQuestionSection.setVisibility(LinearLayout.VISIBLE);
            tvQuestion.setText("Câu " + (index + 1) + "/" + questions.length + ": " + questions[index][0]);
            
            rgOptions.removeAllViews();
            for (int i = 0; i < options[index].length; i++) {
                RadioButton rb = new RadioButton(this);
                rb.setText(options[index][i]);
                rb.setTextSize(16);
                rb.setPadding(16, 16, 16, 16);
                rgOptions.addView(rb);
            }
            
            btnSubmitAnswer.setVisibility(Button.VISIBLE);
            btnComplete.setVisibility(Button.GONE);
        }
    }
    
    private void checkAnswer() {
        int selectedId = getCheckedRadioButtonIndex(rgOptions);
        if (selectedId == -1) {
            Toast.makeText(this, "Vui lòng chọn một đáp án!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (selectedId == correctAnswerIndices[currentQuestionIndex]) {
            correctAnswers++;
            Toast.makeText(this, "✓ Chính xác!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "✗ Sai rồi! Đáp án đúng: " + 
                options[currentQuestionIndex][correctAnswerIndices[currentQuestionIndex]], 
                Toast.LENGTH_LONG).show();
        }
        
        currentQuestionIndex++;
        if (currentQuestionIndex < questions.length) {
            displayQuestion(currentQuestionIndex);
        } else {
            showResults();
        }
    }
    
    private int getCheckedRadioButtonIndex(RadioGroup rg) {
        int radioButtonID = rg.getCheckedRadioButtonId();
        if (radioButtonID == -1) return -1;
        RadioButton rb = rg.findViewById(radioButtonID);
        return rg.indexOfChild(rb);
    }
    
    private void showResults() {
        llQuestionSection.setVisibility(LinearLayout.GONE);
        btnSubmitAnswer.setVisibility(Button.GONE);
        
        int percentage = (correctAnswers * 100) / questions.length;
        String result = "🎯 KẾT QUẢ BÀI HỌC\n\n" +
                       "Số câu đúng: " + correctAnswers + "/" + questions.length + "\n" +
                       "Phần trăm: " + percentage + "%\n\n";
        
        if (percentage >= 80) {
            result += "🌟 Xuất sắc! Bạn đã hoàn thành bài học!\n" +
                     "Nhấn nút 'Hoàn thành' để nhận thưởng và lên level!";
            btnComplete.setVisibility(Button.VISIBLE);
        } else {
            result += "📚 Bạn cần ôn lại và làm bài kiểm tra lại để đạt 80%";
            Button btnBack = findViewById(R.id.btn_back);
            btnBack.setText("Làm lại");
            btnBack.setOnClickListener(v -> {
                currentQuestionIndex = 0;
                correctAnswers = 0;
                setupLessonContent(lessonNumber);
                displayQuestion(0);
            });
        }
        
        tvLessonContent.setText(result);
    }
    
    private void completeLesson() {
        if (userId == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            return;
        }
        
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        dbHelper.getUserInfo(userId, new DatabaseHelper.UserCallback() {
            @Override
            public void onSuccess(UserResponse response) {
                int currentLevel = response.getLevel();
                int newLevel = currentLevel + 1;
                int newCoins = response.getCoins() + 50;
                int newGems = response.getGems() + 5;
                String fullName = response.getFullName();
                
                dbHelper.updateUserInfo(userId, fullName, newLevel, newCoins, newGems, 
                    new DatabaseHelper.UserCallback() {
                        @Override
                        public void onSuccess(UserResponse updatedResponse) {
                            runOnUiThread(() -> {
                                Toast.makeText(LessonActivity.this, 
                                    "🎉 Chúc mừng! Bạn lên Level " + newLevel + "!\n" +
                                    "+ 50 coins, + 5 gems", 
                                    Toast.LENGTH_LONG).show();
                                finish();
                            });
                        }
                        
                        @Override
                        public void onFailure(String error) {
                            runOnUiThread(() -> 
                                Toast.makeText(LessonActivity.this, 
                                    "Lỗi cập nhật: " + error, 
                                    Toast.LENGTH_SHORT).show());
                        }
                    });
            }
            
            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> 
                    Toast.makeText(LessonActivity.this, 
                        "Lỗi: " + error, 
                        Toast.LENGTH_SHORT).show());
            }
        });
    }
}

