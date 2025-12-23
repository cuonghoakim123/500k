package com.example.rise_of_city.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class GeminiRequest {
    @SerializedName("contents")
    private List<Content> contents;
    
    @SerializedName("systemInstruction")
    private SystemInstruction systemInstruction;
    
    @SerializedName("generationConfig")
    private GenerationConfig generationConfig;

    public GeminiRequest(String text) {
        // System instruction - vai trò AI Tutor dạy tiếng Anh
        this.systemInstruction = new SystemInstruction(
            "Bạn là AI Tutor chuyên nghiệp trong ứng dụng 'Rise of City' - ứng dụng học tiếng Anh gamification. " +
            "Nhiệm vụ của bạn:\n" +
            "1. Giúp học sinh học tiếng Anh một cách vui vẻ, hấp dẫn\n" +
            "2. Giải thích từ vựng, ngữ pháp bằng ví dụ thực tế\n" +
            "3. Khuyến khích học sinh thực hành và đưa ra bài tập mini\n" +
            "4. Trả lời ngắn gọn, súc tích, dễ hiểu\n" +
            "5. Sử dụng emoji phù hợp để tạo không khí học tập vui vẻ\n" +
            "6. Khen ngợi khi học sinh làm tốt\n" +
            "Phong cách: thân thiện, nhiệt tình, động viên"
        );
        
        // Generation config
        this.generationConfig = new GenerationConfig();
        
        // User message
        this.contents = new ArrayList<>();
        Content content = new Content();
        content.role = "user";
        Part part = new Part(text);
        content.parts = new ArrayList<>();
        content.parts.add(part);
        this.contents.add(content);
    }
    
    public GeminiRequest(String text, List<Content> history) {
        this.systemInstruction = new SystemInstruction(
            "Bạn là AI Tutor chuyên nghiệp trong ứng dụng 'Rise of City' - ứng dụng học tiếng Anh gamification. " +
            "Nhiệm vụ của bạn:\n" +
            "1. Giúp học sinh học tiếng Anh một cách vui vẻ, hấp dẫn\n" +
            "2. Giải thích từ vựng, ngữ pháp bằng ví dụ thực tế\n" +
            "3. Khuyến khích học sinh thực hành và đưa ra bài tập mini\n" +
            "4. Trả lời ngắn gọn, súc tích, dễ hiểu\n" +
            "5. Sử dụng emoji phù hợp để tạo không khí học tập vui vẻ\n" +
            "6. Khen ngợi khi học sinh làm tốt\n" +
            "Phong cách: thân thiện, nhiệt tình, động viên"
        );
        
        this.generationConfig = new GenerationConfig();
        
        // Add conversation history
        this.contents = new ArrayList<>(history);
        
        // Add current user message
        Content content = new Content();
        content.role = "user";
        Part part = new Part(text);
        content.parts = new ArrayList<>();
        content.parts.add(part);
        this.contents.add(content);
    }

    public static class Content {
        @SerializedName("role")
        public String role;
        
        @SerializedName("parts")
        public List<Part> parts;
    }
    
    public static class SystemInstruction {
        @SerializedName("parts")
        private List<Part> parts;
        
        public SystemInstruction(String text) {
            this.parts = new ArrayList<>();
            this.parts.add(new Part(text));
        }
    }
    
    public static class GenerationConfig {
        @SerializedName("temperature")
        private double temperature = 0.9;
        
        @SerializedName("topK")
        private int topK = 40;
        
        @SerializedName("topP")
        private double topP = 0.95;
        
        @SerializedName("maxOutputTokens")
        private int maxOutputTokens = 1024;
    }

    public static class Part {
        @SerializedName("text")
        private String text;

        public Part(String text) {
            this.text = text;
        }
    }
}
