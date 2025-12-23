package com.example.rise_of_city.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rise_of_city.R;
import com.example.rise_of_city.adapter.ChatAdapter;
import com.example.rise_of_city.data.model.ChatMessage;
import com.example.rise_of_city.data.model.GeminiRequest;
import com.example.rise_of_city.helper.GeminiAIHelper;

import java.util.ArrayList;
import java.util.List;

public class ChatAiFragment extends Fragment {

    private RecyclerView rvChatMessages;
    private EditText etMessage;
    private ImageButton btnSend;
    private ChatAdapter chatAdapter;
    private GeminiAIHelper geminiHelper;
    private boolean isWaitingForResponse = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Gắn layout fragment_chat_ai.xml vào code
        View view = inflater.inflate(R.layout.fragment_chat_ai, container, false);

        initViews(view);
        setupRecyclerView();
        setupListeners();
        
        // Thêm tin nhắn chào mừng
        chatAdapter.addMessage(new ChatMessage("Xin chào! Tôi là AI Tutor, tôi có thể giúp gì cho bạn?", false));

        return view;
    }

    private void initViews(View view) {
        rvChatMessages = view.findViewById(R.id.rvChatMessages);
        etMessage = view.findViewById(R.id.etMessage);
        btnSend = view.findViewById(R.id.btnSend);
        
        geminiHelper = GeminiAIHelper.getInstance();
        chatAdapter = new ChatAdapter();
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true);
        rvChatMessages.setLayoutManager(layoutManager);
        rvChatMessages.setAdapter(chatAdapter);
    }

    private void setupListeners() {
        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String message = etMessage.getText().toString().trim();
        
        if (message.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng nhập tin nhắn", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (isWaitingForResponse) {
            Toast.makeText(getContext(), "Vui lòng đợi phản hồi trước khi gửi tin nhắn mới", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Vô hiệu hóa nút gửi và hiển thị trạng thái đang gửi
        isWaitingForResponse = true;
        btnSend.setEnabled(false);
        btnSend.setAlpha(0.5f);
        
        // Thêm tin nhắn người dùng
        chatAdapter.addMessage(new ChatMessage(message, true));
        rvChatMessages.scrollToPosition(chatAdapter.getItemCount() - 1);
        
        // Xóa nội dung EditText
        etMessage.setText("");
        
        // Hiển thị tin nhắn "đang trả lời..."
        int loadingMessageIndex = chatAdapter.getItemCount();
        chatAdapter.addMessage(new ChatMessage("Đang suy nghĩ...", false));
        rvChatMessages.scrollToPosition(chatAdapter.getItemCount() - 1);
        
        // Build conversation history (giới hạn 10 tin nhắn gần nhất)
        List<GeminiRequest.Content> history = buildConversationHistory();
        
        // Gửi tin nhắn đến Gemini AI
        geminiHelper.sendMessage(message, history, new GeminiAIHelper.GeminiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        // Xóa tin nhắn loading
                        chatAdapter.removeMessageAt(loadingMessageIndex);
                        
                        // Thêm phản hồi thực tế
                        chatAdapter.addMessage(new ChatMessage(response, false));
                        rvChatMessages.scrollToPosition(chatAdapter.getItemCount() - 1);
                        
                        // Kích hoạt lại nút gửi
                        isWaitingForResponse = false;
                        btnSend.setEnabled(true);
                        btnSend.setAlpha(1.0f);
                    });
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        // Xóa tin nhắn loading
                        chatAdapter.removeMessageAt(loadingMessageIndex);
                        
                        // Hiển thị lỗi
                        Toast.makeText(getContext(), "Lỗi: " + error, Toast.LENGTH_LONG).show();
                        chatAdapter.addMessage(new ChatMessage("Xin lỗi, tôi đang gặp sự cố kỹ thuật. Vui lòng thử lại sau.", false));
                        rvChatMessages.scrollToPosition(chatAdapter.getItemCount() - 1);
                        
                        // Kích hoạt lại nút gửi
                        isWaitingForResponse = false;
                        btnSend.setEnabled(true);
                        btnSend.setAlpha(1.0f);
                    });
                }
            }
        });
    }
    
    private List<GeminiRequest.Content> buildConversationHistory() {
        List<GeminiRequest.Content> history = new ArrayList<>();
        List<ChatMessage> messages = chatAdapter.getMessages();
        
        // Lấy tối đa 10 tin nhắn gần nhất (không tính tin chào và tin loading)
        int start = Math.max(0, messages.size() - 11);
        for (int i = start; i < messages.size() - 1; i++) { // -1 để bỏ tin "Đang suy nghĩ..."
            ChatMessage msg = messages.get(i);
            String msgText = msg.getMessage();
            
            // Bỏ qua tin nhắn chào mừng và tin loading
            if (msgText.equals("Xin chào! Tôi là AI Tutor, tôi có thể giúp gì cho bạn?") || 
                msgText.equals("Đang suy nghĩ...")) {
                continue;
            }
            
            GeminiRequest.Content content = new GeminiRequest.Content();
            content.role = msg.isUser() ? "user" : "model";
            content.parts = new ArrayList<>();
            content.parts.add(new GeminiRequest.Part(msgText));
            history.add(content);
        }
        
        return history;
    }
}


