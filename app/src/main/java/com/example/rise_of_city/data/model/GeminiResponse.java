package com.example.rise_of_city.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GeminiResponse {
    @SerializedName("candidates")
    private List<Candidate> candidates;

    @SerializedName("error")
    private ErrorInfo error;

    public List<Candidate> getCandidates() {
        return candidates;
    }

    public ErrorInfo getError() {
        return error;
    }

    public String getText() {
        if (candidates != null && !candidates.isEmpty()) {
            Candidate candidate = candidates.get(0);
            if (candidate.content != null && candidate.content.parts != null && !candidate.content.parts.isEmpty()) {
                return candidate.content.parts.get(0).text;
            }
        }
        return null;
    }

    public static class Candidate {
        @SerializedName("content")
        private Content content;

        @SerializedName("finishReason")
        private String finishReason;
    }

    public static class Content {
        @SerializedName("parts")
        private List<Part> parts;
    }

    public static class Part {
        @SerializedName("text")
        private String text;
    }

    public static class ErrorInfo {
        @SerializedName("code")
        private int code;

        @SerializedName("message")
        private String message;

        @SerializedName("status")
        private String status;

        public int getCode() {
            return code;
        }

        public String getMessage() {
            return message;
        }

        public String getStatus() {
            return status;
        }
    }
}
